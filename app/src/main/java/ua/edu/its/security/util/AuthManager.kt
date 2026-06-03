package ua.edu.its.security.util

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ua.edu.its.security.db.AppDatabase
import ua.edu.its.security.db.UserEntity

class AuthManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("users_prefs", Context.MODE_PRIVATE)
    private val db = AppDatabase.getDatabase(context)

    suspend fun registerUser(login: String, pass: String): Boolean = withContext(Dispatchers.IO) {
        val existing = db.userDao().getUserByLogin(login)
        if (existing != null) return@withContext false
        
        db.userDao().register(UserEntity(login, pass))
        // Keep login-password in prefs for the "Saved accounts" quick fill feature 
        // as requested by user previously, though real db handles auth now
        prefs.edit().putString(login, pass).apply()
        true
    }

    suspend fun loginUser(login: String, pass: String): Boolean = withContext(Dispatchers.IO) {
        val user = db.userDao().getUserByLogin(login)
        val success = user != null && user.passwordHash == pass
        if (success) {
            prefs.edit().putString("last_login", login).apply()
        }
        success
    }

    suspend fun getAllSavedLogins(): List<String> = withContext(Dispatchers.IO) {
        db.userDao().getAllLogins()
    }

    fun getPasswordFor(login: String): String? {
        return prefs.getString(login, null)
    }

    fun getCurrentUserLogin(): String? {
        return prefs.getString("last_login", null)
    }
}
