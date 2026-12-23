package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttachmentType
import com.example.data.BeneficiaryCategory
import com.example.data.OfficerDefaults
import com.example.data.ProposalEntity
import com.example.data.SchemeType
import com.example.ui.theme.NotoSansKannadaFamily
import com.example.ui.theme.OchreSecondary
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberBg
import com.example.util.KannadaNumberConverter

@Composable
fun ProposalFormScreen(
    draft: ProposalEntity,
    onUpdateDraft: ((ProposalEntity) -> ProposalEntity) -> Unit,
    onOpenGpsCamera: (AttachmentType) -> Unit,
    onDocumentPicked: (AttachmentType, Uri) -> Unit,
    onSaveOffline: () -> Unit,
    onSaveAndGeneratePdf: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val isCattle = draft.scheme == SchemeType.CATTLE
    val accentColor = if (isCattle) MaterialTheme.colorScheme.primary else OchreSecondary
    var officerExpanded by remember { mutableStateOf(false) }
    var pendingPickType by remember { mutableStateOf(AttachmentType.PASSBOOK) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onDocumentPicked(pendingPickType, uri)
        }
    }

    fun launchPicker(type: AttachmentType) {
        pendingPickType = type
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val liveKannadaWords = remember(draft.valuationAmount) {
        if (draft.valuationAmount > 0L) KannadaNumberConverter.toKannadaRupees(draft.valuationAmount)
        else "—"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Surface(
                color = accentColor,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("form_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to home",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = draft.scheme.displayEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${draft.scheme.displayKn} • Enter once, auto-fill everywhere",
                            fontFamily = NotoSansKannadaFamily,
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // Scrollable Form Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Institution & Officer (Auto-filled, collapsible)
                FormSectionCard(
                    titleEn = "Institution & Veterinary Officer",
                    titleKn = draft.institutionName,
                    icon = Icons.Filled.LocalHospital,
                    accentColor = accentColor
                ) {
                    Text(
                        text = "${draft.vetOfficerName} (${draft.vetOfficerKvc}) • Mob: ${draft.vetOfficerMobile}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${draft.institutionTaluk} Taluk, ${draft.institutionDistrict}  •  FY ${draft.financialYear}",
                        fontFamily = NotoSansKannadaFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { officerExpanded = !officerExpanded },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(if (officerExpanded) "Hide Officer Fields" else "Edit Institution / Officer / Date")
                        Icon(
                            imageVector = if (officerExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AnimatedVisibility(visible = officerExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            FormTextField(
                                value = draft.institutionName,
                                onValueChange = { v -> onUpdateDraft { it.copy(institutionName = v) } },
                                label = "ಸಂಸ್ಥೆಯ ಹೆಸರು (Institution)"
                            )
                            FormTextField(
                                value = draft.vetOfficerName,
                                onValueChange = { v -> onUpdateDraft { it.copy(vetOfficerName = v) } },
                                label = "ಪಶುವೈದ್ಯಾಧಿಕಾರಿ (Vet Officer)"
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FormTextField(
                                    value = draft.vetOfficerKvc,
                                    onValueChange = { v -> onUpdateDraft { it.copy(vetOfficerKvc = v) } },
                                    label = "KVC No.",
                                    modifier = Modifier.weight(1f)
                                )
                                FormTextField(
                                    value = draft.proposalDate,
                                    onValueChange = { v -> onUpdateDraft { it.copy(proposalDate = v) } },
                                    label = "ದಿನಾಂಕ (Date)",
                                    placeholder = "dd-MM-yyyy",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 2. Beneficiary Details
                FormSectionCard(
                    titleEn = "Beneficiary Details",
                    titleKn = "ಫಲಾನುಭವಿಯ ವಿವರಗಳು",
                    icon = Icons.Filled.Person,
                    accentColor = accentColor
                ) {
                    OptionChipRow(
                        label = "ಶ್ರೀ / ಶ್ರೀಮತಿ (Title)",
                        options = listOf("ಶ್ರೀ" to "ಶ್ರೀ", "ಶ್ರೀಮತಿ" to "ಶ್ರೀಮತಿ"),
                        selectedKey = draft.beneficiaryTitle,
                        onSelect = { k -> onUpdateDraft { it.copy(beneficiaryTitle = k) } }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.beneficiaryName,
                        onValueChange = { v -> onUpdateDraft { it.copy(beneficiaryName = v) } },
                        label = "ಫಲಾನುಭವಿಯ ಹೆಸರು (Beneficiary Name) *",
                        placeholder = "ಉದಾ: ಮಂಜಪ್ಪ ಸಿ",
                        modifier = Modifier.testTag("beneficiary_name_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OptionChipRow(
                        label = "ಬಿನ್ / ಕೋಂ (Relation)",
                        options = listOf("ಬಿನ್" to "ಬಿನ್ (S/o)", "ಕೋಂ" to "ಕೋಂ (W/o)"),
                        selectedKey = draft.relationPrefix,
                        onSelect = { k -> onUpdateDraft { it.copy(relationPrefix = k) } }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.fatherSpouseName,
                        onValueChange = { v -> onUpdateDraft { it.copy(fatherSpouseName = v) } },
                        label = "ತಂದೆ / ಪತಿಯ ಹೆಸರು (Father/Spouse Name)",
                        placeholder = "ಉದಾ: ಚಂದ್ರಪ್ಪ"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormTextField(
                            value = draft.village,
                            onValueChange = { v -> onUpdateDraft { it.copy(village = v) } },
                            label = "ಗ್ರಾಮ (Village)",
                            placeholder = "ನೆಲಹೊನ್ನೆ / ಕುಂದೂರು",
                            modifier = Modifier.weight(1.3f)
                        )
                        FormTextField(
                            value = draft.pinCode,
                            onValueChange = { v -> onUpdateDraft { it.copy(pinCode = v.filter(Char::isDigit).take(6)) } },
                            label = "PIN",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormTextField(
                            value = draft.taluk,
                            onValueChange = { v -> onUpdateDraft { it.copy(taluk = v) } },
                            label = "ತಾಲ್ಲೂಕು (Taluk)",
                            modifier = Modifier.weight(1f)
                        )
                        FormTextField(
                            value = draft.district,
                            onValueChange = { v -> onUpdateDraft { it.copy(district = v) } },
                            label = "ಜಿಲ್ಲೆ (District)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (isCattle) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FormTextField(
                            value = draft.assemblyConstituency,
                            onValueChange = { v -> onUpdateDraft { it.copy(assemblyConstituency = v) } },
                            label = "ವಿಧಾನಸಭಾ ಕ್ಷೇತ್ರ (Assembly Constituency)"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormTextField(
                            value = draft.mobileNumber,
                            onValueChange = { v -> onUpdateDraft { it.copy(mobileNumber = v.filter(Char::isDigit).take(10)) } },
                            label = "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ",
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier.weight(1f)
                        )
                        FormTextField(
                            value = draft.aadhaarNumber,
                            onValueChange = { v -> onUpdateDraft { it.copy(aadhaarNumber = v.filter(Char::isDigit).take(12)) } },
                            label = "ಆಧಾರ್ ಸಂಖ್ಯೆ",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.fruitsId,
                        onValueChange = { v -> onUpdateDraft { it.copy(fruitsId = v.uppercase()) } },
                        label = "FRUITS ID (FID...)",
                        placeholder = "FID1405000038176"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OptionChipRow(
                        label = "ವರ್ಗ (Category)",
                        options = BeneficiaryCategory.entries.map { it.name to it.labelEn },
                        selectedKey = draft.category,
                        onSelect = { k -> onUpdateDraft { it.copy(category = k) } }
                    )
                    AnimatedVisibility(visible = draft.beneficiaryCategory.requiresCasteCert) {
                        Surface(
                            color = PendingAmberBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = PendingAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "SC/ST Reminder: ಜಾತಿ ದೃಢೀಕರಣ ಪತ್ರ (Caste Certificate) is mandatory. Attach its photo below!",
                                    fontFamily = NotoSansKannadaFamily,
                                    fontSize = 11.8.sp,
                                    color = PendingAmber,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // 3. Bank Details
                FormSectionCard(
                    titleEn = "Bank & Account Details",
                    titleKn = "ಬ್ಯಾಂಕ್ ಖಾತೆಯ ವಿವರಗಳು",
                    icon = Icons.Filled.AccountBalance,
                    accentColor = accentColor
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormTextField(
                            value = draft.bankName,
                            onValueChange = { v -> onUpdateDraft { it.copy(bankName = v) } },
                            label = "ಬ್ಯಾಂಕ್ ಹೆಸರು (Bank)",
                            placeholder = "Karnataka Gramin Bank",
                            modifier = Modifier.weight(1.2f)
                        )
                        FormTextField(
                            value = draft.bankBranch,
                            onValueChange = { v -> onUpdateDraft { it.copy(bankBranch = v) } },
                            label = "ಶಾಖೆ (Branch)",
                            placeholder = "Kundur",
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.accountNumber,
                        onValueChange = { v -> onUpdateDraft { it.copy(accountNumber = v.filter(Char::isDigit)) } },
                        label = "ಉಳಿತಾಯ ಖಾತೆ ಸಂಖ್ಯೆ (Savings Account No.)",
                        keyboardType = KeyboardType.Number
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.ifscCode,
                        onValueChange = { v -> onUpdateDraft { it.copy(ifscCode = v.uppercase().take(11)) } },
                        label = "IFSC ಕೋಡ್",
                        placeholder = "PKGB0010892"
                    )
                    if (isCattle) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FormTextField(
                            value = draft.ridNumber,
                            onValueChange = { v -> onUpdateDraft { it.copy(ridNumber = v.uppercase()) } },
                            label = "ಆರ್.ಐ.ಡಿ ಸಂಖ್ಯೆ (Recipient ID - RID)",
                            supportingText = "Required for Cattle Namoone-1, 3, 7 & 8"
                        )
                    }
                }

                // 4. Incident & Animal Details (Scheme-Specific!)
                FormSectionCard(
                    titleEn = if (isCattle) "Cattle Death & Valuation" else "Sheep / Goat Death & Valuation",
                    titleKn = "ಮರಣ ಹಾಗೂ ಜಾನುವಾರು ವಿವರಗಳು",
                    icon = Icons.Filled.Pets,
                    accentColor = accentColor
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormTextField(
                            value = draft.dateOfDeath,
                            onValueChange = { v -> onUpdateDraft { it.copy(dateOfDeath = v) } },
                            label = "ಮರಣ ದಿನಾಂಕ",
                            placeholder = "dd-MM-yyyy",
                            modifier = Modifier.weight(1f)
                        )
                        FormTextField(
                            value = draft.timeOfDeath,
                            onValueChange = { v -> onUpdateDraft { it.copy(timeOfDeath = v) } },
                            label = "ಮರಣ ಸಮಯ",
                            placeholder = "08:30 AM",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.placeOfDeath,
                        onValueChange = { v -> onUpdateDraft { it.copy(placeOfDeath = v) } },
                        label = "ಮರಣ ಸ್ಥಳ (Place of Death)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormTextField(
                            value = draft.postmortemDate,
                            onValueChange = { v -> onUpdateDraft { it.copy(postmortemDate = v) } },
                            label = "PM ದಿನಾಂಕ",
                            placeholder = "dd-MM-yyyy",
                            modifier = Modifier.weight(1f)
                        )
                        FormTextField(
                            value = draft.postmortemTime,
                            onValueChange = { v -> onUpdateDraft { it.copy(postmortemTime = v) } },
                            label = "PM ಸಮಯ",
                            placeholder = "10:15 AM",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.postmortemPlace,
                        onValueChange = { v -> onUpdateDraft { it.copy(postmortemPlace = v) } },
                        label = "PM ಸ್ಥಳ (Place of Postmortem)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.causeOfDeath,
                        onValueChange = { v -> onUpdateDraft { it.copy(causeOfDeath = v, pmOpinion = v) } },
                        label = "ಮರಣಕ್ಕೆ ಕಾರಣ / ರೋಗ ನಿರ್ಣಯ (Cause of Death)",
                        placeholder = "e.g., Acute Pneumonia / Snake bite / Road accident"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (!isCattle) {
                        // Sheep/Goat Lamb vs Adult calculator
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FormTextField(
                                value = if (draft.lambCount3To6 == 0) "" else draft.lambCount3To6.toString(),
                                onValueChange = { v ->
                                    val lambs = v.filter(Char::isDigit).toIntOrNull() ?: 0
                                    onUpdateDraft {
                                        val totalVal = lambs * OfficerDefaults.LAMB_RATE_RS +
                                            it.adultCountAbove6 * OfficerDefaults.ADULT_SHEEP_RATE_RS
                                        it.copy(
                                            lambCount3To6 = lambs,
                                            animalCount = (lambs + it.adultCountAbove6).coerceAtLeast(1),
                                            valuationAmount = totalVal,
                                            valuationAmountKannada = KannadaNumberConverter.toKannadaRupees(totalVal)
                                        )
                                    }
                                },
                                label = "ಮರಿಗಳು 3–6 ತಿಂ. (₹5,000)",
                                placeholder = "0",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                            FormTextField(
                                value = if (draft.adultCountAbove6 == 0) "" else draft.adultCountAbove6.toString(),
                                onValueChange = { v ->
                                    val adults = v.filter(Char::isDigit).toIntOrNull() ?: 0
                                    onUpdateDraft {
                                        val totalVal = it.lambCount3To6 * OfficerDefaults.LAMB_RATE_RS +
                                            adults * OfficerDefaults.ADULT_SHEEP_RATE_RS
                                        it.copy(
                                            adultCountAbove6 = adults,
                                            animalCount = (it.lambCount3To6 + adults).coerceAtLeast(1),
                                            valuationAmount = totalVal,
                                            valuationAmountKannada = KannadaNumberConverter.toKannadaRupees(totalVal)
                                        )
                                    }
                                },
                                label = "ದೊಡ್ಡವು >6 ತಿಂ. (₹7,500)",
                                placeholder = "1",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    } else {
                        FormTextField(
                            value = draft.animalCount.toString(),
                            onValueChange = { v ->
                                val c = (v.filter(Char::isDigit).toIntOrNull() ?: 1).coerceAtLeast(1)
                                onUpdateDraft { it.copy(animalCount = c) }
                            },
                            label = "ಮರಣಿಸಿದ ರಾಸುಗಳ ಸಂಖ್ಯೆ (Count)",
                            keyboardType = KeyboardType.Number
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormTextField(
                            value = draft.speciesBreed,
                            onValueChange = { v -> onUpdateDraft { it.copy(speciesBreed = v) } },
                            label = if (isCattle) "ರಾಸು ವಿಧ / ತಳಿ" else "ಕುರಿ / ಮೇಕೆ ತಳಿ",
                            modifier = Modifier.weight(1.2f)
                        )
                        FormTextField(
                            value = draft.age,
                            onValueChange = { v -> onUpdateDraft { it.copy(age = v) } },
                            label = "ವಯಸ್ಸು (Age)",
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OptionChipRow(
                        label = "ಲಿಂಗ (Sex)",
                        options = listOf("ಹೆಣ್ಣು" to "ಹೆಣ್ಣು (F)", "ಗಂಡು" to "ಗಂಡು (M)"),
                        selectedKey = draft.sex,
                        onSelect = { k -> onUpdateDraft { it.copy(sex = k) } }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.earTagNumber,
                        onValueChange = { v -> onUpdateDraft { it.copy(earTagNumber = v) } },
                        label = "ಕಿವಿಯೋಲೆ ಸಂಖ್ಯೆ (Ear Tag No.)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = draft.identificationMarks,
                        onValueChange = { v -> onUpdateDraft { it.copy(identificationMarks = v) } },
                        label = "ಚಹರೆ / ಗುರುತುಗಳು (Identification Marks)",
                        minLines = 2,
                        singleLine = false
                    )
                    if (isCattle) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FormTextField(
                            value = if (draft.estimatedMarketValue == 0L) "" else draft.estimatedMarketValue.toString(),
                            onValueChange = { v ->
                                val amt = v.filter(Char::isDigit).toLongOrNull() ?: 0L
                                onUpdateDraft { it.copy(estimatedMarketValue = amt) }
                            },
                            label = "ಅಂದಾಜು ಮಾರುಕಟ್ಟೆ ಮೌಲ್ಯ (Market Value ₹)",
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        value = if (draft.valuationAmount == 0L) "" else draft.valuationAmount.toString(),
                        onValueChange = { v ->
                            val amt = v.filter(Char::isDigit).toLongOrNull() ?: 0L
                            onUpdateDraft {
                                it.copy(
                                    valuationAmount = amt,
                                    valuationAmountKannada = KannadaNumberConverter.toKannadaRupees(amt)
                                )
                            }
                        },
                        label = if (isCattle) "ಪರಿಹಾರಧನ (Ex-Gratia ₹, max 15,000)" else "ಒಟ್ಟು ಪರಿಹಾರಧನ (Ex-Gratia ₹)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.testTag("valuation_amount_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "ಕನ್ನಡದಲ್ಲಿ ಮೊತ್ತ (Auto-converted Kannada Words):",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentColor
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ರೂ. $liveKannadaWords ಮಾತ್ರ",
                                fontFamily = NotoSansKannadaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // 5. Declarations, Flags & Scheme Checklist
                FormSectionCard(
                    titleEn = if (isCattle) "Declarations & Namoone-4 Checklist" else "Declarations & Flags",
                    titleKn = "ದೃಢೀಕರಣ ಹಾಗೂ ಲಗತ್ತು ವಿವರಗಳು",
                    icon = Icons.Filled.CheckCircle,
                    accentColor = accentColor
                ) {
                    FormSwitchRow(
                        title = "FIR ಲಗತ್ತಿಸಲಾಗಿದೆಯೇ? (Accidental / Police case)",
                        checked = draft.firAttached,
                        onCheckedChange = { c -> onUpdateDraft { it.copy(firAttached = c) } }
                    )
                    FormSwitchRow(
                        title = "ಬೇರೆಡೆ ಪರಿಹಾರ ಪಡೆಯಲಾಗಿದೆಯೇ? (Other dept.)",
                        checked = draft.compensationElsewhere,
                        onCheckedChange = { c -> onUpdateDraft { it.copy(compensationElsewhere = c) } }
                    )
                    AnimatedVisibility(visible = draft.compensationElsewhere) {
                        FormTextField(
                            value = draft.compensationElsewhereDetails,
                            onValueChange = { v -> onUpdateDraft { it.copy(compensationElsewhereDetails = v) } },
                            label = "ಪರಿಹಾರ ಪಡೆದ ವಿವರ (Details)"
                        )
                    }
                    if (isCattle) {
                        FormSwitchRow(
                            title = "ವಿಮೆ ಮಾಡಿಲ್ಲವೆಂದು ದೃಢೀಕರಣ (ನಮೂನೆ-2)",
                            checked = draft.notInsuredConfirmed,
                            onCheckedChange = { c -> onUpdateDraft { it.copy(notInsuredConfirmed = c) } }
                        )
                        FormSwitchRow(
                            title = "ಮರಣದ ಸಮಯದಲ್ಲಿ ಕಿವಿಯೋಲೆ ಇಲ್ಲ (No ear tag decl.)",
                            checked = draft.noEarTagDeclaration,
                            onCheckedChange = { c -> onUpdateDraft { it.copy(noEarTagDeclaration = c) } }
                        )
                        FormSwitchRow(
                            title = "ಭಾರತ್ ಪಶುಧನ್ ಆ್ಯಪ್‌ನಲ್ಲಿ ದೃಢೀಕರಣ",
                            checked = draft.bharatPashudhanVerified,
                            onCheckedChange = { c -> onUpdateDraft { it.copy(bharatPashudhanVerified = c) } }
                        )
                        FormSwitchRow(
                            title = "AHVS MIS Format 10 ಭರ್ತಿ ಮಾಡಲಾಗಿದೆ",
                            checked = draft.ahvsFormat10Filled,
                            onCheckedChange = { c -> onUpdateDraft { it.copy(ahvsFormat10Filled = c) } }
                        )
                        FormSwitchRow(
                            title = "ಲ್ಯಾಬ್ ವರದಿ ಅನ್ವಯಿಸುತ್ತದೆ (Lab report)",
                            checked = draft.labReportAttached,
                            onCheckedChange = { c -> onUpdateDraft { it.copy(labReportAttached = c) } }
                        )
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                        FormTextField(
                            value = draft.otherDetails,
                            onValueChange = { v -> onUpdateDraft { it.copy(otherDetails = v) } },
                            label = "ಇತರೆ ವಿವರ (Other notes - point #13)"
                        )
                    }
                }

                // 6. Postmortem Clinical Findings
                FormSectionCard(
                    titleEn = "Postmortem Report Findings",
                    titleKn = "ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆ ವರದಿ ವಿವರ",
                    icon = Icons.Filled.MedicalServices,
                    accentColor = accentColor
                ) {
                    FormTextField(
                        value = draft.pmGeneralCondition,
                        onValueChange = { v -> onUpdateDraft { it.copy(pmGeneralCondition = v) } },
                        label = "1. General Body Condition",
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FormTextField(
                        value = draft.pmExternalExam,
                        onValueChange = { v -> onUpdateDraft { it.copy(pmExternalExam = v) } },
                        label = "2. External Examination",
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FormTextField(
                        value = draft.pmInternalExam,
                        onValueChange = { v -> onUpdateDraft { it.copy(pmInternalExam = v) } },
                        label = "3. Internal Examination Findings",
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FormTextField(
                        value = draft.pmOpinion.ifBlank { draft.causeOfDeath },
                        onValueChange = { v -> onUpdateDraft { it.copy(pmOpinion = v) } },
                        label = "4. Opinion / Final Diagnosis",
                        singleLine = false,
                        minLines = 2
                    )
                }

                // 7. GPS Camera & Document Scans
                FormSectionCard(
                    titleEn = "GPS Photos & Document Scans",
                    titleKn = "ಜಿ.ಪಿ.ಎಸ್ ಛಾಯಾಚಿತ್ರಗಳು & ದಾಖಲೆಗಳು",
                    icon = Icons.Filled.CameraAlt,
                    accentColor = accentColor
                ) {
                    AttachmentPickerTile(
                        titleEn = "Before Postmortem Photo",
                        titleKn = "ಪರೀಕ್ಷೆಗೆ ಮೊದಲು (Owner, Vet & Animal)",
                        subtitle = "Opens GPS camera • auto-watermarks Lat/Lon, Date & Village",
                        filePath = draft.beforePmPhotoPath,
                        isCameraAction = true,
                        onClick = { onOpenGpsCamera(AttachmentType.BEFORE_PM) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AttachmentPickerTile(
                        titleEn = "After Postmortem Photo",
                        titleKn = "ಪರೀಕ್ಷೆ ನಂತರದ ಫೋಟೋ",
                        subtitle = "Opens GPS camera • auto-watermarks Lat/Lon, Date & Village",
                        filePath = draft.afterPmPhotoPath,
                        isCameraAction = true,
                        onClick = { onOpenGpsCamera(AttachmentType.AFTER_PM) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AttachmentPickerTile(
                        titleEn = "Bank Passbook Photo",
                        titleKn = "ಬ್ಯಾಂಕ್ ಪಾಸ್‌ಬುಕ್ ಮುಖಪುಟ",
                        subtitle = "Pick from Gallery (Zero-permission Photo Picker)",
                        filePath = draft.passbookPhotoPath,
                        isCameraAction = false,
                        onClick = { launchPicker(AttachmentType.PASSBOOK) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AttachmentPickerTile(
                        titleEn = "Aadhaar Card Photo",
                        titleKn = "ಆಧಾರ್ ಕಾರ್ಡ್",
                        subtitle = "Pick from Gallery (Zero-permission Photo Picker)",
                        filePath = draft.aadhaarPhotoPath,
                        isCameraAction = false,
                        onClick = { launchPicker(AttachmentType.AADHAAR) }
                    )
                    if (draft.beneficiaryCategory.requiresCasteCert) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AttachmentPickerTile(
                            titleEn = "Caste Certificate (SC/ST Required)",
                            titleKn = "ಜಾತಿ ದೃಢೀಕರಣ ಪತ್ರ (ಕಡ್ಡಾಯ)",
                            subtitle = "Required for SC/ST claim • Tap to attach",
                            filePath = draft.casteCertPhotoPath,
                            isCameraAction = false,
                            highlightRequired = draft.casteCertPhotoPath.isBlank(),
                            onClick = { launchPicker(AttachmentType.CASTE_CERT) }
                        )
                    }
                    if (draft.firAttached) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AttachmentPickerTile(
                            titleEn = "FIR Copy Photo",
                            titleKn = "ಪೋಲೀಸ್ ಎಫ್.ಐ.ಆರ್ ಪ್ರತಿ",
                            subtitle = "Accidental death • Tap to attach FIR scan",
                            filePath = draft.firPhotoPath,
                            isCameraAction = false,
                            highlightRequired = draft.firPhotoPath.isBlank(),
                            onClick = { launchPicker(AttachmentType.FIR) }
                        )
                    }
                    if (isCattle && draft.labReportAttached) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AttachmentPickerTile(
                            titleEn = "Lab Report Photo",
                            titleKn = "ಲ್ಯಾಬ್ ವರದಿ ಪ್ರತಿ",
                            subtitle = "Tap to attach laboratory report",
                            filePath = draft.labReportPhotoPath,
                            isCameraAction = false,
                            onClick = { launchPicker(AttachmentType.LAB_REPORT) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Sticky Action Bottom Bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSaveOffline,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(50.dp)
                            .testTag("save_offline_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Offline")
                    }
                    Button(
                        onClick = onSaveAndGeneratePdf,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("generate_pdf_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Generate PDF")
                    }
                }
            }
        }
    }
}
