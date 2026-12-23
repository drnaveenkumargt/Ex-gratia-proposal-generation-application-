package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfficerDefaults
import com.example.data.ProposalEntity
import com.example.data.SchemeType
import com.example.data.SyncStatus
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.NotoSansKannadaFamily
import com.example.ui.theme.OchreContainer
import com.example.ui.theme.OchreSecondary
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberBg
import com.example.ui.theme.SyncedGreen
import com.example.ui.theme.SyncedGreenBg

@Composable
fun HomeScreen(
    signedInEmail: String?,
    proposals: List<ProposalEntity>,
    isSyncing: Boolean,
    onSelectScheme: (SchemeType) -> Unit,
    onOpenProposal: (ProposalEntity) -> Unit,
    onSyncAll: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOut: () -> Unit
) {
    val unsyncedCount = proposals.count { it.currentSyncStatus != SyncStatus.SYNCED }
    val syncedCount = proposals.count { it.currentSyncStatus == SyncStatus.SYNCED }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Hero Header Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF074C3E),
                                    MaterialTheme.colorScheme.primary,
                                    Color(0xFF13846C)
                                )
                            )
                        )
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalHospital,
                                            contentDescription = "Dispensary icon",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "KARNATAKA DAHVS • EX-GRATIA",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.8f),
                                        letterSpacing = 0.9.sp
                                    )
                                    Text(
                                        text = OfficerDefaults.INSTITUTION_NAME,
                                        fontFamily = NotoSansKannadaFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White
                                    )
                                }
                            }
                            if (signedInEmail != null) {
                                IconButton(
                                    onClick = onSignOut,
                                    modifier = Modifier.testTag("sign_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = "Sign out",
                                        tint = Color.White
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = onSignInClick,
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier.testTag("header_sign_in_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudSync,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Sign in",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${OfficerDefaults.VET_OFFICER_NAME} (${OfficerDefaults.VET_OFFICER_KVC}) • Mob: ${OfficerDefaults.VET_OFFICER_MOBILE}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Text(
                            text = if (signedInEmail != null) {
                                "Honnali Taluk, Davanagere  •  $signedInEmail"
                            } else {
                                "Honnali Taluk, Davanagere  •  Offline mode (Sign in only to sync)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Compact Metrics Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatPill(
                                label = "Saved Cases",
                                value = proposals.size.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Pending Sync",
                                value = unsyncedCount.toString(),
                                modifier = Modifier.weight(1f),
                                highlight = unsyncedCount > 0
                            )
                            StatPill(
                                label = "Cloud Synced",
                                value = syncedCount.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Two Primary Scheme Buttons
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
                    Text(
                        text = "New Ex-Gratia Proposal",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Select a scheme to auto-load only the required official fields & Kannada PDF bundle.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    SchemeActionCard(
                        titleEn = "Cattle Ex-Gratia",
                        titleKn = "ರಾಸುಗಳ ಆಕಸ್ಮಿಕ ಮರಣ ಪರಿಹಾರ (ನಮೂನೆ 1–5)",
                        subtitle = "Cow, Ox, Buffalo • Max ₹15,000 • Namoone 1, 2, 3 (×3), 4, 5 + PM Report",
                        icon = Icons.Filled.Agriculture,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        accentColor = MaterialTheme.colorScheme.primary,
                        testTag = "btn_cattle_ex_gratia",
                        onClick = { onSelectScheme(SchemeType.CATTLE) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SchemeActionCard(
                        titleEn = "Sheep / Goat Ex-Gratia",
                        titleKn = "ಕುರಿ / ಮೇಕೆ ಮರಣ ಪರಿಹಾರ (14-ಅಂಶಗಳ ಅರ್ಜಿ)",
                        subtitle = "Lamb ₹5,000 (3–6m) • Adult ₹7,500 (>6m) • Receipt (×3) + PM Report",
                        icon = Icons.Filled.Pets,
                        containerColor = OchreContainer,
                        accentColor = OchreSecondary,
                        testTag = "btn_sheep_goat_ex_gratia",
                        onClick = { onSelectScheme(SchemeType.SHEEP_GOAT) }
                    )
                }
            }

            // Cloud Sync Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Saved Cases (${proposals.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Button(
                        onClick = onSyncAll,
                        enabled = !isSyncing && unsyncedCount > 0,
                        modifier = Modifier.testTag("sync_all_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CloudSync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSyncing) "Syncing…" else "Sync to Cloud",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                AnimatedVisibility(visible = unsyncedCount > 0) {
                    Text(
                        text = "$unsyncedCount record(s) stored safely offline on this device. Tap Sync when internet is available.",
                        style = MaterialTheme.typography.labelMedium,
                        color = PendingAmber,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (proposals.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FolderOpen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No proposals saved yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap Cattle Ex-Gratia or Sheep / Goat Ex-Gratia above to create your first offline claim proposal.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(proposals, key = { it.localId }) { item ->
                    SavedProposalRow(
                        proposal = item,
                        onClick = { onOpenProposal(item) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) Color(0xFFFFE2C9).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (highlight) Color(0xFFFFD8A8) else Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun SchemeActionCard(
    titleEn: String,
    titleKn: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accentColor,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = accentColor
                )
                Text(
                    text = titleKn,
                    fontFamily = NotoSansKannadaFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $titleEn form",
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SavedProposalRow(
    proposal: ProposalEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCattle = proposal.scheme == SchemeType.CATTLE
    val badgeBg = when (proposal.currentSyncStatus) {
        SyncStatus.SYNCED -> SyncedGreenBg
        SyncStatus.ERROR -> AlertRedBg
        else -> PendingAmberBg
    }
    val badgeFg = when (proposal.currentSyncStatus) {
        SyncStatus.SYNCED -> SyncedGreen
        SyncStatus.ERROR -> AlertRed
        else -> PendingAmber
    }
    val badgeIcon = when (proposal.currentSyncStatus) {
        SyncStatus.SYNCED -> Icons.Filled.CloudDone
        SyncStatus.SYNCING -> Icons.Filled.Sync
        SyncStatus.ERROR -> Icons.Filled.ErrorOutline
        SyncStatus.LOCAL_ONLY -> Icons.Filled.CloudOff
    }
    val badgeLabel = when (proposal.currentSyncStatus) {
        SyncStatus.SYNCED -> "Synced"
        SyncStatus.SYNCING -> "Syncing"
        SyncStatus.ERROR -> "Retry"
        SyncStatus.LOCAL_ONLY -> "Offline"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("proposal_card_${proposal.localId}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isCattle) MaterialTheme.colorScheme.primaryContainer else OchreContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isCattle) Icons.Filled.Agriculture else Icons.Filled.Pets,
                        contentDescription = null,
                        tint = if (isCattle) MaterialTheme.colorScheme.primary else OchreSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${proposal.beneficiaryTitle} ${proposal.beneficiaryName}",
                    fontFamily = NotoSansKannadaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${if (isCattle) "Cattle" else "Sheep/Goat"} • ${proposal.village.ifBlank { "—" }} • ₹${proposal.valuationAmount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Death: ${proposal.dateOfDeath} • ${proposal.beneficiaryCategory.labelEn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = badgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeFg
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Icon(
                    imageVector = Icons.Filled.PictureAsPdf,
                    contentDescription = "Open proposal and PDF options",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
