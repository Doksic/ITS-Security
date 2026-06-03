package ua.edu.its.security.db

import androidx.room.*

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun register(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE login = :login LIMIT 1")
    suspend fun getUserByLogin(login: String): UserEntity?

    @Query("SELECT login FROM users")
    suspend fun getAllLogins(): List<String>
}

@Dao
interface VulnerabilityDao {
    @Insert
    suspend fun insert(v: VulnerabilityEntity)

    @Query("SELECT * FROM vulnerabilities WHERE userLogin = :login ORDER BY id DESC")
    suspend fun getForUser(login: String): List<VulnerabilityEntity>

    @Delete
    suspend fun delete(v: VulnerabilityEntity)
    
    @Query("DELETE FROM vulnerabilities WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ReportDao {
    @Insert
    suspend fun insert(r: ReportEntity)

    @Query("SELECT * FROM assessment_reports WHERE userLogin = :login ORDER BY id DESC")
    suspend fun getForUser(login: String): List<ReportEntity>

    @Delete
    suspend fun delete(r: ReportEntity)
}
