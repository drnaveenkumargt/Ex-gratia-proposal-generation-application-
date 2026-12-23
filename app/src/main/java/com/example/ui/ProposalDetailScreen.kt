package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AttachmentType
import com.example.data.ProposalEntity
import com.example.data.SchemeType
import com.example.data.SyncStatus
import com.example.ui.theme.AlertRed
import com.example.ui.theme.NotoSansKannadaFamily
import com.example.ui.theme.OchreSecondary
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberBg
import com.example.ui.theme.SyncedGreen
import com.example.ui.theme.SyncedGreenBg
import java.io.File

@Composable
fun ProposalDetailScreen(
    proposal: ProposalEntity,
    isSyncing: Boolean,
    isGeneratingPdf: Boolean,
    onEdit: () -> Unit,
    onSync: () -> Unit,
    onPdfAction: (PdfAction) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val isCattle = proposal.scheme == SchemeType.CATTLE
    val accentColor = if (isCattle) MaterialTheme.colorScheme.primary else OchreSecondary
    var confirmDelete by remember { mutableStateOf(false) }

    val attachedFiles = remember(proposal) {
        AttachmentType.entries.mapNotNull { type ->
            val path = proposal.photoPathFor(type)
            if (path.isNotBlank() && File(path).exists()) type to File(path) else null
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete Proposal?") },
            text = { Text("Remove ${proposal.beneficiaryName}'s claim from this device? If synced, it will also be removed from Firestore.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) {
                    Text("Delete", color = AlertRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Surface(color = accentColor, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${proposal.beneficiaryTitle} ${proposal.beneficiaryName}",
                            fontFamily = NotoSansKannadaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                        Text(
                            text = "${proposal.scheme.displayEn}  •  ₹${proposal.valuationAmount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_proposal_button")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit proposal", tint = Color.White)
                    }
                    IconButton(onClick = { confirmDelete = true }, modifier = Modifier.testTag("delete_proposal_button")) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete proposal", tint = Color.White)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Bundled PDF Action Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Bundled Printable A4 PDF (Noto Sans Kannada)",
                            style = MaterialTheme.typography.titleMedium,
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isCattle) {
                                "Includes: ನಮೂನೆ-1, ನಮೂನೆ-3 (×3 copies), ನಮೂನೆ-2, ನಮೂನೆ-5, ನಮೂನೆ-4, PM Report & GPS Photos"
                            } else {
                                "Includes: 14-Point Application, ಮುಂಗಡ ಹಣ ಸಂದಾಯ ರಶೀದಿ (×3 copies), PM Report & GPS Photos"
                            },
                            fontFamily = NotoSansKannadaFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { onPdfAction(PdfAction.OPEN) },
                            enabled = !isGeneratingPdf,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_pdf_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Building A4 Kannada PDF…")
                            } else {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open / Preview Bundled PDF")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onPdfAction(PdfAction.SHARE) },
                                enabled = !isGeneratingPdf,
                                modifier = Modifier.weight(1f).testTag("share_pdf_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share")
                            }
                            OutlinedButton(
                                onClick = { onPdfAction(PdfAction.PRINT) },
                                enabled = !isGeneratingPdf,
                                modifier = Modifier.weight(1f).testTag("print_pdf_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Print A4")
                            }
                        }
                    }
                }

                // Sync Status Card
                val isSynced = proposal.currentSyncStatus == SyncStatus.SYNCED
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSynced) SyncedGreenBg else PendingAmberBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isSynced) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                                contentDescription = null,
                                tint = if (isSynced) SyncedGreen else PendingAmber,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isSynced) "Synced to Cloud Firestore" else "Saved Offline Locally",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSynced) SyncedGreen else PendingAmber
                                )
                                Text(
                                    text = if (isSynced) {
                                        "Compressed photos backed up under your account."
                                    } else {
                                        "Tap Sync to upload record & compressed photos."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = onSync,
                            enabled = !isSyncing,
                            modifier = Modifier.testTag("sync_single_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSynced) SyncedGreen else PendingAmber
                            )
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(if (isSynced) "Re-Sync" else "Sync Now")
                            }
                        }
                    }
                }

                // Summary Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Claim Summary", style = MaterialTheme.typography.titleMedium, color = accentColor)
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailLine("Beneficiary", "${proposal.beneficiaryTitle} ${proposal.beneficiaryName} ${proposal.relationPrefix} ${proposal.fatherSpouseName}")
                        DetailLine("Address", "${proposal.village}, ${proposal.taluk}, ${proposal.district} - ${proposal.pinCode}")
                        DetailLine("Category / ID", "${proposal.beneficiaryCategory.labelKn} • ${proposal.fruitsId}")
                        DetailLine("Bank", "${proposal.bankName}, ${proposal.bankBranch} (A/c: ${proposal.accountNumber})")
                        DetailLine("IFSC", proposal.ifscCode)
                        if (isCattle && proposal.ridNumber.isNotBlank()) DetailLine("RID", proposal.ridNumber)
                        DetailLine("Death & Cause", "${proposal.dateOfDeath} • ${proposal.causeOfDeath}")
                        DetailLine("Ex-Gratia Amount", "₹${proposal.valuationAmount}/- (${proposal.valuationAmountKannada})")
                        if (proposal.beforePmLat != null && proposal.beforePmLon != null) {
                            DetailLine(
                                "GPS (Before PM)",
                                String.format("%.5f° N, %.5f° E", proposal.beforePmLat, proposal.beforePmLon)
                            )
                        }
                    }
                }

                // Attached Photos Strip
                if (attachedFiles.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Attached Photos & Scans (${attachedFiles.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = accentColor
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(attachedFiles) { (type, file) ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AsyncImage(
                                            model = file,
                                            contentDescription = type.labelEn,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(92.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = type.labelEn.take(14),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text = value.ifBlank { "—" },
            fontFamily = NotoSansKannadaFamily,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        HorizontalDivider(
            modifier = Modifier.padding(top = 6.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    }
}
