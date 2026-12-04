package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MangoDao {
    // Accounts
    @Query("SELECT * FROM local_accounts WHERE username = :username LIMIT 1")
    suspend fun getAccountByUsername(username: String): LocalAccountEntity?

    @Query("SELECT * FROM local_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getAccountById(userId: String): LocalAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: LocalAccountEntity)

    @Query("UPDATE local_accounts SET passwordHash = :passwordHash, passwordSalt = :passwordSalt WHERE userId = :userId")
    suspend fun updateAccountPassword(userId: String, passwordHash: String, passwordSalt: String)

    // Profile
    @Query("SELECT * FROM local_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<LocalProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LocalProfileEntity)

    // Disease Reports
    @Query("SELECT * FROM local_disease_reports WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeDiseaseReports(userId: String): Flow<List<LocalDiseaseReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiseaseReport(item: LocalDiseaseReportEntity)

    @Query("DELETE FROM local_disease_reports WHERE id = :id AND userId = :userId")
    suspend fun deleteDiseaseReport(userId: String, id: String)

    // Fertilizer Plans
    @Query("SELECT * FROM local_fertilizer_plans WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeFertilizerPlans(userId: String): Flow<List<LocalFertilizerPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFertilizerPlan(item: LocalFertilizerPlanEntity)

    @Query("DELETE FROM local_fertilizer_plans WHERE id = :id AND userId = :userId")
    suspend fun deleteFertilizerPlan(userId: String, id: String)

    // Pesticide Calcs
    @Query("SELECT * FROM local_pesticide_calcs WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observePesticideCalcs(userId: String): Flow<List<LocalPesticideCalcEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPesticideCalc(item: LocalPesticideCalcEntity)

    @Query("DELETE FROM local_pesticide_calcs WHERE id = :id AND userId = :userId")
    suspend fun deletePesticideCalc(userId: String, id: String)

    // Chat Messages
    @Query("SELECT * FROM local_chat_messages WHERE userId = :userId ORDER BY createdAtMillis ASC")
    fun observeChatMessages(userId: String): Flow<List<LocalChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChatMessage(item: LocalChatMessageEntity)

    @Query("DELETE FROM local_chat_messages WHERE userId = :userId")
    suspend fun deleteAllChatMessages(userId: String)

    // Farming Notes
    @Query("SELECT * FROM local_farming_notes WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeFarmingNotes(userId: String): Flow<List<LocalFarmingNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFarmingNote(item: LocalFarmingNoteEntity)

    @Query("DELETE FROM local_farming_notes WHERE id = :id AND userId = :userId")
    suspend fun deleteFarmingNote(userId: String, id: String)
}
