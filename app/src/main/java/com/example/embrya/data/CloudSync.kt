package com.example.embrya.data

import android.content.Context
import android.util.Base64
import androidx.room.withTransaction
import com.example.embrya.data.local.*
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.io.File

@Serializable
internal data class PatientData(
    val checks: List<DailyCheckEntity> = emptyList(),
    val journal: List<JournalEntry> = emptyList(),
    val supplements: List<SupplementLogEntity> = emptyList(),
    val reports: List<WeeklyRecapEntity> = emptyList(),
    val photos: List<PhotoAttachmentEntity> = emptyList(),
    val schedule: String? = null
)

internal data class TeamReview(val version: Long, val name: String, val note: String,
    val risk: String, val time: Long)
internal data class TeamState(
    val sharing: Boolean = false, val group: String = "", val patients: Set<Long> = emptySet(),
    val history: Map<Long,List<TeamReview>> = emptyMap(), val ruleVersion: Long = 0
)

// Local IDs are scoped to one mother. Reserve a separate interval per patient in an expert's Room cache.
private const val BLOCK = 1_000_000_000L
private fun localId(patient: Long, source: Long, own: Boolean): Long {
    require(source in 1 until BLOCK && patient in 1..9_000_000_000L)
    return if (own) source else patient * BLOCK + source
}

internal class CloudSync(
    private val context: Context, private val database: EmbryaDatabase,
    val session: CloudSession, private val email: String
) {
    private val dao = database.embryoDao()
    private val prefs = context.getSharedPreferences("revision_${session.uid}", 0)
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private val known = JSONObject()
    private val photoCache = mutableMapOf<String, String>()
    var id = 0L
        private set

    var team = TeamState()
        private set
    private fun routine(patient: Long) = context.getSharedPreferences("routine_$patient", 0)
    private fun digest(text: String) = Base64.encodeToString(
        java.security.MessageDigest.getInstance("SHA-256").digest(text.toByteArray()), Base64.NO_WRAP)

    private suspend fun snapshot(target: Long): String {
        val checks = dao.getDailyChecksForUser(target)
        val photos = dao.getPhotosForUser(target).sortedBy { it.id }
        photoCache.keys.retainAll(photos.map { it.filePath }.toSet())
        return json.encodeToString(PatientData(
            checks.map { it.copy(risiko = it.automaticRisk ?: it.risiko, automaticRisk = null,
                reviewerId = null, reviewerName = null, reviewNote = null, reviewedAt = null) }.sortedBy { it.id },
            dao.journal(target).first().sortedBy { it.id }, dao.supplements(target),
            dao.getAllWeeklyRecaps(target).sortedBy { it.id },
            photos.map { photo ->
                val data = photoCache.getOrPut(photo.filePath) {
                    val file = File(photo.filePath)
                    require(file.canonicalPath.startsWith(context.filesDir.canonicalPath + "/"))
                    if (file.length() > 10_000_000) throw CloudFailure(413, "Foto terlalu besar untuk sinkronisasi.")
                    Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                }
                photo.copy(filePath = data)
            }, routine(target).getString("anc", null)
        ))
    }

    private suspend fun replacePatient(patient: Long, raw: String) {
        val body = json.decodeFromString<PatientData>(raw)
        fun key(n: Long) = localId(patient, n, patient == id)
        val dir = File(context.filesDir, "cloud/${session.uid}/$patient").apply { mkdirs() }
        val photos = body.photos.map {
            val file = File(dir, "${key(it.id)}.jpg")
            val bytes = Base64.decode(it.filePath, Base64.DEFAULT)
            file.writeBytes(bytes)
            it.copy(id = key(it.id), userId = patient, filePath = file.absolutePath)
        }
        database.withTransaction {
            val prior = dao.getDailyChecksForUser(patient).associateBy { it.id }
            dao.clearChecks(patient)
            body.checks.forEach { check ->
                val k = key(check.id)
                val old = prior[k]?.takeIf { it.reviewedAt != null }
                dao.insertDailyCheck(check.copy(id = k, userId = patient,
                    risiko = old?.risiko ?: check.risiko, automaticRisk = if (old != null) check.risiko else null,
                    reviewerName = old?.reviewerName, reviewerId = old?.reviewerId,
                    reviewNote = old?.reviewNote, reviewedAt = old?.reviewedAt))
            }
            dao.clearJournal(patient)
            body.journal.forEach { dao.saveEntry(it.copy(id = key(it.id), userId = patient)) }
            dao.clearSupplements(patient)
            body.supplements.forEach { dao.insertSupplementLog(it.copy(id = key(it.id), userId = patient)) }
            dao.clearRecaps(patient)
            body.reports.forEach { dao.insertWeeklyRecap(it.copy(id = key(it.id), userId = patient)) }
            dao.clearPhotos(patient)
            photos.forEach { dao.insertPhoto(it) }
        }
        if (id == patient) routine(patient).edit().putString("anc", body.schedule).commit()
        dir.listFiles()?.filter { file -> photos.none { it.filePath == file.absolutePath } }?.forEach { it.delete() }
    }

    private suspend fun purge(patient: Long) {
        database.withTransaction {
            dao.clearJournal(patient)
            dao.clearPhotos(patient)
            dao.clearChecks(patient)
            dao.clearSupplements(patient)
            dao.clearRecaps(patient)
            dao.clearInstructions(patient)
            dao.clearReminders(patient)
            dao.removeCachedPatient(patient)
        }
        known.remove("$patient:$patient")
        File(context.filesDir, "cloud/${session.uid}/$patient").listFiles()?.forEach { it.delete() }
    }

    private suspend fun applyEvents(pull: JSONObject, patients: Set<Long>, originalChanged: Boolean): TeamState {
        val history = mutableMapOf<Long,MutableList<TeamReview>>()
        val events = pull.getJSONArray("events")
        val latest = if (events.length()==0) 0L else events.getJSONObject(events.length()-1).getLong("id")
        val refresh = originalChanged || latest != lastEvent || team.patients != patients
        database.withTransaction {
            if (refresh) for (patient in patients + id) {
                val read = dao.getInstruksiForPatient(patient).filter { it.sudahDibaca }.map { it.id }.toSet()
                val seen = dao.getRemindersForUser(patient).filter { it.sudahDibaca }.map { it.id }.toSet()
                dao.clearInstructions(patient)
                dao.clearReminders(patient)
                for (i in 0 until events.length()) {
                    val e = events.getJSONObject(i)
                    if (patient != e.getLong("patient")) continue
                    val actor = e.getLong("actor")
                    val name = e.getString("actor_name")
                    val note = e.getString("note")
                    val time = e.getLong("at_ms")
                    val version = e.getLong("id")
                    when (e.getString("kind")) {
                        "instructions" -> dao.insertInstruksi(InstruksiMedisEntity(version,actor,patient,"$name · $note",time,version in read))
                        "reminders" -> dao.insertReminder(ReminderEntity(version,patient,"$name · $note",time,version in seen))
                        "reviews" -> {
                            val key = localId(patient,e.getLong("cid"),patient==id)
                            val risk = e.getString("risk")
                            history.getOrPut(key) { mutableListOf() }.add(TeamReview(version,name,note,risk,time))
                            dao.applyTeamReview(key,patient,actor,name,risk,note,time)
                        }
                    }
                }
            }
        }
        lastEvent = latest
        val version = pull.getLong("version")
        if (version != team.ruleVersion || team.group.isEmpty()) {
            context.getSharedPreferences("demo_rules_$id",0).edit()
                .putString("rules",pull.getJSONArray("rules").toString()).commit()
        }
        return TeamState(pull.getBoolean("sharing"),pull.getString("team"),patients,
            if (refresh) history else team.history,version)
    }
    private var lastEvent = -1L

    suspend fun exchange(): Boolean {
        val result = session.rpc("team_pull", JSONObject().put("known", known))
        if (result == "null" || result.isBlank()) throw CloudFailure(403, "Profil Embrya belum tersedia.")
        val pull = JSONObject(result)
        id = pull.getLong("id")
        val rows = pull.getJSONArray("profiles")
        val profiles = List(rows.length()) {
            val p = rows.getJSONObject(it)
            val key = p.getLong("id")
            UserEntity(key, p.getString("role"), p.getString("name"),
                if (key == id) email else "profile-$key@local.invalid", "", "",
                if (p.isNull("phone")) null else p.getString("phone"),
                if (p.isNull("hpht")) null else p.getLong("hpht"),
                if (p.isNull("expert")) null else p.getLong("expert"), 0)
        }
        val me = profiles.single { it.id == id }
        val expert = me.role == "PAKAR"
        val patients = profiles.filter { it.role == "IBU_HAMIL" && it.id != id }.map { it.id }.toSet()
        if (expert) dao.getPatientsByPakarId(id).filterNot { it.id in patients }.forEach { purge(it.id) }
        var changed = profiles.any { dao.getUserById(it.id) != it }
        if (changed) dao.cacheProfiles(profiles)
        val arr = pull.getJSONArray("docs")
        for (i in 0 until arr.length()) {
            val doc = arr.getJSONObject(i)
            val target = doc.getLong("subject")
            val rev = doc.getLong("revision")
            val key = "$target:$target"
            if (doc.isNull("body")) continue
            if (target == id && prefs.getLong(key,0) == rev) {
                known.put(key,rev)
                continue
            }
            val raw = doc.getJSONObject("body").toString()
            if (target == id && prefs.contains(key)) {
                val current = snapshot(id)
                if (digest(current) != prefs.getString("hash$key",null) &&
                    current != json.encodeToString(json.decodeFromString<PatientData>(raw))) {
                    throw CloudFailure(409,"Konflik antarperangkat. Perubahan lokal belum dikirim.")
                }
            }
            replacePatient(target,raw)
            if (target==id) prefs.edit().putLong(key,rev).putString("hash$key",digest(snapshot(id))).commit()
            known.put(key,rev)
            changed = true
        }
        val oldEvent = lastEvent
        val nextTeam = applyEvents(pull,patients,changed)
        changed = changed || nextTeam != team || lastEvent != oldEvent
        team = nextTeam
        if (!expert) {
            val key = "$id:$id"
            val text = snapshot(id)
            val hash = digest(text)
            if (hash != prefs.getString("hash$key",null)) {
                val args = JSONObject().put("target",id).put("expected",prefs.getLong(key,0))
                    .put("payload",JSONObject(text))
                val next = session.rpc("patient_save",args).trim().toLong()
                prefs.edit().putLong(key,next).putString("hash$key",hash).commit()
                known.put(key,next)
                changed = true
            }
        }
        return changed
    }
}
