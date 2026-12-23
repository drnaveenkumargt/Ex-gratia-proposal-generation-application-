package com.example.util.pdf

import android.graphics.pdf.PdfDocument
import android.text.Layout
import com.example.data.ProposalEntity
import com.example.util.KannadaNumberConverter

/**
 * Generates the official Karnataka DAHVS Cattle Ex-Gratia bundled A4 PDF:
 *   1. ನಮೂನೆ-1 (ಫಲಾನುಭವಿಯ ಅರ್ಜಿ)
 *   2. ಸ್ವೀಕೃತಿ ರಶೀದಿ / ನಮೂನೆ-3 (ತ್ರಿಪ್ರತಿಗಳಲ್ಲಿ — 3 copies, Head of A/c: 2403-00-104-0-13)
 *   3. ನಮೂನೆ-2 (ಧೃಢೀಕರಣ ಪ್ರಮಾಣ ಪತ್ರ — Non-insurance / no-duplicate declaration)
 *   4. ನಮೂನೆ-5 (ಜಾನುವಾರು ಮೌಲ್ಯ ಪ್ರಮಾಣ ಪತ್ರ — Valuation Certificate)
 *   5. ನಮೂನೆ-4 (ಅಪ್‌ಲೋಡ್ ಮಾಡಬೇಕಾದ 12 ದಾಖಲೆಗಳ ಪಟ್ಟಿ)
 *   6. Department Post Mortem Report (Cattle)
 *   7. GPS Photos (Before & After PM) + Document Scans
 */
object CattlePdfRenderer {

    fun render(helper: PdfCanvasHelper, pdf: PdfDocument, p: ProposalEntity) {
        val label = "ರಾಸುಗಳ (Cattle) Ex-Gratia ಪ್ರಸ್ತಾವನೆ — ${p.institutionName}"
        val officerFoot = "${p.vetOfficerName} (${p.vetOfficerKvc})"
        val kannadaWords = p.valuationAmountKannada.ifBlank { KannadaNumberConverter.toKannadaRupees(p.valuationAmount) }
        var pageNum = 1

        // PAGE 1: ನಮೂನೆ - 1 (Beneficiary Application)
        run {
            val page = helper.startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = helper.drawSectionTitle(
                canvas, helper.margin,
                "ನಮೂನೆ - 1 (ಫಲಾನುಭವಿಯು ನೀಡಬೇಕಾಗಿರುವುದು)",
                "${p.financialYear}ನೇ ಸಾಲಿನಲ್ಲಿ ವಿಮೆ ಮಾಡದ ಎತ್ತು/ ಹಸು/ ಹೋರಿ/ ಕೋಣ/ ಮಣಕ/ ಕಡಸು/ ಎಮ್ಮೆಗಳ ಆಕಸ್ಮಿಕ ಮರಣದಿಂದ ಆರ್ಥಿಕ ನಷ್ಟ ಅನುಭವಿಸುವ ರೈತರಿಗೆ ಪರಿಹಾರಧನ ಯೋಜನೆ"
            )
            val cw = listOf(34f, 250f, helper.contentWidth - 284f)
            val rows = listOf(
                Triple("1", "ಫಲಾನುಭವಿಯ ಹೆಸರು", "${p.beneficiaryTitle} ${p.beneficiaryName} ${p.relationPrefix} ${p.fatherSpouseName}"),
                Triple("ಅ)", "ವಿಳಾಸ: ಗ್ರಾಮ / ನಗರ / ತಾಲ್ಲೂಕು", "${p.village}, ${p.taluk} ತಾ., ${p.district} ಜಿ. - ${p.pinCode}"),
                Triple("ಆ)", "ವಿಧಾನಸಭಾ ಕ್ಷೇತ್ರ", p.assemblyConstituency),
                Triple("ಇ)", "ಜಾತಿ (ಪ.ಜಾ., ಪ.ಪಂ. & ಇತರೆ)", p.beneficiaryCategory.labelKn),
                Triple("ಈ)", "ಆಧಾರ್ ಸಂಖ್ಯೆ", p.aadhaarNumber),
                Triple("ಉ)", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ", p.mobileNumber),
                Triple("2", "ಬ್ಯಾಂಕ್ ಹೆಸರು & ಶಾಖೆ", "${p.bankName}, ${p.bankBranch}"),
                Triple("ಅ)", "ಉಳಿತಾಯ ಖಾತೆ ಸಂಖ್ಯೆ", p.accountNumber),
                Triple("ಆ)", "IFSC ಸಂಖ್ಯೆ", p.ifscCode),
                Triple("ಇ)", "ಆರ್.ಐ.ಡಿ ಸಂಖ್ಯೆ (RID) / FRUITS ID", "${p.ridNumber.ifBlank { "—" }} / ${p.fruitsId}"),
                Triple("3", "ಜಾನುವಾರು ಮರಣಹೊಂದಿದ ದಿನಾಂಕ & ಸ್ಥಳ", "${p.dateOfDeath} (${p.placeOfDeath.ifBlank { p.village }})"),
                Triple("ಅ)", "ಜಾನುವಾರು ವಿಧ (ಎತ್ತು/ ಹಸು/ ಎಮ್ಮೆ) & ಸಂಖ್ಯೆ", "${p.speciesBreed} (ಸಂಖ್ಯೆ: ${p.animalCount})"),
                Triple("ಆ)", "ಲಿಂಗ / ವಯಸ್ಸು", "${p.sex} / ${p.age}"),
                Triple("ಇ)", "ಚಹರೆ (Identification Marks)", p.identificationMarks),
                Triple("ಈ)", "ಕಿವಿಯೋಲೆ ಸಂಖ್ಯೆ", p.earTagNumber.ifBlank { "ಇಲ್ಲ" }),
                Triple("ಉ)", "ಅಂದಾಜು ಮಾರುಕಟ್ಟೆ ಮೌಲ್ಯ / ಪರಿಹಾರಧನ", "ರೂ. ${p.estimatedMarketValue}/-  |  Ex-Gratia: ರೂ. ${p.valuationAmount}/-"),
                Triple("4", "ವಿಮೆಗೆ ಒಳಪಡಿಸಿಲ್ಲದಿರುವ ಬಗ್ಗೆ ದೃಢೀಕರಣ ಪತ್ರ", helper.attachedKn(p.notInsuredConfirmed)),
                Triple("5", "ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆ ಕಲರ್ ಭಾವಚಿತ್ರ ದೃಢೀಕರಣ", helper.attachedKn(p.beforePmPhotoPath.isNotBlank() && p.afterPmPhotoPath.isNotBlank())),
                Triple("6", "ಅಪಘಾತವಾದಲ್ಲಿ ಪೋಲೀಸ್ FIR ವರದಿ", if (p.firAttached) "ಲಗತ್ತಿಸಿದೆ (${helper.attachedKn(p.firPhotoPath.isNotBlank())})" else "ಇಲ್ಲ / ಅನ್ವಯಿಸುವುದಿಲ್ಲ"),
                Triple("7", "ಕಂದಾಯ/ ಕೆ.ಇ.ಬಿ/ ಅರಣ್ಯ/ ಇತರ ಇಲಾಖೆಗಳಿಂದ ಪರಿಹಾರ ಪಡೆದಿಲ್ಲ ಎಂಬ ದೃಢೀಕರಣ", if (!p.compensationElsewhere) "ಲಗತ್ತಿಸಿದೆ (ಪಡೆದಿಲ್ಲ)" else "ಪಡೆದಿದೆ - ${p.compensationElsewhereDetails}"),
                Triple("8", "ಮುಂಗಡ ಹಣ ಸ್ವೀಕೃತಿ ರಶೀದಿ (ನಿಗಧಿತ ನಮೂನೆಯಲ್ಲಿ)", "ಲಗತ್ತಿಸಿದೆ (ತ್ರಿಪ್ರತಿಗಳಲ್ಲಿ)")
            )
            for ((k, d, v) in rows) {
                y = helper.drawTableRow(
                    canvas, y, cw, listOf(k, d, v), size = 7.9f, padV = 3.2f,
                    aligns = listOf(Layout.Alignment.ALIGN_CENTER, Layout.Alignment.ALIGN_NORMAL, Layout.Alignment.ALIGN_NORMAL)
                )
            }
            y += 22f
            helper.drawTextBlock(canvas, "ದಿನಾಂಕ: ${p.proposalDate}\nಸ್ಥಳ: ${p.village} / ಕುಂದೂರು", helper.margin, y, helper.contentWidth * 0.5f, size = 8.8f)
            helper.drawTextBlock(canvas, "\nಫಲಾನುಭವಿಯ ಸಹಿ\n(${p.beneficiaryName})", helper.margin + helper.contentWidth * 0.5f, y, helper.contentWidth * 0.5f, size = 8.8f, bold = true, align = Layout.Alignment.ALIGN_CENTER)

            helper.drawPageFrame(canvas, pageNum, label, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // PAGES 2, 3, 4: ಸ್ವೀಕೃತಿ ರಶೀದಿ / ನಮೂನೆ - 3 (3 copies)
        val copies = listOf("ಪ್ರತಿ 1 / 3 (ಮೂಲ - Original)", "ಪ್ರತಿ 2 / 3 (ನಕಲು - Duplicate)", "ಪ್ರತಿ 3 / 3 (ಕಛೇರಿ - Office Copy)")
        for (copyTitle in copies) {
            val page = helper.startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = helper.drawSectionTitle(
                canvas, helper.margin + 4f,
                "ಸ್ವೀಕೃತಿ ರಶೀದಿ — ನಮೂನೆ - 3 (ತ್ರಿಪ್ರತಿಗಳಲ್ಲಿ)",
                "ಪಶುಪಾಲನಾ ಮತ್ತು ಪಶುವೈದ್ಯ ಸೇವಾ ಇಲಾಖೆ  •  ಲೆಕ್ಕಶೀರ್ಷಿಕೆ: 2403-00-104-0-13  •  $copyTitle"
            )
            y += 6f
            y += helper.drawTextBlock(
                canvas,
                "ರಾಸುಗಳ ಆಕಸ್ಮಿಕ ಸಾವಿಗೆ ಆಪತ್ತು ನಿಧಿ ಯೋಜನೆಯಡಿ ಪರಿಹಾರಧನ (Ex-gratia) ಪಡೆಯುವ ಫಲಾನುಭವಿಯ ಮುಂಗಡ ಪರಿಹಾರ ಸ್ವೀಕೃತಿ ರಶೀದಿ\n${p.financialYear}ನೇ ಸಾಲಿನಲ್ಲಿ ವಿಮೆ ಮಾಡದ ಹಸು/ಎಮ್ಮೆ/ಎತ್ತು/ಹೋರಿ/ಕೋಣ/ಮಣಕ/ಕಡಸು ಗಳ ಆಕಸ್ಮಿಕ ಮರಣದಿಂದಾಗುವ ರೈತರ ಸಂಕಷ್ಟ ನಿವಾರಣೆಗೆ",
                helper.margin, y, helper.contentWidth, size = 9.1f, bold = true, align = Layout.Alignment.ALIGN_CENTER
            ) + 12f

            val metaW = listOf(helper.contentWidth / 2f, helper.contentWidth / 2f)
            y = helper.drawTableRow(canvas, y, metaW, listOf("ಪಶುವೈದ್ಯಕೀಯ ಸಂಸ್ಥೆ: ${p.institutionName}", "ತಾಲ್ಲೂಕು / ಜಿಲ್ಲೆ: ${p.institutionTaluk} / ${p.institutionDistrict}"), size = 8.6f, padV = 5f)
            y = helper.drawTableRow(canvas, y, metaW, listOf("ವಿಧಾನಸಭಾ ಕ್ಷೇತ್ರ: ${p.assemblyConstituency}", "ವರ್ಗ: ${p.beneficiaryCategory.labelKn}   |   ದಿನಾಂಕ: ${p.proposalDate}"), size = 8.6f, padV = 5f)
            y += 10f

            val cw = listOf(140f, helper.contentWidth - 140f)
            val rRows = listOf(
                "ಫಲಾನುಭವಿಯ ಹೆಸರು ಮತ್ತು ಪೂರ್ಣ ವಿಳಾಸ" to "${p.beneficiaryTitle} ${p.beneficiaryName} ${p.relationPrefix} ${p.fatherSpouseName}, ${p.village}, ${p.taluk} ತಾ., ${p.district} - ${p.pinCode}\nಮೊಬೈಲ್: ${p.mobileNumber} | ಆಧಾರ್: ${p.aadhaarNumber}",
                "ಬ್ಯಾಂಕ್ ನ ವಿವರ" to "ಬ್ಯಾಂಕ್: ${p.bankName}, ಶಾಖೆ: ${p.bankBranch}\nಖಾತೆ ಸಂಖ್ಯೆ: ${p.accountNumber}  |  IFSC: ${p.ifscCode}\nRID: ${p.ridNumber.ifBlank { "—" }}  |  FRUITS ID: ${p.fruitsId}",
                "ಮರಣಹೊಂದಿದ ರಾಸುವಿನ ವಿವರ" to "ರಾಸು ವಿಧ: ${p.speciesBreed} (ಸಂಖ್ಯೆ: ${p.animalCount}) | ಲಿಂಗ: ${p.sex} | ವಯಸ್ಸು: ${p.age}\nಮರಣ ದಿನಾಂಕ: ${p.dateOfDeath} | ಕಿವಿಯೋಲೆ ಸಂಖ್ಯೆ: ${p.earTagNumber.ifBlank { "ಇಲ್ಲ" }}\nಕಾರಣ: ${p.causeOfDeath}",
                "ಅಂದಾಜು ಮಾರುಕಟ್ಟೆ ಮೌಲ್ಯ" to "ರೂ. ${p.estimatedMarketValue}/-",
                "ಪಾವತಿಸಬಹುದಾದ ಪರಿಹಾರ ಮೊತ್ತ\n(ಗರಿಷ್ಠ ರೂ. 15,000/- ವರೆಗೆ)" to "ರೂ. ${p.valuationAmount}/-\n(ರೂ. $kannadaWords ಮಾತ್ರ)"
            )
            for ((k, v) in rRows) {
                y = helper.drawTableRow(canvas, y, cw, listOf(k, v), size = 9f, padV = 7f)
            }

            y += 22f
            val ack = "ಮೇಲ್ಕಂಡ ರಾಸುವಿನ ಆಕಸ್ಮಿಕ ಮರಣಕ್ಕೆ ಸಂಬಂಧಿಸಿದಂತೆ ಪರಿಹಾರಧನ (Ex-gratia) ರೂ. ${p.valuationAmount}/- (ರೂ. $kannadaWords ಮಾತ್ರ) ಗಳನ್ನು ನೇರವಾಗಿ ನನ್ನ ಬ್ಯಾಂಕ್ ಖಾತೆಗೆ ಜಮೆ ಮಾಡಲು ಒಪ್ಪಿ ಈ ಮುಂಗಡ ಸ್ವೀಕೃತಿ ರಶೀದಿಯನ್ನು ನೀಡುತ್ತಿದ್ದೇನೆ."
            y += helper.drawTextBlock(canvas, ack, helper.margin, y, helper.contentWidth, size = 9.5f, lineMult = 1.38f) + 46f

            helper.drawTextBlock(canvas, "ಸ್ಥಳ: ${p.institutionTaluk} / ಕುಂದೂರು\nದಿನಾಂಕ: ${p.proposalDate}", helper.margin, y, helper.contentWidth * 0.45f, size = 9.2f)
            helper.drawTextBlock(canvas, "\nಫಲಾನುಭವಿಯ ಸಹಿ\n(${p.beneficiaryName})", helper.margin + helper.contentWidth * 0.45f, y, helper.contentWidth * 0.55f, size = 9.2f, bold = true, align = Layout.Alignment.ALIGN_CENTER)

            y += 74f
            helper.drawTextBlock(
                canvas,
                "ದೃಢೀಕರಿಸಿದವರು:\n\nಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳು / ಮುಖ್ಯ ಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳು\n${p.vetOfficerName} (${p.vetOfficerKvc})\n${p.institutionName}",
                helper.margin, y, helper.contentWidth, size = 9.2f, bold = true, align = Layout.Alignment.ALIGN_CENTER
            )

            helper.drawPageFrame(canvas, pageNum, label, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // PAGE 5: ನಮೂನೆ - 2 (ಧೃಢೀಕರಣ ಪ್ರಮಾಣ ಪತ್ರ)
        run {
            val page = helper.startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = helper.drawSectionTitle(
                canvas, helper.margin + 8f,
                "ನಮೂನೆ - 2 : ಧೃಢೀಕರಣ ಪ್ರಮಾಣ ಪತ್ರ",
                "(Non-Insurance & No-Duplicate Compensation Declaration Certificate)"
            )
            y += 18f
            val body = """
                ನಾನು ಈ ಮೂಲಕ ದೃಢೀಕರಿಸುವುದೇನೆಂದರೆ,

                ${p.beneficiaryTitle} ${p.beneficiaryName} ${p.relationPrefix} ${p.fatherSpouseName}, ಗ್ರಾಮ: ${p.village}, ತಾಲ್ಲೂಕು: ${p.taluk}, ಜಿಲ್ಲೆ: ${p.district} - ${p.pinCode} (ಮೊಬೈಲ್: ${p.mobileNumber}, ಆಧಾರ್: ${p.aadhaarNumber}, FRUITS ID: ${p.fruitsId}) ಆದ ನನಗೆ ಸೇರಿದ:

                • ಜಾನುವಾರು ವಿಧ / ತಳಿ: ${p.speciesBreed} (ಸಂಖ್ಯೆ: ${p.animalCount})
                • ಲಿಂಗ / ವಯಸ್ಸು: ${p.sex} / ${p.age}
                • ಚಹರೆ / ಕಿವಿಯೋಲೆ ಸಂಖ್ಯೆ: ${p.identificationMarks} / ${p.earTagNumber.ifBlank { "ಕಿವಿಯೋಲೆ ಇರುವುದಿಲ್ಲ" }}
                • ಮರಣ ದಿನಾಂಕ / ಕಾರಣ: ${p.dateOfDeath} / ${p.causeOfDeath}

                1. ಸದರಿ ಮರಣಹೊಂದಿದ ರಾಸುವು ಇಲಾಖೆಯ ಯಾವುದೇ ವಿಮಾ ಯೋಜನೆ ಅಥವಾ ಬ್ಯಾಂಕುಗಳ ಸಾಲ ಯೋಜನೆಗಳಡಿ ವಿಮೆಗೆ ಒಳಪಡಿಸಲ್ಪಟ್ಟಿರುವುದಿಲ್ಲ (${if (p.notInsuredConfirmed) "ದೃಢೀಕರಿಸಲಾಗಿದೆ" else "ಪರಿಶೀಲಿಸಬೇಕು"}).

                2. ಸದರಿ ರಾಸುವಿನ ಮರಣಕ್ಕೆ ಸಂಬಂಧಿಸಿದಂತೆ ಕಂದಾಯ, ಕೆ.ಇ.ಬಿ (BESCOM), ಅರಣ್ಯ ಇಲಾಖೆ ಅಥವಾ ಇತರ ಯಾವುದೇ ಸರ್ಕಾರಿ / ಖಾಸಗಿ ಸಂಸ್ಥೆಗಳಿಂದ ಪರಿಹಾರ ಧನವನ್ನು ಪಡೆದಿರುವುದಿಲ್ಲ ಮತ್ತು ಮುಂದೆ ಪಡೆಯುವುದೂ ಇಲ್ಲ (${if (!p.compensationElsewhere) "ದೃಢೀಕರಿಸಲಾಗಿದೆ" else "ವಿವರ: ${p.compensationElsewhereDetails}"}).

                3. ${if (p.noEarTagDeclaration) "ಮರಣದ ಸಂದರ್ಭದಲ್ಲಿ ರಾಸುವಿಗೆ ಕಿವಿಯೋಲೆ ಇರುವುದಿಲ್ಲವೆಂದು ದೃಢೀಕರಿಸುತ್ತೇನೆ." else "ಮರಣದ ಸಂದರ್ಭದಲ್ಲಿ ದಾಖಲಾದ ಕಿವಿಯೋಲೆ ಸಂಖ್ಯೆ: ${p.earTagNumber}."}

                4. ಮೇಲ್ಕಂಡ ಮಾಹಿತಿಗಳು ನನ್ನ ಅರಿವಿಗೆ ಬಂದಂತೆ ಸತ್ಯವಾಗಿದ್ದು, ಸುಳ್ಳು ಮಾಹಿತಿ ನೀಡಿದ್ದಲ್ಲಿ ಸರ್ಕಾರಿ ನಿಯಮಾನುಸಾರ ಕ್ರಮಕ್ಕೆ ಬದ್ಧನಾಗಿರುತ್ತೇನೆ.
            """.trimIndent()
            y += helper.drawTextBlock(canvas, body, helper.margin, y, helper.contentWidth, size = 10.2f, lineMult = 1.42f) + 54f

            helper.drawTextBlock(canvas, "ಸ್ಥಳ: ${p.village} / ಕುಂದೂರು\nದಿನಾಂಕ: ${p.proposalDate}", helper.margin, y, helper.contentWidth * 0.45f, size = 9.5f)
            helper.drawTextBlock(canvas, "\nಫಲಾನುಭವಿಯ ಸಹಿ\n(${p.beneficiaryName})", helper.margin + helper.contentWidth * 0.45f, y, helper.contentWidth * 0.55f, size = 9.5f, bold = true, align = Layout.Alignment.ALIGN_CENTER)

            y += 78f
            helper.drawTextBlock(
                canvas,
                "ಮೇಲ್ಕಂಡ ಫಲಾನುಭವಿಯ ದೃಢೀಕರಣವನ್ನು ಸ್ಥಳ ಪರಿಶೀಲನೆ ಹಾಗೂ ದಾಖಲೆಗಳ ಆಧಾರದ ಮೇಲೆ ದೃಢೀಕರಿಸಲಾಗಿದೆ.\n\nಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳ ಸಹಿ ಮತ್ತು ಮೊಹರು\n${p.vetOfficerName} (${p.vetOfficerKvc})\n${p.institutionName}",
                helper.margin, y, helper.contentWidth, size = 9.4f, bold = true, align = Layout.Alignment.ALIGN_CENTER
            )

            helper.drawPageFrame(canvas, pageNum, label, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // PAGE 6: ನಮೂನೆ - 5 (ಜಾನುವಾರು ಮೌಲ್ಯ ಪ್ರಮಾಣ ಪತ್ರ)
        run {
            val page = helper.startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = helper.drawSectionTitle(
                canvas, helper.margin + 8f,
                "ನಮೂನೆ - 5 : ಜಾನುವಾರು ಮೌಲ್ಯ ಪ್ರಮಾಣ ಪತ್ರ",
                "(Animal Valuation Certificate — Veterinary Dispensary, Kundur)"
            )
            y += 18f
            val body = """
                ${p.institutionName}, ${p.institutionTaluk} ತಾಲ್ಲೂಕು, ${p.institutionDistrict} ಜಿಲ್ಲೆ ಇಲ್ಲಿಂದ ನೀಡಲಾಗುವ ಜಾನುವಾರು ಮೌಲ್ಯ ಪ್ರಮಾಣ ಪತ್ರ:

                ${p.beneficiaryTitle} ${p.beneficiaryName} ${p.relationPrefix} ${p.fatherSpouseName}, ಗ್ರಾಮ: ${p.village}, ತಾಲ್ಲೂಕು: ${p.taluk}, ಜಿಲ್ಲೆ: ${p.district} - ${p.pinCode} ಇವರಿಗೆ ಸೇರಿದ ಕೆಳಕಂಡ ರಾಸುವು ದಿನಾಂಕ ${p.dateOfDeath} ರಂದು "${p.causeOfDeath}" ದಿಂದ ಮರಣಹೊಂದಿದ್ದು, ಸದರಿ ರಾಸುವಿನ ಮರಣಪೂರ್ವ ಮಾರುಕಟ್ಟೆ ಮೌಲ್ಯ ಹಾಗೂ ಇಲಾಖಾ ಯೋಜನೆಯಡಿ ಅನ್ವಯಿಸುವ ಪರಿಹಾರಧನದ ವಿವರ ಈ ಕೆಳಗಿನಂತಿದೆ:
            """.trimIndent()
            y += helper.drawTextBlock(canvas, body, helper.margin, y, helper.contentWidth, size = 10f, lineMult = 1.4f) + 18f

            val cw = listOf(190f, helper.contentWidth - 190f)
            val rows = listOf(
                "ರಾಸುವಿನ ವಿಧ / ತಳಿ" to "${p.speciesBreed} (ಸಂಖ್ಯೆ: ${p.animalCount})",
                "ಲಿಂಗ ಮತ್ತು ವಯಸ್ಸು" to "${p.sex} / ${p.age}",
                "ಚಹರೆ / ಗುರುತುಗಳು" to p.identificationMarks,
                "ಕಿವಿಯೋಲೆ ಸಂಖ್ಯೆ" to p.earTagNumber.ifBlank { "ಇಲ್ಲ" },
                "ಮರಣ ದಿನಾಂಕ / ಸ್ಥಳ" to "${p.dateOfDeath} / ${p.placeOfDeath.ifBlank { p.village }}",
                "ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆ ದಿನಾಂಕ" to "${p.postmortemDate} (${p.postmortemTime})",
                "ಅಂದಾಜು ಮಾರುಕಟ್ಟೆ ಮೌಲ್ಯ" to "ರೂ. ${p.estimatedMarketValue}/-",
                "ಶಿಫಾರಸು ಮಾಡಲಾದ ಪರಿಹಾರಧನ (Ex-gratia)" to "ರೂ. ${p.valuationAmount}/-\n(ರೂ. $kannadaWords ಮಾತ್ರ)"
            )
            for ((k, v) in rows) {
                y = helper.drawTableRow(canvas, y, cw, listOf(k, v), size = 9.2f, padV = 7f)
            }

            y += 24f
            val certText = "ಮೇಲ್ಕಂಡ ರಾಸುವಿನ ತಳಿ, ವಯಸ್ಸು, ದೇಹಸ್ಥಿತಿ ಹಾಗೂ ಸ್ಥಳೀಯ ಮಾರುಕಟ್ಟೆ ದರವನ್ನು ಪರಿಶೀಲಿಸಿ ಈ ಮೌಲ್ಯ ಪ್ರಮಾಣ ಪತ್ರವನ್ನು ನೀಡಲಾಗಿದೆ."
            y += helper.drawTextBlock(canvas, certText, helper.margin, y, helper.contentWidth, size = 9.6f, lineMult = 1.35f) + 64f

            helper.drawTextBlock(canvas, "ಸ್ಥಳ: ಕುಂದೂರು\nದಿನಾಂಕ: ${p.proposalDate}", helper.margin, y, helper.contentWidth * 0.45f, size = 9.4f)
            helper.drawTextBlock(
                canvas,
                "ಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳ ಸಹಿ & ಮೊಹರು\n${p.vetOfficerName}\n${p.vetOfficerKvc} | Mob: ${p.vetOfficerMobile}\n${p.institutionName}",
                helper.margin + helper.contentWidth * 0.45f, y, helper.contentWidth * 0.55f,
                size = 9.4f, bold = true, align = Layout.Alignment.ALIGN_CENTER
            )

            helper.drawPageFrame(canvas, pageNum, label, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // PAGE 7: ನಮೂನೆ - 4 (12-Item Document Checklist)
        run {
            val page = helper.startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = helper.drawSectionTitle(
                canvas, helper.margin,
                "ನಮೂನೆ - 4 : ಅಪ್‌ಲೋಡ್ ಮಾಡಬೇಕಾದ ದಾಖಲೆಗಳ ಪಟ್ಟಿ",
                "ಮುಖ್ಯ / ಹಿರಿಯ / ಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳು ಪರಿಶೀಲಿಸಬೇಕಾದ ದಾಖಲೆಗಳ ಪಟ್ಟಿ"
            )
            val cw = listOf(34f, helper.contentWidth - 134f, 100f)
            y = helper.drawTableRow(canvas, y, cw, listOf("ಕ್ರ. ಸಂ", "ದಾಖಲೆಗಳು", "ಲಗತ್ತುಗಳು"), size = 8.8f, isHeader = true)

            val items = listOf(
                Triple("1", "ಫಲಾನುಭವಿಯ ಹೆಸರು", "${p.beneficiaryName}"),
                Triple("2", "ಫಲಾನುಭವಿಯ ಅರ್ಜಿ (ನಮೂನೆ-1)", "ಲಗತ್ತಿಸಿದೆ ✓"),
                Triple("3", "ಭಾರತ್ ಪಶುಧನ್ ಆ್ಯಪ್ ನಲ್ಲಿ ಮರಣ ಹೊಂದಿದ ರಾಸುವಿನ ದೃಢೀಕರಣ ಪತ್ರ", helper.attachedKn(p.bharatPashudhanVerified)),
                Triple("4", "AHVS Mis New portal ನಲ್ಲಿ Format 10 ಭರ್ತಿ ಮಾಡಿ ಲಗತ್ತಿಸುವುದು", helper.attachedKn(p.ahvsFormat10Filled)),
                Triple("5", "ಫಲಾನುಭವಿಯ ಮುಂಗಡ ಹಣ ಸ್ವೀಕೃತಿ ರಶೀದಿ (3 ಪ್ರತಿಗಳಲ್ಲಿ - ನಮೂನೆ-3)", "ಲಗತ್ತಿಸಿದೆ ✓"),
                Triple("6", "FIR ವರದಿ (ಅನ್ವಯಿಸಿದರೆ)", if (p.firAttached) helper.attachedKn(p.firPhotoPath.isNotBlank()) else "ಅನ್ವಯಿಸುವುದಿಲ್ಲ"),
                Triple("7", "ಲ್ಯಾಬ್ ವರದಿ (ಅನ್ವಯಿಸಿದರೆ)", if (p.labReportAttached) helper.attachedKn(p.labReportPhotoPath.isNotBlank()) else "ಅನ್ವಯಿಸುವುದಿಲ್ಲ"),
                Triple("8", "ದೃಢೀಕೃತ ಬಣ್ಣದ ಫೋಟೋಗಳೊಂದಿಗೆ ಮರಣೋತ್ತರ ಪ್ರಮಾಣಪತ್ರ ಕಿವಿಯೋಲೆ ಸಂಖ್ಯೆಯೊಂದಿಗೆ", helper.attachedKn(p.beforePmPhotoPath.isNotBlank() && p.afterPmPhotoPath.isNotBlank())),
                Triple("9", "ಜಾನುವಾರು ಮೌಲ್ಯ ಪ್ರಮಾಣಪತ್ರ (ನಮೂನೆ-5)", "ಲಗತ್ತಿಸಿದೆ ✓"),
                Triple("10", "ಮರಣದ ಸಂದರ್ಭದಲ್ಲಿ ಕಿವಿಯೋಲೆ ಇಲ್ಲದ ಬಗ್ಗೆ ದೃಢೀಕರಣ", if (p.noEarTagDeclaration) "ಲಗತ್ತಿಸಿದೆ ✓" else "ಕಿವಿಯೋಲೆ ಇದೆ"),
                Triple("11", "ಫಲಾನುಭವಿಯ ಹೆಸರನ್ನು ನಮೂನೆ 3 & 7 ರಲ್ಲಿ ಭರ್ತಿ ಮಾಡುವಾಗ, ಬ್ಯಾಂಕ್ ಖಾತೆ, ಆಧಾರ್ ಕಾರ್ಡ್ ಮತ್ತು ಆರ್.ಐ.ಡಿ.ಯಲ್ಲಿ ಹೊಂದಾಣಿಕೆಯಾದ ಬಗ್ಗೆ ದೃಢೀಕರಣ", helper.attachedKn(p.passbookPhotoPath.isNotBlank() && p.aadhaarPhotoPath.isNotBlank())),
                Triple("12", "ಫಲಾನುಭವಿಯ ವಿಮೆಪರಿಹಾರ ಪಡೆಯುವ ನಾನ್ ಡ್ರಾಯಲ್ ಪ್ರಮಾಣ ಪತ್ರ (ನಮೂನೆ-2)", helper.attachedKn(p.notInsuredConfirmed && !p.compensationElsewhere))
            )
            for ((idx, desc, status) in items) {
                y = helper.drawTableRow(
                    canvas, y, cw, listOf(idx, desc, status), size = 8.4f, padV = 5.5f,
                    aligns = listOf(Layout.Alignment.ALIGN_CENTER, Layout.Alignment.ALIGN_NORMAL, Layout.Alignment.ALIGN_CENTER)
                )
            }
            y += 42f
            helper.drawTextBlock(canvas, "ದಿನಾಂಕ: ${p.proposalDate}\nಸ್ಥಳ: ಕುಂದೂರು", helper.margin, y, helper.contentWidth * 0.45f, size = 9f)
            helper.drawTextBlock(canvas, "ಪಶುವೈದ್ಯಾಧಿಕಾರಿಗಳ ಸಹಿ & ಮೊಹರು\n${p.vetOfficerName} (${p.vetOfficerKvc})", helper.margin + helper.contentWidth * 0.45f, y, helper.contentWidth * 0.55f, size = 9f, bold = true, align = Layout.Alignment.ALIGN_CENTER)

            helper.drawPageFrame(canvas, pageNum, label, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // PAGE 8: Department Post Mortem Report (Cattle)
        pageNum = SheepGoatPdfRenderer.renderPostMortemReport(helper, pdf, pageNum, p, isCattle = true, bundleLabel = label)

        // PAGE 9+: GPS Photos & Document Scans
        helper.appendPhotoAndDocumentPages(pdf, pageNum, p, label)
    }
}
