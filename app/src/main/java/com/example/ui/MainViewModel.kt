package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttachmentType
import com.example.data.LOCAL_OFFLINE_OWNER
import com.example.data.OfficerDefaults
import com.example.data.ProposalEntity
import com.example.data.ProposalRepository
import com.example.data.SchemeType
import com.example.util.KannadaNumberConverter
import com.example.util.PhotoWatermarkUtil
import com.example.util.pdf.ExGratiaPdfGenerator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed interface AppScreen {
    data object Home : AppScreen
    data object Form : AppScreen
    data object Detail : AppScreen
    data class Camera(val attachmentType: AttachmentType) : AppScreen
}

class MainViewModel(
    private val repository: ProposalRepository
) : ViewModel() {

    val proposals: StateFlow<List<ProposalEntity>> = repository.observeAllProposals()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _draft = MutableStateFlow(ProposalEntity(userId = LOCAL_OFFLINE_OWNER))
    val draft: StateFlow<ProposalEntity> = _draft.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isGeneratingPdf = MutableStateFlow(false)
    val isGeneratingPdf: StateFlow<Boolean> = _isGeneratingPdf.asStateFlow()

    private val _lastGeneratedPdf = MutableStateFlow<File?>(null)
    val lastGeneratedPdf: StateFlow<File?> = _lastGeneratedPdf.asStateFlow()

    private val _showSignInDialog = MutableStateFlow(false)
    val showSignInDialog: StateFlow<Boolean> = _showSignInDialog.asStateFlow()

    private var pendingSyncAll: Boolean = false
    private var pendingSyncProposal: ProposalEntity? = null

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    fun startNewProposal(scheme: SchemeType, currentUid: String?) {
        val initialValuation = if (scheme == SchemeType.SHEEP_GOAT) {
            OfficerDefaults.ADULT_SHEEP_RATE_RS
        } else {
            OfficerDefaults.CATTLE_MAX_RATE_RS
        }
        _lastGeneratedPdf.value = null
        _draft.value = ProposalEntity(
            userId = currentUid ?: LOCAL_OFFLINE_OWNER,
            schemeType = scheme.name,
            speciesBreed = if (scheme == SchemeType.CATTLE) "ಹಸು (HF Cross)" else "ಕುರಿ (Local)",
            age = if (scheme == SchemeType.CATTLE) "4 ವರ್ಷ" else "14 ತಿಂಗಳು",
            lambCount3To6 = 0,
            adultCountAbove6 = if (scheme == SchemeType.SHEEP_GOAT) 1 else 0,
            animalCount = 1,
            estimatedMarketValue = if (scheme == SchemeType.CATTLE) 35000L else initialValuation,
            valuationAmount = initialValuation,
            valuationAmountKannada = KannadaNumberConverter.toKannadaRupees(initialValuation)
        )
        _screen.value = AppScreen.Form
    }

    fun openDetail(proposal: ProposalEntity) {
        _lastGeneratedPdf.value = null
        _draft.value = proposal
        _screen.value = AppScreen.Detail
    }

    fun openEdit(proposal: ProposalEntity) {
        _draft.value = proposal
        _screen.value = AppScreen.Form
    }

    fun updateDraft(transform: (ProposalEntity) -> ProposalEntity) {
        _draft.value = transform(_draft.value)
    }

    fun openGpsCamera(type: AttachmentType) {
        _screen.value = AppScreen.Camera(type)
    }

    fun navigateBack() {
        _screen.value = when (_screen.value) {
            is AppScreen.Camera -> AppScreen.Form
            AppScreen.Form -> AppScreen.Home
            AppScreen.Detail -> AppScreen.Home
            AppScreen.Home -> AppScreen.Home
        }
    }

    fun onGpsPhotoCaptured(
        type: AttachmentType,
        savedPath: String,
        lat: Double?,
        lon: Double?,
        capturedAt: String
    ) {
        _draft.value = when (type) {
            AttachmentType.BEFORE_PM -> _draft.value.copy(
                beforePmPhotoPath = savedPath,
                beforePmLat = lat,
                beforePmLon = lon,
                beforePmTime = capturedAt
            )
            AttachmentType.AFTER_PM -> _draft.value.copy(
                afterPmPhotoPath = savedPath,
                afterPmLat = lat,
                afterPmLon = lon,
                afterPmTime = capturedAt
            )
            else -> _draft.value.withPhotoPath(type, savedPath)
        }
        _messages.tryEmit("GPS photo watermarked & attached.")
        _screen.value = AppScreen.Form
    }

    fun onDocumentPicked(context: Context, type: AttachmentType, uri: Uri) {
        viewModelScope.launch {
            val file = PhotoWatermarkUtil.saveDocumentFromUri(
                context = context,
                uri = uri,
                proposalId = _draft.value.localId,
                attachmentType = type
            )
            if (file != null) {
                _draft.value = _draft.value.withPhotoPath(type, file.absolutePath)
                if (type == AttachmentType.FIR) {
                    _draft.value = _draft.value.copy(firAttached = true)
                } else if (type == AttachmentType.LAB_REPORT) {
                    _draft.value = _draft.value.copy(labReportAttached = true)
                }
                _messages.tryEmit("${type.labelEn} attached.")
            } else {
                _messages.tryEmit("Could not read selected image.")
            }
        }
    }

    fun saveDraftAndOpenDetail() {
        val current = _draft.value
        if (current.beneficiaryName.isBlank()) {
            _messages.tryEmit("Please enter Beneficiary Name before saving.")
            return
        }
        viewModelScope.launch {
            val saved = repository.saveLocally(current)
            _draft.value = saved
            _messages.tryEmit("Saved offline locally.")
            _screen.value = AppScreen.Detail
        }
    }

    fun saveAndGeneratePdf(context: Context, openAfter: Boolean = true) {
        val current = _draft.value
        if (current.beneficiaryName.isBlank()) {
            _messages.tryEmit("Please enter Beneficiary Name before generating PDF.")
            return
        }
        viewModelScope.launch {
            val saved = repository.saveLocally(current)
            _draft.value = saved
            _screen.value = AppScreen.Detail
            generatePdfInternal(context, saved, if (openAfter) PdfAction.OPEN else PdfAction.NONE)
        }
    }

    fun generatePdfForCurrent(context: Context, action: PdfAction = PdfAction.OPEN) {
        viewModelScope.launch {
            generatePdfInternal(context, _draft.value, action)
        }
    }

    private suspend fun generatePdfInternal(
        context: Context,
        proposal: ProposalEntity,
        action: PdfAction
    ) {
        _isGeneratingPdf.value = true
        val res = ExGratiaPdfGenerator.generateBundledPdf(context, proposal)
        _isGeneratingPdf.value = false
        res.onSuccess { file ->
            _lastGeneratedPdf.value = file
            _messages.tryEmit("A4 Kannada PDF ready (${file.name}).")
            when (action) {
                PdfAction.OPEN -> ExGratiaPdfGenerator.openPdf(context, file)
                PdfAction.SHARE -> ExGratiaPdfGenerator.sharePdf(context, file)
                PdfAction.PRINT -> ExGratiaPdfGenerator.printPdf(context, file)
                PdfAction.NONE -> Unit
            }
        }.onFailure { err ->
            _messages.tryEmit("PDF error: ${err.localizedMessage ?: "Failed"}")
        }
    }

    fun requestSignInDialog() {
        pendingSyncAll = false
        pendingSyncProposal = null
        _showSignInDialog.value = true
    }

    fun dismissSignInDialog() {
        _showSignInDialog.value = false
        pendingSyncAll = false
        pendingSyncProposal = null
    }

    fun onCloudSignInCompleted(uid: String) {
        _showSignInDialog.value = false
        val single = pendingSyncProposal
        val all = pendingSyncAll
        pendingSyncProposal = null
        pendingSyncAll = false
        when {
            single != null -> syncSingleProposal(single, uid)
            all -> syncAllPending(uid)
            else -> _messages.tryEmit("Signed in. Ready to sync to Cloud Firestore.")
        }
    }

    fun syncSingleProposal(proposal: ProposalEntity, currentUid: String?) {
        if (currentUid.isNullOrBlank()) {
            pendingSyncProposal = proposal
            pendingSyncAll = false
            _showSignInDialog.value = true
            return
        }
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.syncOneToCloud(proposal, currentUid)
            _isSyncing.value = false
            res.onSuccess {
                repository.getProposal(proposal.localId)?.let { _draft.value = it }
                _messages.tryEmit("Synced to Cloud Firestore.")
            }.onFailure { e ->
                _messages.tryEmit("Cloud sync failed: ${e.localizedMessage ?: "Check internet"}")
            }
        }
    }

    fun syncAllPending(currentUid: String?) {
        if (currentUid.isNullOrBlank()) {
            pendingSyncAll = true
            pendingSyncProposal = null
            _showSignInDialog.value = true
            return
        }
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            val summary = repository.syncAllPending(currentUid)
            _isSyncing.value = false
            val msg = when {
                summary.syncedCount == 0 && summary.failedCount == 0 -> "All saved cases are already synced."
                summary.failedCount == 0 -> "Synced ${summary.syncedCount} proposal(s) to Cloud Firestore."
                else -> "Synced ${summary.syncedCount}, failed ${summary.failedCount}. ${summary.lastError ?: ""}"
            }
            _messages.tryEmit(msg.trim())
        }
    }

    fun deleteProposal(proposal: ProposalEntity, currentUid: String?) {
        viewModelScope.launch {
            repository.deleteProposal(proposal, currentUid)
            _messages.tryEmit("Proposal deleted.")
            if (_screen.value == AppScreen.Detail && _draft.value.localId == proposal.localId) {
                _screen.value = AppScreen.Home
            }
        }
    }
}

enum class PdfAction { OPEN, SHARE, PRINT, NONE }
