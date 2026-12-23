package com.example.util.pdf

import android.graphics.pdf.PdfDocument
import android.text.Layout
import com.example.data.ProposalEntity
import com.example.util.KannadaNumberConverter
import java.io.File

/**
 * Generates the official Karnataka DAHVS / Sheep & Wool Development Corporation
 * Sheep/Goat Ex-Gratia bundled A4 PDF matching the attached 2-page PDF format:
 *   1. ಕುರಿ/ಮೇಕೆಗಳು ಮರಣಿಸಿದಾಗ ಪರಿಹಾರ ಕೋರಿ ಸಲ್ಲಿಸುವ ಅರ್ಜಿ (14-point table)
 *   2. ::ಮುಂಗಡ ಹಣ ಸಂದಾಯ ರಶೀದಿ (3 ಪ್ರತಿಯಲ್ಲಿ):: (3 separate A4 copies)
 *   3. Department Post Mortem Report (Sheep / Goat)
 *   4. GPS Watermarked Photos (Before & After PM) + Document Scans
 */
object SheepGoatPdfRenderer {

    fun render(helper: PdfCanvasHelper, pdf: PdfDocument, p: ProposalEntity) {
        val label = "ಕುರಿ / ಮೇಕೆ Ex-Gratia ಪ್ರಸ್ತಾವನೆ — ${p.institutionName}"
        val officerFoot = "${p.vetOfficerName} (${p.vetOfficerKvc})"
        var pageNum = 1

        // PAGE 1: 14-Point Application Form
        run {
            val page = helper.startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = helper.drawSectionTitle(
                canvas,
                helper.margin,
                "ಕುರಿ/ಮೇಕೆಗಳು ಮರಣಿಸಿದಾಗ ಪರಿಹಾರ ಕೋರಿ ಸಲ್ಲಿಸುವ ಅರ್ಜಿ",
                "ಕರ್ನಾಟಕ ಕುರಿ ಮತ್ತು ಉಣ್ಣೆ ಅಭಿವೃದ್ಧಿ ನಿಗಮ ನಿಯಮಿತ / ಪಶುಪಾಲನಾ ಮತ್ತು ಪಶುವೈದ್ಯ ಸೇವಾ ಇಲಾಖೆ"
            )

            // Institution & Date Row
            helper.drawTextBlock(canvas, "ಸಂಸ್ಥೆಯ ಹೆಸರು: ${p.institutionName}", helper.margin, y, helper.contentWidth * 0.68f, size = 9.2f, bold = true)
            helper.drawTextBlock(canvas, "ದಿನಾಂಕ: ${p.proposalDate}", helper.margin + helper.contentWidth * 0.68f, y, helper.contentWidth * 0.32f, size = 9.2f, bold = true, align = Layout.Alignment.ALIGN_OPPOSITE)
            y += 20f

            val cw = listOf(34f, 232f, helper.contentWidth - 266f)
            y = helper.drawTableRow(
                canvas, y, cw,
                listOf("ಕ್ರ. ಸಂ", "ವಿವರ", "ಮಾಹಿತಿ"),
                size = 9f, isHeader = true,
                aligns = listOf(Layout.Alignment.ALIGN_CENTER, Layout.Alignment.ALIGN_NORMAL, Layout.Alignment.ALIGN_NORMAL)
            )

            val addressStr = "${p.village} ಗ್ರಾಮ, ${p.taluk} ತಾಲ್ಲೂಕು, ${p.district} ಜಿಲ್ಲೆ - ${p.pinCode}"
            val bankPlace = listOf(p.bankName, p.bankBranch).filter { it.isNotBlank() }.joinToString(", ")
            val accAndIfsc = "ಖಾತೆ ಸಂಖ್ಯೆ: ${p.accountNumber}\nIFSC: ${p.ifscCode}"
            val casteInfo = buildString {
                append(p.beneficiaryCategory.labelKn)
                if (p.beneficiaryCategory.requiresCasteCert) {
                    append("\n(ಜಾತಿ ದೃಢೀಕರಣ ಪತ್ರ: ${helper.attachedKn(p.casteCertPhotoPath.isNotBlank())})")
                }
            }
            val deathSummary = buildString {
                if (p.lambCount3To6 > 0) append("ಮರಿಗಳು (3-6 ತಿಂ.): ${p.lambCount3To6}  ")
                if (p.adultCountAbove6 > 0) append("ದೊಡ್ಡವು (>6 ತಿಂ.): ${p.adultCountAbove6}")
                if (p.lambCount3To6 == 0 && p.adultCountAbove6 == 0) append("ಸಂಖ್ಯೆ: ${p.animalCount}")
                append("\nತಳಿ: ${p.speciesBreed.ifBlank { "ಕುರಿ/ಮೇಕೆ" }} | ಲಿಂಗ: ${p.sex} | ವಯಸ್ಸು: ${p.age}")
                append("\nಮರಣ ದಿನಾಂಕ: ${p.dateOfDeath} | ಕಾರಣ: ${p.causeOfDeath}")
            }
            val photoInfo = "ಮೊದಲು: ${helper.attachedKn(p.beforePmPhotoPath.isNotBlank())}  |  ನಂತರ: ${helper.attachedKn(p.afterPmPhotoPath.isNotBlank())}\n(ಲಗತ್ತಿಸಿರುವ ಜಿ.ಪಿ.ಎಸ್ ಕಲರ್ ಛಾಯಾಚಿತ್ರಗಳು)"
            val firInfo = if (p.firAttached) "ಹೌದು (ಲಗತ್ತಿಸಿದೆ: ${helper.attachedKn(p.firPhotoPath.isNotBlank())})" else "ಇಲ್ಲ (ಅನ್ವಯಿಸುವುದಿಲ್ಲ / ರೋಗದಿಂದ ಮರಣ)"
            val otherComp = if (p.compensationElsewhere) "ಹೌದು - ${p.compensationElsewhereDetails}" else "ಇಲ್ಲ"

            val rows = listOf(
                Triple("1.", "ಫಲಾನುಭವಿಯ ಹೆಸರು", "${p.beneficiaryTitle} ${p.beneficiaryName}"),
                Triple("2.", "ತಂದೆಯ / ಪತಿಯ ಹೆಸರು", "${p.relationPrefix} ${p.fatherSpouseName}"),
                Triple("3.", "ವಿಳಾಸ", addressStr),
                Triple("4.", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ", p.mobileNumber),
                Triple("5.", "ಆಧಾರ್ ಸಂಖ್ಯೆ", p.aadhaarNumber),
                Triple("6.", "ಖಾತೆ ಹೊಂದಿರುವ ಬ್ಯಾಂಕ್ ಹೆಸರು ಮತ್ತು ಸ್ಥಳ", bankPlace),
                Triple("7.", "ಬ್ಯಾಂಕ್ ನ ಉಳಿತಾಯ ಖಾತೆ ಸಂಖ್ಯೆ ಮತ್ತು ಐ.ಎಫ್.ಎಸ್.ಸಿ ಕೋಡ್", accAndIfsc),
                Triple("8.", "ವರ್ಗ (ಎಸ್.ಸಿ/ಎಸ್.ಟಿ/ಸಾಮಾನ್ಯ)\n(ಎಸ್.ಸಿ/ಎಸ್.ಟಿ ಫಲಾನುಭವಿಗಳಾಗಿದ್ದಲ್ಲಿ ಜಾತಿ ದೃಢೀಕರಣ ಪತ್ರ ಲಗತ್ತಿಸುವುದು)", casteInfo),
                Triple("9.", "ಮರಣಿಸಿದ ಕುರಿ/ ಮೇಕೆಗಳು, ದಿನಾಂಕ / ಸಂಖ್ಯೆ / ವಯಸ್ಸು, ಲಿಂಗ", deathSummary),
                Triple("10.", "ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆಗೆ ಮೊದಲು ಮತ್ತು ನಂತರ ಕುರಿ ಮತ್ತು ಮೇಕೆ ಜೊತೆಗೆ ಪಶುವೈದ್ಯರು ಮತ್ತು ಫಲಾನುಭವಿಗಳೊಂದಿಗೆ ಕಲರ್ ಛಾಯಾಚಿತ್ರ ಲಗತ್ತಿಸುವುದು", photoInfo),
                Triple("11.", "ಅಪಘಾತ ಸಂದರ್ಭದಲ್ಲಿ - ಎಫ್.ಐ.ಆರ್. ಪ್ರತಿ ಸಲ್ಲಿಸುವುದು", firInfo),
                Triple("12.", "ಬೇರೆಡೆ ಪರಿಹಾರ ಪಡೆದಿದ್ದಲ್ಲಿ ಅದರ ವಿವರ", otherComp),
                Triple("13.", "ಇತರೆ", p.otherDetails.ifBlank { "—" }),
                Triple("14.", "ಫ್ರೂಟ್ಸ್ ಐಡಿ ಸಂಖ್ಯೆ", p.fruitsId)
            )

            for ((num, desc, info) in rows) {
                y = helper.drawTableRow(
                    canvas, y, cw,
                    listOf(num, desc, info),
                    size = 8.1f, padH = 5f, padV = 3.5f,
                    aligns = listOf(Layout.Alignment.ALIGN_CENTER, Layout.Alignment.ALIGN_NORMAL, Layout.Alignment.ALIGN_NORMAL)
                )
            }

            y += 22f
            val toText = "ಗೆ,\nಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳು / ಮುಖ್ಯ ಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳು\n${p.institutionName}\nಗ್ರಾಮ: ಕುಂದೂರು   ತಾ.: ${p.institutionTaluk}\nಜಿ.: ${p.institutionDistrict}"
            helper.drawTextBlock(canvas, toText, helper.margin, y, helper.contentWidth * 0.62f, size = 8.8f)
            helper.drawTextBlock(
                canvas,
                "\n\n\nಫಲಾನುಭವಿಯ ಸಹಿ\n(${p.beneficiaryName})",
                helper.margin + helper.contentWidth * 0.62f, y, helper.contentWidth * 0.38f,
                size = 8.8f, bold = true, align = Layout.Alignment.ALIGN_CENTER
            )

            helper.drawPageFrame(canvas, pageNum, label, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // PAGES 2, 3, 4: Advance Payment Receipt (3 copies - ತ್ರಿಪ್ರತಿಯಲ್ಲಿ)
        val copyLabels = listOf("ಪ್ರತಿ 1 / 3 (ಮೂಲ ಪ್ರತಿ - Original)", "ಪ್ರತಿ 2 / 3 (ನಕಲು ಪ್ರತಿ - Duplicate)", "ಪ್ರತಿ 3 / 3 (ಕಛೇರಿ ಪ್ರತಿ - Office Copy)")
        val kannadaWords = p.valuationAmountKannada.ifBlank { KannadaNumberConverter.toKannadaRupees(p.valuationAmount) }

        for (copyTitle in copyLabels) {
            val page = helper.startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = helper.drawSectionTitle(
                canvas,
                helper.margin + 6f,
                "::ಮುಂಗಡ ಹಣ ಸಂದಾಯ ರಶೀದಿ (3 ಪ್ರತಿಯಲ್ಲಿ)::",
                copyTitle
            )
            y += 14f

            val body = """
                ${p.beneficiaryTitle}: ${p.beneficiaryName}   ${p.relationPrefix}: ${p.fatherSpouseName}
                ಗ್ರಾಮ: ${p.village}   ತಾಲ್ಲೂಕು: ${p.taluk}   ಜಿಲ್ಲೆ: ${p.district}

                ಆದ ನನಗೆ ಸೇರಿದ ${p.lambCount3To6} ಕುರಿಮರಿ/ಮೇಕೆಮರಿ (3 ರಿಂದ 6 ತಿಂಗಳು) ಹಾಗೂ ${p.adultCountAbove6} ಕುರಿ/ಮೇಕೆ (6 ತಿಂಗಳ ಮೇಲ್ಪಟ್ಟ) ದಿನಾಂಕ ${p.dateOfDeath} ರಂದು "${p.causeOfDeath.ifBlank { "ರೋಗ/ಆಕಸ್ಮಿಕ ಅನಾಹುತ" }}" ದಿಂದ ಮರಣ ಹೊಂದಿರುತ್ತವೆ. ಇದಕ್ಕೆ ಸಂಬಂಧಿಸಿದ ಪರಿಹಾರ ಧನ (Ex-gratia) ರೂ. ${p.valuationAmount}/- (ರೂ. $kannadaWords ಮಾತ್ರ) ವ್ಯವಸ್ಥಾಪಕ ನಿರ್ದೇಶಕರು, ಕರ್ನಾಟಕ ಕುರಿ ಮತ್ತು ಉಣ್ಣೆ ಅಭಿವೃದ್ಧಿ ನಿಗಮ ನಿಯಮಿತ, ಬೆಂಗಳೂರು ಇವರಿಂದ ಸ್ವೀಕರಿಸಿರುತ್ತೇನೆ.
            """.trimIndent()

            y += helper.drawTextBlock(canvas, body, helper.margin, y, helper.contentWidth, size = 10.6f, lineMult = 1.45f) + 18f

            val bankW = listOf(185f, helper.contentWidth - 185f)
            val bankRows = listOf(
                "ನನ್ನ ಬ್ಯಾಂಕ್ ಹೆಸರು ಮತ್ತು ಶಾಖೆ:" to "${p.bankName}, ${p.bankBranch}",
                "ನನ್ನ ಆಧಾರ್ ಸಂಖ್ಯೆ:" to p.aadhaarNumber,
                "ಉಳಿತಾಯ ಖಾತೆ ಸಂಖ್ಯೆ:" to p.accountNumber,
                "ಬ್ಯಾಂಕ್ ಐ.ಎಫ್.ಎಸ್.ಸಿ ಕೋಡ್:" to p.ifscCode,
                "ಫ್ರೂಟ್ಸ್ ಐಡಿ ಸಂಖ್ಯೆ:" to p.fruitsId
            )
            for ((k, v) in bankRows) {
                y = helper.drawTableRow(canvas, y, bankW, listOf(k, v), size = 9.6f, padV = 6f)
            }

            y += 28f
            helper.drawTextBlock(canvas, "ಸ್ಥಳ: ${p.institutionTaluk} / ಕುಂದೂರು\nದಿನಾಂಕ: ${p.proposalDate}", helper.margin, y, helper.contentWidth * 0.5f, size = 9.6f)
            helper.drawTextBlock(canvas, "\nಫಲಾನುಭವಿಯ ಸಹಿ\n(${p.beneficiaryName})", helper.margin + helper.contentWidth * 0.5f, y, helper.contentWidth * 0.5f, size = 9.6f, bold = true, align = Layout.Alignment.ALIGN_CENTER)

            y += 66f
            helper.drawTextBlock(
                canvas,
                "“ದೃಢೀಕರಿಸಿದೆ”\nಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳು\n${p.vetOfficerName} (${p.vetOfficerKvc})\n${p.institutionName}",
                helper.margin, y, helper.contentWidth, size = 9.5f, bold = true, align = Layout.Alignment.ALIGN_CENTER
            )

            // Office-use lower voucher section matching attached PDF
            y += 96f
            canvas.drawLine(helper.margin, y, helper.pageWidth - helper.margin, y, helper.lightLinePaint)
            y += 14f
            y += helper.drawTextBlock(canvas, "“ದೃಢೀಕರಿಸಿದೆ” (ಕಛೇರಿ ಉಪಯೋಗಕ್ಕಾಗಿ)", helper.margin, y, helper.contentWidth, size = 10f, bold = true, align = Layout.Alignment.ALIGN_CENTER) + 14f
            val officeText = """
                ಓಚರ್ ಸಂಖ್ಯೆ: ____________________________   ದಿನಾಂಕ: ___________________

                ಈ ಬಿಲ್ಲಿನ ರೂ. ${p.valuationAmount}/- (ರೂ. $kannadaWords ಮಾತ್ರ) ಗಳಿಗೆ ಒಪ್ಪಲಾಗಿದೆ. ಸಾದಿಲ್ವಾರು ಬಿಲ್ ಸಂಖ್ಯೆ: ______________________ ರಲ್ಲಿ ಸೇರಿಸಿ ರದ್ದುಪಡಿಸಿದೆ.

                ಕಛೇರಿ ಆದೇಶ ಸಂಖ್ಯೆ: ____________________________________
            """.trimIndent()
            y += helper.drawTextBlock(canvas, officeText, helper.margin, y, helper.contentWidth, size = 9.5f, lineMult = 1.4f) + 38f
            helper.drawTextBlock(canvas, "ನಿಗಮದ ಅನುಷ್ಠಾನಾಧಿಕಾರಿಗಳು", helper.margin, y, helper.contentWidth, size = 9.5f, bold = true, align = Layout.Alignment.ALIGN_OPPOSITE)

            helper.drawPageFrame(canvas, pageNum, label, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // PAGE 5: Department Post Mortem Report (Sheep / Goat)
        pageNum = renderPostMortemReport(helper, pdf, pageNum, p, isCattle = false, bundleLabel = label)

        // PAGE 6+: GPS Photos & Document Scans
        helper.appendPhotoAndDocumentPages(pdf, pageNum, p, label)
    }

    fun renderPostMortemReport(
        helper: PdfCanvasHelper,
        pdf: PdfDocument,
        pageNum: Int,
        p: ProposalEntity,
        isCattle: Boolean,
        bundleLabel: String
    ): Int {
        val page = helper.startNewPage(pdf, pageNum)
        val canvas = page.canvas
        val officerFoot = "${p.vetOfficerName} (${p.vetOfficerKvc})"
        val speciesHeading = if (isCattle) "CATTLE / BUFFALO" else "SHEEP / GOAT"

        var y = helper.drawSectionTitle(
            canvas, helper.margin,
            "ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆ ವರದಿ (POST MORTEM REPORT — $speciesHeading)",
            "Department of Animal Husbandry & Veterinary Services, Karnataka  •  ${p.institutionName}"
        )

        val cw = listOf(195f, helper.contentWidth - 195f)
        val rows = listOf(
            "Veterinary Institution" to "${p.institutionName}, ${p.institutionTaluk} Tq, ${p.institutionDistrict} Dist",
            "Owner Name & Address" to "${p.beneficiaryTitle} ${p.beneficiaryName} ${p.relationPrefix} ${p.fatherSpouseName}\n${p.village}, ${p.taluk} Tq, ${p.district} - ${p.pinCode}",
            "Mobile / Aadhaar / FRUITS ID" to "Mob: ${p.mobileNumber} | Aadhaar: ${p.aadhaarNumber}\nFRUITS ID: ${p.fruitsId}",
            "Species / Breed & Count" to "${p.speciesBreed.ifBlank { if (isCattle) "Cattle" else "Sheep/Goat" }}  (Count: ${p.animalCount})",
            "Sex / Age / Identification" to "Sex: ${p.sex} | Age: ${p.age}\nMarks: ${p.identificationMarks.ifBlank { "As per photograph" }}",
            "Ear Tag Number (ಕಿವಿಯೋಲೆ)" to p.earTagNumber.ifBlank { if (p.noEarTagDeclaration) "Untagged (No ear tag at death)" else "—" },
            "Date, Place & Time of Death" to "${p.dateOfDeath} | ${p.placeOfDeath.ifBlank { p.village }} | ${p.timeOfDeath.ifBlank { "—" }}",
            "Date, Place & Time of Postmortem" to "${p.postmortemDate} | ${p.postmortemPlace.ifBlank { p.village }} | ${p.postmortemTime.ifBlank { "—" }}",
            "Ex-Gratia Valuation Amount" to "Rs. ${p.valuationAmount}/- (${p.valuationAmountKannada.ifBlank { KannadaNumberConverter.toKannadaRupees(p.valuationAmount) }})",
            "1. General Body Condition" to p.pmGeneralCondition,
            "2. External Examination" to p.pmExternalExam,
            "3. Internal Examination Findings" to p.pmInternalExam,
            "4. Opinion / Cause of Death" to p.pmOpinion.ifBlank { p.causeOfDeath },
            "GPS Coordinates (Before PM)" to if (p.beforePmLat != null && p.beforePmLon != null) {
                String.format("%.6f° N, %.6f° E (%s)", p.beforePmLat, p.beforePmLon, p.beforePmTime)
            } else "Not recorded"
        )

        for ((k, v) in rows) {
            y = helper.drawTableRow(canvas, y, cw, listOf(k, v), size = 8.4f, padV = 5f)
        }

        y += 18f
        val certNote = "Certified that I have personally conducted the postmortem examination of the above described animal(s) and verified the identity with the beneficiary and GPS-watermarked photographs taken before and after postmortem."
        y += helper.drawTextBlock(canvas, certNote, helper.margin, y, helper.contentWidth, size = 8.6f, lineMult = 1.25f) + 38f

        helper.drawTextBlock(canvas, "Place: ${p.postmortemPlace.ifBlank { p.village }}\nDate: ${p.postmortemDate}", helper.margin, y, helper.contentWidth * 0.45f, size = 8.8f)
        helper.drawTextBlock(
            canvas,
            "Signature & Seal of Veterinary Officer\n${p.vetOfficerName}\nReg. No: ${p.vetOfficerKvc} | Mob: ${p.vetOfficerMobile}\n${p.institutionName}",
            helper.margin + helper.contentWidth * 0.45f, y, helper.contentWidth * 0.55f,
            size = 8.8f, bold = true, align = Layout.Alignment.ALIGN_CENTER
        )

        helper.drawPageFrame(canvas, pageNum, bundleLabel, officerFoot)
        pdf.finishPage(page)
        return pageNum + 1
    }
}
