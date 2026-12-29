package com.example.embrya.data

import android.content.Context
import androidx.room.Room
import com.example.embrya.data.local.*
import com.example.embrya.util.AuthValidator
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject

class AppContainer(private val context: Context) {
    private val cache = mutableMapOf<String, EmbryaDatabase>()
    private val state = context.getSharedPreferences("cloud_cache", 0)
    @Synchronized internal fun cacheFor(key: String) = cache.getOrPut(key) {
        Room.databaseBuilder(context, EmbryaDatabase::class.java, "embrya_$key.db")
            .addMigrations(JOURNAL_MIGRATION, CHECK_HISTORY_MIGRATION, REVIEW_MIGRATION).build()
    }
    internal fun select(key: String) { state.edit().putString("active", key).commit() }
    val database get() = cacheFor(state.getString("active", null) ?: "signed_out")
    val dao get() = database.embryoDao()
    val sessionManager by lazy { SessionManager(context) }
    internal val cloud by lazy { SupabaseRepository(context, this, SupabaseApi()) }
    val authRepository: AuthRepository get() = cloud
}

internal class SupabaseRepository(
    private val context: Context,
    private val container: AppContainer,
    private val api: CloudApi
) : AuthRepository {
    private val lock = Mutex()
    private var sync: CloudSync? = null
    val authenticated get() = sync != null
    val status = MutableStateFlow("")
    val team = MutableStateFlow(TeamState())
    val generation = MutableStateFlow(0L)
    override suspend fun getUserById(userId: Long) = container.dao.getUserById(userId)
    override suspend fun getListPakar() = emptyList<UserEntity>()

    suspend fun submit(operation: String, args: JSONObject): Boolean = withContext(Dispatchers.IO) {
        lock.withLock {
            val engine = sync ?: return@withLock false
            val ok = try {
                engine.session.rpc(operation,args)
                true
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { false }
            try {
                engine.exchange()
                team.value = engine.team
                generation.value++
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                if (operation=="consent" && ok) team.value = team.value.copy(sharing=args.getBoolean("allowed"))
                status.value = "Periksa koneksi untuk memperbarui data."
            }
            ok
        }
    }

    suspend fun event(patient: Long, kind: String, note: String, check: Long? = null,
        risk: String? = null, previous: Long = 0L) = submit("team_event",
        JSONObject().put("target",patient).put("kind_in",kind).put("content",note)
            .put("check_id",check?.rem(1_000_000_000L)).put("level_in",risk).put("previous",previous))

    override suspend fun register(role: String, namaLengkap: String, email: String, password: String,
        noWhatsApp: String?, hpht: Long?, pakarId: Long?, invitationCode: String): Result<Long> {
        val clean = AuthValidator.normalizeEmail(email)
        AuthValidator.validateRegistration(namaLengkap, clean, password)?.let { return Result.failure(Exception(it)) }
        val profile = JSONObject().put("role", role).put("name", namaLengkap.trim())
            .put("phone", noWhatsApp).put("hpht", hpht)
        if (role == "PAKAR") profile.put("invite", invitationCode)
        return authorize(clean, password, profile).map { it.id }
    }

    override suspend fun login(email: String, password: String) =
        authorize(AuthValidator.normalizeEmail(email), password, null)

    private suspend fun authorize(email: String, password: String, profile: JSONObject?) =
        withContext(Dispatchers.IO) {
            lock.withLock {
                try {
                    val body = JSONObject().put("email", email).put("password", password)
                    if (profile != null) body.put("data", JSONObject().put("embrya", profile))
                    val path = if (profile == null) "auth/v1/token?grant_type=password" else "auth/v1/signup"
                    val result = JSONObject(api.call(path, body))
                    if (!result.has("access_token")) throw CloudFailure(202,
                        "Periksa email untuk konfirmasi akun, lalu kembali ke halaman Masuk.")
                    val session = CloudSession(api, result)
                    val key = session.uid.toString()
                    val db = container.cacheFor(key)
                    val engine = CloudSync(context, db, session, email)
                    try {
                        engine.exchange()
                        status.value = ""
                    } catch (e: CloudFailure) {
                        if (e.status != 409 || db.embryoDao().getUserById(engine.id) == null) throw e
                        status.value = e.message.orEmpty()
                    }
                    val user = requireNotNull(db.embryoDao().getUserById(engine.id))
                    container.select(key)
                    sync = engine
                    team.value = engine.team
                    Result.success(user)
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) {
                    Result.failure(if (e is CloudFailure) e else Exception("Gagal menghubungi Supabase. Periksa koneksi atau konfigurasi proyek."))
                }
            }
        }

    suspend fun refresh() = withContext(Dispatchers.IO) {
        lock.withLock {
            val engine = sync ?: return@withLock
            try {
                if (engine.exchange()) generation.value++
                team.value = engine.team
                status.value = ""
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                status.value = (e as? CloudFailure)?.message ?: "Belum tersinkron. Catatan disimpan di perangkat."
            }
        }
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        refresh()
        lock.withLock {
            val active = sync
            sync = null
            team.value = TeamState()
            status.value = ""
            runCatching { active?.session?.signOut() }
            Unit
        }
    }
}
