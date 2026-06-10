package com.example.data.local

import androidx.room.*
import com.example.data.model.StakeholderEntity
import com.example.data.model.VerificationRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface MahaDao {
    @Query("SELECT * FROM stakeholders")
    fun getAllStakeholders(): Flow<List<StakeholderEntity>>

    @Query("SELECT * FROM stakeholders")
    suspend fun getAllStakeholdersList(): List<StakeholderEntity>

    @Query("SELECT * FROM stakeholders WHERE id = :id")
    suspend fun getStakeholderById(id: String): StakeholderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStakeholder(stakeholder: StakeholderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStakeholders(list: List<StakeholderEntity>)

    @Query("DELETE FROM stakeholders")
    suspend fun clearStakeholders()

    @Query("SELECT * FROM verification_records")
    fun getAllVerificationRecordsFlow(): Flow<List<VerificationRecord>>

    @Query("SELECT * FROM verification_records")
    suspend fun getAllVerificationRecords(): List<VerificationRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerificationRecord(record: VerificationRecord)

    @Query("SELECT * FROM verification_records WHERE stakeholderId = :id")
    suspend fun getVerificationRecordById(id: String): VerificationRecord?

    @Query("SELECT * FROM verification_records WHERE syncStatus = 'PENDING'")
    suspend fun getPendingSyncRecords(): List<VerificationRecord>

    @Query("UPDATE verification_records SET syncStatus = :status WHERE stakeholderId = :id")
    suspend fun updateSyncStatus(id: String, status: String)

    @Delete
    suspend fun deleteVerificationRecord(record: VerificationRecord)
}
