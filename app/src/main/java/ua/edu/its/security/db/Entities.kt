package ua.edu.its.security.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import ua.edu.its.security.model.*

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val login: String,
    val passwordHash: String
)

@Entity(tableName = "vulnerabilities")
data class VulnerabilityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userLogin: String,
    val name: String,
    val component: String,
    val attackVector: String,
    val attackComplexity: String,
    val privilegesRequired: String,
    val userInteraction: String,
    val impactC: String,
    val impactI: String,
    val impactA: String,
    val addedDate: String,
    val cvssScore: Float,
    val severity: String
)

@Entity(tableName = "assessment_reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userLogin: String,
    val systemName: String,
    val authorName: String,
    val securityClass: String,
    val date: String,
    val totalCiaScore: Float,
    val iizScore: Int,
    val reportText: String
)
