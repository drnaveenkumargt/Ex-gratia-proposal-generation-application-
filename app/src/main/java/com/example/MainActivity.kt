package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.CloudSyncSignInDialog
import com.example.auth.attemptAutoSignIn
import com.example.auth.performSignOut
import com.example.data.ExGratiaDatabase
import com.example.data.FirestoreSyncRepository
import com.example.data.ProposalRepository
import com.example.ui.AppScreen
import com.example.ui.GpsCameraScreen
import com.example.ui.HomeScreen
import com.example.ui.MainViewModel
import com.example.ui.ProposalDetailScreen
import com.example.ui.ProposalFormScreen
import com.example.ui.theme.ExGratiaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExGratiaTheme {
                ExGratiaApp()
            }
        }
    }
}

@Composable
private fun ExGratiaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Silent background restore if already authorized (never blocks offline launch)
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val mainViewModel: MainViewModel = viewModel(
        key = "ex_gratia_app",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val roomDao = ExGratiaDatabase.getInstance(app).proposalDao()
                val repo = ProposalRepository(roomDao, FirestoreSyncRepository(firestore))
                MainViewModel(repo)
            }
        }
    )

    val proposals by mainViewModel.proposals.collectAsStateWithLifecycle()
    val currentScreen by mainViewModel.screen.collectAsStateWithLifecycle()
    val draft by mainViewModel.draft.collectAsStateWithLifecycle()
    val isSyncing by mainViewModel.isSyncing.collectAsStateWithLifecycle()
    val isGeneratingPdf by mainViewModel.isGeneratingPdf.collectAsStateWithLifecycle()
    val showSignInDialog by mainViewModel.showSignInDialog.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(mainViewModel) {
        mainViewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (showSignInDialog) {
        CloudSyncSignInDialog(
            onDismiss = { mainViewModel.dismissSignInDialog() },
            onSignedIn = {
                val user = Firebase.auth.currentUser
                currentUser = user
                if (user != null) {
                    mainViewModel.onCloudSignInCompleted(user.uid)
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    AppScreen.Home -> HomeScreen(
                        signedInEmail = currentUser?.email,
                        proposals = proposals,
                        isSyncing = isSyncing,
                        onSelectScheme = { mainViewModel.startNewProposal(it, currentUser?.uid) },
                        onOpenProposal = { mainViewModel.openDetail(it) },
                        onSyncAll = { mainViewModel.syncAllPending(currentUser?.uid) },
                        onSignInClick = { mainViewModel.requestSignInDialog() },
                        onSignOut = {
                            performSignOut(credentialManager, scope) {
                                currentUser = null
                            }
                        }
                    )

                    AppScreen.Form -> ProposalFormScreen(
                        draft = draft,
                        onUpdateDraft = { mainViewModel.updateDraft(it) },
                        onOpenGpsCamera = { mainViewModel.openGpsCamera(it) },
                        onDocumentPicked = { type, uri -> mainViewModel.onDocumentPicked(context, type, uri) },
                        onSaveOffline = { mainViewModel.saveDraftAndOpenDetail() },
                        onSaveAndGeneratePdf = { mainViewModel.saveAndGeneratePdf(context) },
                        onBack = { mainViewModel.navigateBack() }
                    )

                    AppScreen.Detail -> ProposalDetailScreen(
                        proposal = draft,
                        isSyncing = isSyncing,
                        isGeneratingPdf = isGeneratingPdf,
                        onEdit = { mainViewModel.openEdit(draft) },
                        onSync = { mainViewModel.syncSingleProposal(draft, currentUser?.uid) },
                        onPdfAction = { action -> mainViewModel.generatePdfForCurrent(context, action) },
                        onDelete = { mainViewModel.deleteProposal(draft, currentUser?.uid) },
                        onBack = { mainViewModel.navigateBack() }
                    )

                    is AppScreen.Camera -> GpsCameraScreen(
                        proposalId = draft.localId,
                        attachmentType = screen.attachmentType,
                        village = draft.village,
                        institutionName = draft.institutionName,
                        officerLine = "${draft.vetOfficerName} (${draft.vetOfficerKvc})",
                        onCaptured = { path, lat, lon, time ->
                            mainViewModel.onGpsPhotoCaptured(screen.attachmentType, path, lat, lon, time)
                        },
                        onBack = { mainViewModel.navigateBack() }
                    )
                }
            }
        }
    }
}
