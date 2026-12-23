package com.example.data

import com.example.util.KannadaNumberConverter
import kotlinx.coroutines.flow.Flow

const val LOCAL_OFFLINE_OWNER = "local_offline"

class ProposalRepository(
    private val dao: ProposalDao,
    private val cloudSync: FirestoreSyncRepository
) {
    fun observeAllProposals(): Flow<List<ProposalEntity>> =
        dao.observeAllProposals()

    suspend fun getProposal(localId: String): ProposalEntity? =
        dao.getProposalById(localId)

    suspend fun saveLocally(proposal: ProposalEntity): ProposalEntity {
        val kannadaWords = if (proposal.valuationAmount > 0L) {
            KannadaNumberConverter.toKannadaRupees(proposal.valuationAmount)
        } else {
            ""
        }
        val stamped = proposal.copy(
            userId = proposal.userId.ifBlank { LOCAL_OFFLINE_OWNER },
            valuationAmountKannada = kannadaWords,
            syncStatus = SyncStatus.LOCAL_ONLY.name,
            syncError = "",
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertProposal(stamped)
        return stamped
    }

    suspend fun deleteProposal(proposal: ProposalEntity, currentUid: String?) {
        dao.deleteProposal(proposal.localId)
        if (currentUid != null && proposal.currentSyncStatus == SyncStatus.SYNCED) {
            cloudSync.deleteProposalFromCloud(proposal.localId)
        }
    }

    suspend fun syncOneToCloud(proposal: ProposalEntity, currentUid: String): Result<Unit> {
        dao.updateSyncState(
            proposal.localId,
            proposal.userId.ifBlank { LOCAL_OFFLINE_OWNER },
            SyncStatus.SYNCING.name,
            "",
            proposal.lastSyncedAt
        )
        val result = cloudSync.pushProposalWithAttachments(proposal)
        if (result.isSuccess) {
            val resolvedOwner = if (proposal.userId.isBlank() || proposal.userId == LOCAL_OFFLINE_OWNER) {
                currentUid
            } else {
                proposal.userId
            }
            dao.updateSyncState(
                proposal.localId,
                resolvedOwner,
                SyncStatus.SYNCED.name,
                "",
                System.currentTimeMillis()
            )
        } else {
            val errMsg = result.exceptionOrNull()?.localizedMessage ?: "Sync failed"
            dao.updateSyncState(
                proposal.localId,
                proposal.userId.ifBlank { LOCAL_OFFLINE_OWNER },
                SyncStatus.ERROR.name,
                errMsg.take(200),
                proposal.lastSyncedAt
            )
        }
        return result
    }

    suspend fun syncAllPending(currentUid: String): SyncSummary {
        val pending = dao.getUnsyncedProposals()
        var syncedCount = 0
        var failedCount = 0
        var lastError: String? = null
        for (item in pending) {
            if (item.beneficiaryName.isBlank()) {
                failedCount++
                lastError = "Add beneficiary name before syncing."
                continue
            }
            val res = syncOneToCloud(item, currentUid)
            if (res.isSuccess) syncedCount++
            else {
                failedCount++
                lastError = res.exceptionOrNull()?.localizedMessage ?: "Network unavailable"
            }
        }
        return SyncSummary(syncedCount, failedCount, lastError)
    }
}

data class SyncSummary(
    val syncedCount: Int,
    val failedCount: Int,
    val lastError: String? = null
)
