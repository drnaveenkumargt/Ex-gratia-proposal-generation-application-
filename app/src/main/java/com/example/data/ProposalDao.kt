package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProposalDao {
    @Query("SELECT * FROM proposals ORDER BY updatedAtMillis DESC")
    fun observeAllProposals(): Flow<List<ProposalEntity>>

    @Query("SELECT * FROM proposals WHERE localId = :localId LIMIT 1")
    suspend fun getProposalById(localId: String): ProposalEntity?

    @Query("SELECT * FROM proposals WHERE syncStatus != 'SYNCED' ORDER BY updatedAtMillis DESC")
    suspend fun getUnsyncedProposals(): List<ProposalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProposal(proposal: ProposalEntity)

    @Query("DELETE FROM proposals WHERE localId = :localId")
    suspend fun deleteProposal(localId: String)

    @Query(
        "UPDATE proposals SET userId = :ownerUid, syncStatus = :status, syncError = :error, lastSyncedAt = :syncedAt WHERE localId = :localId"
    )
    suspend fun updateSyncState(
        localId: String,
        ownerUid: String,
        status: String,
        error: String,
        syncedAt: Long?
    )
}
