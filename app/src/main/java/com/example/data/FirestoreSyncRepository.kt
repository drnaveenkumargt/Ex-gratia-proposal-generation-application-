package com.example.data

import com.example.util.PhotoWatermarkUtil
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.io.File

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before syncing to cloud.")

    suspend fun pushProposalWithAttachments(proposal: ProposalEntity): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in with Google to sync proposals."))
        val docPath = "users/$uid/proposals/${proposal.localId}"
        return try {
            check(
                proposal.userId.isBlank() ||
                    proposal.userId == "local_offline" ||
                    proposal.userId == uid
            ) { "Signed-in account changed; refusing cross-user sync." }
            require(proposal.beneficiaryName.isNotBlank()) { "Beneficiary name is required before syncing." }

            val docRef = db.collection("users").document(uid)
                .collection("proposals").document(proposal.localId)

            val existingSnap = docRef.get().await()
            val payload = buildNestedPayload(uid, proposal, isCreate = !existingSnap.exists())

            if (existingSnap.exists()) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }

            // Sync compressed JPEG thumbnails in /attachments subcollection
            AttachmentType.entries.forEach { type ->
                val path = proposal.photoPathFor(type)
                if (path.isNotBlank() && File(path).exists()) {
                    val base64 = PhotoWatermarkUtil.compressToBase64ForCloud(path)
                    if (base64 != null) {
                        val attRef = docRef.collection("attachments").document(type.docId)
                        val attSnap = attRef.get().await()
                        val attMap = mutableMapOf<String, Any>(
                            "mimeType" to "image/jpeg",
                            "base64Data" to base64,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        if (type == AttachmentType.BEFORE_PM) {
                            proposal.beforePmLat?.let { attMap["latitude"] = it }
                            proposal.beforePmLon?.let { attMap["longitude"] = it }
                            if (proposal.beforePmTime.isNotBlank()) attMap["capturedAt"] = proposal.beforePmTime
                        } else if (type == AttachmentType.AFTER_PM) {
                            proposal.afterPmLat?.let { attMap["latitude"] = it }
                            proposal.afterPmLon?.let { attMap["longitude"] = it }
                            if (proposal.afterPmTime.isNotBlank()) attMap["capturedAt"] = proposal.afterPmTime
                        }
                        if (attSnap.exists()) {
                            attRef.update(attMap).await()
                        } else {
                            attMap["userId"] = uid
                            attMap["attachmentType"] = type.docId
                            attMap["createdAt"] = FieldValue.serverTimestamp()
                            attRef.set(attMap).await()
                        }
                    }
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProposalFromCloud(proposalId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val docPath = "users/$uid/proposals/$proposalId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("proposals").document(proposalId)
            val atts = docRef.collection("attachments").get().await()
            for (d in atts.documents) {
                d.reference.delete().await()
            }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun buildNestedPayload(
        uid: String,
        p: ProposalEntity,
        isCreate: Boolean
    ): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "schemeType" to p.scheme.name,
            "beneficiaryName" to p.beneficiaryName.trim().take(150),
            "village" to p.village.trim().take(120),
            "category" to p.beneficiaryCategory.name,
            "valuationAmount" to p.valuationAmount.coerceIn(0L, 5_000_000L),
            "proposalDate" to p.proposalDate.take(40),
            "officer" to mapOf(
                "institutionName" to p.institutionName,
                "institutionTaluk" to p.institutionTaluk,
                "institutionDistrict" to p.institutionDistrict,
                "vetOfficerName" to p.vetOfficerName,
                "vetOfficerKvc" to p.vetOfficerKvc,
                "vetOfficerMobile" to p.vetOfficerMobile,
                "financialYear" to p.financialYear
            ),
            "beneficiary" to mapOf(
                "title" to p.beneficiaryTitle,
                "relationPrefix" to p.relationPrefix,
                "fatherSpouseName" to p.fatherSpouseName,
                "taluk" to p.taluk,
                "district" to p.district,
                "assemblyConstituency" to p.assemblyConstituency,
                "pinCode" to p.pinCode,
                "mobileNumber" to p.mobileNumber,
                "aadhaarNumber" to p.aadhaarNumber,
                "fruitsId" to p.fruitsId
            ),
            "bank" to mapOf(
                "bankName" to p.bankName,
                "bankBranch" to p.bankBranch,
                "accountNumber" to p.accountNumber,
                "ifscCode" to p.ifscCode,
                "ridNumber" to p.ridNumber
            ),
            "incident" to mapOf(
                "dateOfDeath" to p.dateOfDeath,
                "placeOfDeath" to p.placeOfDeath,
                "timeOfDeath" to p.timeOfDeath,
                "postmortemDate" to p.postmortemDate,
                "postmortemPlace" to p.postmortemPlace,
                "postmortemTime" to p.postmortemTime,
                "causeOfDeath" to p.causeOfDeath,
                "animalCount" to p.animalCount.coerceIn(0, 500),
                "lambCount3To6" to p.lambCount3To6.coerceIn(0, 500),
                "adultCountAbove6" to p.adultCountAbove6.coerceIn(0, 500),
                "speciesBreed" to p.speciesBreed,
                "sex" to p.sex,
                "age" to p.age,
                "identificationMarks" to p.identificationMarks,
                "earTagNumber" to p.earTagNumber,
                "estimatedMarketValue" to p.estimatedMarketValue.coerceIn(0L, 5_000_000L),
                "valuationAmountKannada" to p.valuationAmountKannada
            ),
            "flags" to mapOf(
                "firAttached" to p.firAttached,
                "compensationElsewhere" to p.compensationElsewhere,
                "compensationElsewhereDetails" to p.compensationElsewhereDetails,
                "notInsuredConfirmed" to p.notInsuredConfirmed,
                "noEarTagDeclaration" to p.noEarTagDeclaration,
                "bharatPashudhanVerified" to p.bharatPashudhanVerified,
                "ahvsFormat10Filled" to p.ahvsFormat10Filled,
                "labReportAttached" to p.labReportAttached,
                "otherDetails" to p.otherDetails
            ),
            "postmortem" to mapOf(
                "generalCondition" to p.pmGeneralCondition,
                "externalExam" to p.pmExternalExam,
                "internalExam" to p.pmInternalExam,
                "opinion" to p.pmOpinion,
                "beforePmLat" to (p.beforePmLat ?: 0.0),
                "beforePmLon" to (p.beforePmLon ?: 0.0),
                "beforePmTime" to p.beforePmTime,
                "afterPmLat" to (p.afterPmLat ?: 0.0),
                "afterPmLon" to (p.afterPmLon ?: 0.0),
                "afterPmTime" to p.afterPmTime
            ),
            "mediaFlags" to mapOf(
                "hasBeforePmPhoto" to p.beforePmPhotoPath.isNotBlank(),
                "hasAfterPmPhoto" to p.afterPmPhotoPath.isNotBlank(),
                "hasPassbookPhoto" to p.passbookPhotoPath.isNotBlank(),
                "hasAadhaarPhoto" to p.aadhaarPhotoPath.isNotBlank(),
                "hasCasteCertPhoto" to p.casteCertPhotoPath.isNotBlank(),
                "hasFirPhoto" to p.firPhotoPath.isNotBlank(),
                "hasLabReportPhoto" to p.labReportPhotoPath.isNotBlank()
            ),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            map["userId"] = uid
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}
