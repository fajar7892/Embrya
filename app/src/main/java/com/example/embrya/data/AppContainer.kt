package com.example.embrya.data

import android.content.Context
import com.example.embrya.data.local.EmbryaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class AppContainer(context: Context) {
    val database: EmbryaDatabase by lazy {
        EmbryaDatabase.getDatabase(context, CoroutineScope(Dispatchers.IO))
    }

    val dao by lazy { database.embryoDao() }

    val sessionManager: SessionManager by lazy { SessionManager(context) }

    val authRepository: AuthRepository by lazy { AuthRepository(dao) }
}
