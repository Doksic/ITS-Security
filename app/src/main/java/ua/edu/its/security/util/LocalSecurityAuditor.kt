package ua.edu.its.security.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

/**
 * Клас LocalSecurityAuditor
 * Реалізує автоматизовані механізми захисту згідно з вимогами НД ТЗІ 2.5-004-99
 * та принципами тріади CIA (Confidentiality, Integrity, Availability).
 */
class LocalSecurityAuditor(private val context: Context) {

    private val logFileName = "security_audit.log"

    // ─────────────────────────────────────────────────────────────────────────
    // 1. КОНТРОЛЬ ЦІЛІСНОСТІ (INTEGRITY / КЦЗ)
    // Вимога НД ТЗІ: Забезпечення цілісності програмного коду та даних (КЦЗ-1)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Обчислює SHA-256 хеш рядка даних та порівнює його з еталонним.
     * Дозволяє виявити несанкціоновану зміну конфігураційних файлів або баз даних.
     */
    fun verifyIntegrity(data: String, expectedHash: String): Pair<Boolean, String> {
        val currentHash = calculateHash(data)
        return (currentHash.equals(expectedHash, ignoreCase = true)) to currentHash
    }

    private fun calculateHash(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. СПОСТЕРЕЖНІСТЬ ТА РЕЄСТРАЦІЯ (AUDITING / РЕЄСТРАЦІЯ)
    // Вимога НД ТЗІ: Реєстрація подій, що стосуються безпеки (НРЕ-1)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Записує подію безпеки у захищений файл у внутрішній пам'яті додатку.
     * Використовує Internal Storage, що унеможливлює читання логів іншими додатками або через Logcat.
     */
    suspend fun logSecurityEvent(event: String) = withContext(Dispatchers.IO) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val logEntry = "[$timestamp] SECURITY_EVENT: $event\n"
        
        try {
            context.openFileOutput(logFileName, Context.MODE_APPEND).use {
                it.write(logEntry.toByteArray())
            }
        } catch (e: Exception) {
            // У разі помилки доступу до ФС (Availability issue)
        }
    }

    /**
     * Читає останні події аудиту для відображення адміністратору.
     */
    suspend fun getAuditLogs(): List<String> = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, logFileName)
        if (!file.exists()) return@withContext emptyList<String>()
        file.readLines().takeLast(50).reversed()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. ІДЕНТИФІКАЦІЯ ТА АВТЕНТИФІКАЦІЯ (CONFIDENTIALITY / КРД)
    // Вимога НД ТЗІ: Керування доступом та автентифікація користувачів (КИА-1)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Валідує пароль/ПІН на відповідність політиці безпеки.
     * Перевіряє довжину, наявність цифр/літер та блокує "слабкі" паролі.
     */
    fun validateCredentials(input: String): ValidationResult {
        if (input.length < 8) return ValidationResult.TooShort
        
        // Перевірка на слабкі комбінації (Вимога щодо стійкості паролів)
        val weakPasswords = listOf("12345678", "password", "qwertyui", "admin123")
        if (weakPasswords.contains(input.lowercase())) return ValidationResult.TooWeak

        val hasLetter = input.any { it.isLetter() }
        val hasDigit = input.any { it.isDigit() }
        
        return if (hasLetter && hasDigit) ValidationResult.Success else ValidationResult.LowComplexity
    }

    sealed class ValidationResult {
        object Success : ValidationResult()
        object TooShort : ValidationResult()
        object TooWeak : ValidationResult()
        object LowComplexity : ValidationResult()
    }
}
