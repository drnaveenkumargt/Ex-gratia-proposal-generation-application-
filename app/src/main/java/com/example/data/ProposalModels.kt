package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class SchemeType(val displayEn: String, val displayKn: String) {
    CATTLE("Cattle Ex-Gratia", "ರಾಸುಗಳ ಪರಿಹಾರ"),
    SHEEP_GOAT("Sheep / Goat Ex-Gratia", "ಕುರಿ / ಮೇಕೆ ಪರಿಹಾರ");

    companion object {
        fun safeValueOf(raw: String?): SchemeType =
            entries.firstOrNull { it.name == raw } ?: SHEEP_GOAT
    }
}

enum class BeneficiaryCategory(val labelEn: String, val labelKn: String) {
    SC("SC", "ಪ.ಜಾ. (ಎಸ್.ಸಿ)"),
    ST("ST", "ಪ.ಪಂ. (ಎಸ್.ಟಿ)"),
    GENERAL("General", "ಸಾಮಾನ್ಯ / ಇತರೆ");

    val requiresCasteCert: Boolean get() = this == SC || this == ST

    companion object {
        fun safeValueOf(raw: String?): BeneficiaryCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class SyncStatus {
    LOCAL_ONLY,
    SYNCING,
    SYNCED,
    ERROR;

    companion object {
        fun safeValueOf(raw: String?): SyncStatus =
            entries.firstOrNull { it.name == raw } ?: LOCAL_ONLY
    }
}

enum class AttachmentType(val docId: String, val labelEn: String, val labelKn: String) {
    BEFORE_PM("before_pm", "Before Postmortem Photo", "ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆಗೆ ಮೊದಲ ಫೋಟೋ"),
    AFTER_PM("after_pm", "After Postmortem Photo", "ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆ ನಂತರದ ಫೋಟೋ"),
    PASSBOOK("passbook", "Bank Passbook", "ಬ್ಯಾಂಕ್ ಪಾಸ್‌ಬುಕ್"),
    AADHAAR("aadhaar", "Aadhaar Card", "ಆಧಾರ್ ಕಾರ್ಡ್"),
    CASTE_CERT("caste_cert", "Caste Certificate (SC/ST)", "ಜಾತಿ ದೃಢೀಕರಣ ಪತ್ರ"),
    FIR("fir", "FIR Copy (Accidental)", "ಎಫ್.ಐ.ಆರ್ ಪ್ರತಿ"),
    LAB_REPORT("lab_report", "Lab Report (If applicable)", "ಲ್ಯಾಬ್ ವರದಿ")
}

object OfficerDefaults {
    const val INSTITUTION_NAME = "ಪಶು ಚಿಕಿತ್ಸಾಲಯ, ಕುಂದೂರು"
    const val INSTITUTION_TALUK = "ಹೊನ್ನಾಳಿ"
    const val INSTITUTION_DISTRICT = "ದಾವಣಗೆರೆ"
    const val ASSEMBLY_CONSTITUENCY = "ಹೊನ್ನಾಳಿ"
    const val VET_OFFICER_NAME = "Dr. Naveenkumar G T, BVSc & AH"
    const val VET_OFFICER_KVC = "KVC-4065"
    const val VET_OFFICER_MOBILE = "9886418906"
    const val PIN_CODE = "577219"
    const val FINANCIAL_YEAR = "2026-27"
    const val LAMB_RATE_RS = 5000L
    const val ADULT_SHEEP_RATE_RS = 7500L
    const val CATTLE_MAX_RATE_RS = 15000L

    fun todayFormatted(): String =
        SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH).format(Date())

    fun nowDateTimeFormatted(): String =
        SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH).format(Date())
}

@Entity(tableName = "proposals")
data class ProposalEntity(
    @PrimaryKey val localId: String = UUID.randomUUID().toString().replace("-", ""),
    val userId: String = "",
    val schemeType: String = SchemeType.SHEEP_GOAT.name,

    // Officer & Institution
    val institutionName: String = OfficerDefaults.INSTITUTION_NAME,
    val institutionTaluk: String = OfficerDefaults.INSTITUTION_TALUK,
    val institutionDistrict: String = OfficerDefaults.INSTITUTION_DISTRICT,
    val vetOfficerName: String = OfficerDefaults.VET_OFFICER_NAME,
    val vetOfficerKvc: String = OfficerDefaults.VET_OFFICER_KVC,
    val vetOfficerMobile: String = OfficerDefaults.VET_OFFICER_MOBILE,
    val proposalDate: String = OfficerDefaults.todayFormatted(),
    val financialYear: String = OfficerDefaults.FINANCIAL_YEAR,

    // Beneficiary
    val beneficiaryTitle: String = "ಶ್ರೀ",
    val beneficiaryName: String = "",
    val relationPrefix: String = "ಬಿನ್",
    val fatherSpouseName: String = "",
    val village: String = "",
    val taluk: String = OfficerDefaults.INSTITUTION_TALUK,
    val district: String = OfficerDefaults.INSTITUTION_DISTRICT,
    val assemblyConstituency: String = OfficerDefaults.ASSEMBLY_CONSTITUENCY,
    val pinCode: String = OfficerDefaults.PIN_CODE,
    val mobileNumber: String = "",
    val aadhaarNumber: String = "",
    val fruitsId: String = "FID",
    val category: String = BeneficiaryCategory.GENERAL.name,

    // Bank
    val bankName: String = "",
    val bankBranch: String = "",
    val accountNumber: String = "",
    val ifscCode: String = "",
    val ridNumber: String = "", // Cattle Namoone-1/3/7/8

    // Incident & Animal Details
    val dateOfDeath: String = OfficerDefaults.todayFormatted(),
    val placeOfDeath: String = "",
    val timeOfDeath: String = "",
    val postmortemDate: String = OfficerDefaults.todayFormatted(),
    val postmortemPlace: String = "",
    val postmortemTime: String = "",
    val causeOfDeath: String = "",
    val animalCount: Int = 1,
    val lambCount3To6: Int = 0, // Sheep/Goat 3-6 mo (Rs. 5000)
    val adultCountAbove6: Int = 1, // Sheep/Goat >6 mo (Rs. 7500)
    val speciesBreed: String = "",
    val sex: String = "ಹೆಣ್ಣು",
    val age: String = "",
    val identificationMarks: String = "",
    val earTagNumber: String = "",
    val estimatedMarketValue: Long = 0L, // Cattle market value
    val valuationAmount: Long = 0L, // Ex-Gratia amount in Rs.
    val valuationAmountKannada: String = "",

    // Flags
    val firAttached: Boolean = false,
    val compensationElsewhere: Boolean = false,
    val compensationElsewhereDetails: String = "",
    val notInsuredConfirmed: Boolean = true,
    val noEarTagDeclaration: Boolean = false,
    val bharatPashudhanVerified: Boolean = false,
    val ahvsFormat10Filled: Boolean = false,
    val labReportAttached: Boolean = false,
    val otherDetails: String = "",

    // Postmortem Report Clinical Fields
    val pmGeneralCondition: String = "Rigor mortis present; body condition fair.",
    val pmExternalExam: String = "No visible traumatic injuries on external surface; mucous membranes pale/cyanotic.",
    val pmInternalExam: String = "Thoracic and abdominal cavities examined; lungs congested and edematous; other vital organs NAD.",
    val pmOpinion: String = "",

    // Photos & GPS Metadata
    val beforePmPhotoPath: String = "",
    val beforePmLat: Double? = null,
    val beforePmLon: Double? = null,
    val beforePmTime: String = "",
    val afterPmPhotoPath: String = "",
    val afterPmLat: Double? = null,
    val afterPmLon: Double? = null,
    val afterPmTime: String = "",
    val passbookPhotoPath: String = "",
    val aadhaarPhotoPath: String = "",
    val casteCertPhotoPath: String = "",
    val firPhotoPath: String = "",
    val labReportPhotoPath: String = "",

    // Sync Metadata
    val syncStatus: String = SyncStatus.LOCAL_ONLY.name,
    val syncError: String = "",
    val lastSyncedAt: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val scheme: SchemeType get() = SchemeType.safeValueOf(schemeType)
    val beneficiaryCategory: BeneficiaryCategory get() = BeneficiaryCategory.safeValueOf(category)
    val currentSyncStatus: SyncStatus get() = SyncStatus.safeValueOf(syncStatus)

    fun photoPathFor(type: AttachmentType): String = when (type) {
        AttachmentType.BEFORE_PM -> beforePmPhotoPath
        AttachmentType.AFTER_PM -> afterPmPhotoPath
        AttachmentType.PASSBOOK -> passbookPhotoPath
        AttachmentType.AADHAAR -> aadhaarPhotoPath
        AttachmentType.CASTE_CERT -> casteCertPhotoPath
        AttachmentType.FIR -> firPhotoPath
        AttachmentType.LAB_REPORT -> labReportPhotoPath
    }

    fun withPhotoPath(type: AttachmentType, path: String): ProposalEntity = when (type) {
        AttachmentType.BEFORE_PM -> copy(beforePmPhotoPath = path)
        AttachmentType.AFTER_PM -> copy(afterPmPhotoPath = path)
        AttachmentType.PASSBOOK -> copy(passbookPhotoPath = path)
        AttachmentType.AADHAAR -> copy(aadhaarPhotoPath = path)
        AttachmentType.CASTE_CERT -> copy(casteCertPhotoPath = path)
        AttachmentType.FIR -> copy(firPhotoPath = path)
        AttachmentType.LAB_REPORT -> copy(labReportPhotoPath = path)
    }
}
