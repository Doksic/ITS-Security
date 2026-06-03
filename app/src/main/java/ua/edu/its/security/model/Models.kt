package ua.edu.its.security.model

import ua.edu.its.security.R
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

// ──────────────────────────────────────────────
// CIA-тріада
// ──────────────────────────────────────────────

data class CIAAssessment(
    val dataType: DataType = DataType.CONFIDENTIAL,
    val accessControl: Float = 3f,
    val encryption: Float = 3f,
    val accessAudit: Float = 3f,
    val integrityControl: Float = 3f,
    val modificationProtection: Float = 3f,
    val backup: Float = 2f,
    val digitalSignature: Float = 2f,
    val slaLevel: Float = 3f,
    val faultTolerance: Float = 3f,
    val ddosProtection: Float = 2f,
    val monitoring: Float = 3f
) : Serializable {

    val confidentialityScore: Float
        get() = (accessControl + encryption + accessAudit) / 3f

    val integrityScore: Float
        get() = (integrityControl + modificationProtection + backup + digitalSignature) / 4f

    val availabilityScore: Float
        get() = (slaLevel + faultTolerance + ddosProtection + monitoring) / 4f

    val totalScore: Float
        get() = (confidentialityScore * 0.40f + integrityScore * 0.35f + availabilityScore * 0.25f) / 5f * 100f

    val level: ProtectionLevel
        get() = ProtectionLevel.fromScore(totalScore)
}

enum class DataType(val labelRes: Int, val weight: Float) {
    STATE_SECRET(R.string.datatype_state_secret, 5f),
    PERSONAL_DATA(R.string.datatype_personal_data, 4f),
    CONFIDENTIAL(R.string.datatype_confidential, 3f),
    CORPORATE(R.string.datatype_corporate, 2f),
    PUBLIC(R.string.datatype_public, 1f)
}

// ──────────────────────────────────────────────
// CVSS v3.1
// ──────────────────────────────────────────────

data class Vulnerability(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val component: String,
    val attackVector: AttackVector = AttackVector.NETWORK,
    val attackComplexity: AttackComplexity = AttackComplexity.LOW,
    val privilegesRequired: PrivilegesRequired = PrivilegesRequired.NONE,
    val userInteraction: UserInteraction = UserInteraction.NONE,
    val impactC: Impact = Impact.HIGH,
    val impactI: Impact = Impact.HIGH,
    val impactA: Impact = Impact.HIGH,
    val addedDate: String = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
) : Serializable {

    val cvssScore: Float
        get() {
            val iss = 1f - (1f - impactC.value) * (1f - impactI.value) * (1f - impactA.value)
            if (iss == 0f) return 0f
            val impact = 6.42f * iss
            val exploitability = 8.22f * attackVector.value * attackComplexity.value *
                    privilegesRequired.value * userInteraction.value
            return minOf(10f, (impact + exploitability) * 1.08f)
                .let { (Math.round(it * 10f) / 10f).toFloat() }
        }

    val severity: VulnerabilitySeverity
        get() = VulnerabilitySeverity.fromScore(cvssScore)
}

enum class AttackVector(val labelRes: Int, val value: Float) {
    NETWORK(R.string.av_network, 0.85f),
    ADJACENT(R.string.av_adjacent, 0.62f),
    LOCAL(R.string.av_local, 0.55f),
    PHYSICAL(R.string.av_physical, 0.20f)
}

enum class AttackComplexity(val labelRes: Int, val value: Float) {
    LOW(R.string.ac_low, 0.77f),
    HIGH(R.string.ac_high, 0.44f)
}

enum class PrivilegesRequired(val labelRes: Int, val value: Float) {
    NONE(R.string.pr_none, 0.85f),
    LOW(R.string.pr_low, 0.62f),
    HIGH(R.string.pr_high, 0.27f)
}

enum class UserInteraction(val labelRes: Int, val value: Float) {
    NONE(R.string.ui_none, 0.85f),
    REQUIRED(R.string.ui_required, 0.62f)
}

enum class Impact(val labelRes: Int, val value: Float) {
    HIGH(R.string.impact_high, 0.56f),
    LOW(R.string.impact_low, 0.22f),
    NONE(R.string.impact_none, 0.00f)
}

enum class VulnerabilitySeverity(val labelRes: Int, val colorRes: Int) {
    CRITICAL(R.string.severity_critical, android.R.color.holo_red_dark),
    HIGH(R.string.severity_high, android.R.color.holo_orange_dark),
    MEDIUM(R.string.severity_medium, android.R.color.holo_blue_dark),
    LOW(R.string.severity_low, android.R.color.holo_green_dark),
    NONE(R.string.severity_none, android.R.color.darker_gray);

    companion object {
        fun fromScore(score: Float) = when {
            score >= 9.0f -> CRITICAL
            score >= 7.0f -> HIGH
            score >= 4.0f -> MEDIUM
            score > 0f    -> LOW
            else          -> NONE
        }
    }
}

// ──────────────────────────────────────────────
// Індекс захищеності (ІІЗ)
// ──────────────────────────────────────────────

data class SecurityIndexAssessment(
    val securityPolicy: Float = 5f,
    val staffTraining: Float = 5f,
    val incidentManagement: Float = 4f,
    val securityAudit: Float = 4f,
    val firewall: Float = 6f,
    val siemIdsIps: Float = 4f,
    val vpnTls: Float = 6f,
    val antivirus: Float = 7f,
    val vulnerabilityScanning: Float = 4f,
    val accessControl: Float = 6f,
    val cctv: Float = 5f
) : Serializable {

    val orgScore: Float
        get() = (securityPolicy + staffTraining + incidentManagement + securityAudit) / 4f

    val techScore: Float
        get() = (firewall + siemIdsIps + vpnTls + antivirus + vulnerabilityScanning) / 5f

    val physScore: Float
        get() = (accessControl + cctv) / 2f

    val iizScore: Int
        get() = Math.round(orgScore * 0.35f * 10f + techScore * 0.45f * 10f + physScore * 0.20f * 10f)

    val level: ProtectionLevel
        get() = ProtectionLevel.fromScore(iizScore.toFloat())
}

enum class ProtectionLevel(val labelRes: Int) {
    HIGH(R.string.level_high),
    SUFFICIENT(R.string.level_sufficient),
    BASIC(R.string.level_basic),
    CRITICAL(R.string.level_critical_low);

    companion object {
        fun fromScore(score: Float) = when {
            score >= 80f -> HIGH
            score >= 60f -> SUFFICIENT
            score >= 40f -> BASIC
            else         -> CRITICAL
        }
    }
}

enum class SecurityClass(val labelRes: Int) {
    CLASS_3(R.string.class_3),
    CLASS_2(R.string.class_2),
    CLASS_1(R.string.class_1)
}

data class AssessmentResult(
    val systemName: String = "",
    val authorName: String = "",
    val securityClass: SecurityClass = SecurityClass.CLASS_2,
    val date: String = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()),
    val cia: CIAAssessment? = null,
    val securityIndex: SecurityIndexAssessment? = null,
    val vulnerabilities: List<Vulnerability> = emptyList()
) : Serializable {

    val criticalVulns: Int get() = vulnerabilities.count { it.severity == VulnerabilitySeverity.CRITICAL }
    val highVulns: Int get() = vulnerabilities.count { it.severity == VulnerabilitySeverity.HIGH }
    val mediumVulns: Int get() = vulnerabilities.count { it.severity == VulnerabilitySeverity.MEDIUM }
    val lowVulns: Int get() = vulnerabilities.count { it.severity == VulnerabilitySeverity.LOW }

    val avgCvss: Float?
        get() = if (vulnerabilities.isEmpty()) null
        else vulnerabilities.map { it.cvssScore }.average().toFloat()

    fun getRecommendations(getString: (Int, Int?) -> String): List<String> {
        val recs = mutableListOf<String>()
        if (criticalVulns > 0)
            recs.add(getString(R.string.rec_critical, criticalVulns))
        cia?.let {
            if (it.confidentialityScore < 3f)
                recs.add(getString(R.string.rec_conf, null))
            if (it.integrityScore < 3f)
                recs.add(getString(R.string.rec_integ, null))
            if (it.availabilityScore < 3f)
                recs.add(getString(R.string.rec_avail, null))
        }
        securityIndex?.let {
            if (it.orgScore < 5f)
                recs.add(getString(R.string.rec_org, null))
            if (it.techScore < 5f)
                recs.add(getString(R.string.rec_tech, null))
            if (it.physScore < 5f)
                recs.add(getString(R.string.rec_phys, null))
        }
        if (recs.isEmpty())
            recs.add(getString(R.string.rec_ok, null))
        return recs
    }
}