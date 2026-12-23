package com.example.util

/**
 * Converts rupee amounts into natural Kannada words using the Indian numbering system
 * (Crore / Lakh / Thousand / Hundred), for official Karnataka DAHVS Ex-Gratia forms.
 */
object KannadaNumberConverter {

    private val ones = arrayOf(
        "",
        "ಒಂದು",
        "ಎರಡು",
        "ಮೂರು",
        "ನಾಲ್ಕು",
        "ಐದು",
        "ಆರು",
        "ಏಳು",
        "ಎಂಟು",
        "ಒಂಬತ್ತು",
        "ಹತ್ತು",
        "ಹನ್ನೊಂದು",
        "ಹನ್ನೆರಡು",
        "ಹದಿಮೂರು",
        "ಹದಿನಾಲ್ಕು",
        "ಹದಿನೈದು",
        "ಹದಿನಾರು",
        "ಹದಿನೇಳು",
        "ಹದಿನೆಂಟು",
        "ಹತ್ತೊಂಬತ್ತು"
    )

    private val tens = arrayOf(
        "",
        "",
        "ಇಪ್ಪತ್ತು",
        "ಮೂವತ್ತು",
        "ನಲವತ್ತು",
        "ಐವತ್ತು",
        "ಅರವತ್ತು",
        "ಎಪ್ಪತ್ತು",
        "ಎಂಬತ್ತು",
        "ತೊಂಬತ್ತು"
    )

    private val tensPrefix = arrayOf(
        "",
        "",
        "ಇಪ್ಪತ್ತ",
        "ಮೂವತ್ತ",
        "ನಲವತ್ತ",
        "ಐವತ್ತ",
        "ಅರವತ್ತ",
        "ಎಪ್ಪತ್ತ",
        "ಎಂಬತ್ತ",
        "ತೊಂಬತ್ತ"
    )

    private val hundreds = arrayOf(
        "",
        "ನೂರು",
        "ಇನ್ನೂರು",
        "ಮುನ್ನೂರು",
        "ನಾಲ್ಕು ನೂರು",
        "ಐದು ನೂರು",
        "ಆರು ನೂರು",
        "ಏಳು ನೂರು",
        "ಎಂಟು ನೂರು",
        "ಒಂಬತ್ತು ನೂರು"
    )

    private val hundredsWithRemainder = arrayOf(
        "",
        "ನೂರಾ",
        "ಇನ್ನೂರ",
        "ಮುನ್ನೂರ",
        "ನಾಲ್ಕು ನೂರ",
        "ಐದು ನೂರ",
        "ಆರು ನೂರ",
        "ಏಳು ನೂರ",
        "ಎಂಟು ನೂರ",
        "ಒಂಬತ್ತು ನೂರ"
    )

    fun toKannadaRupees(amount: Long): String {
        if (amount <= 0L) return "ಶೂನ್ಯ ರೂಪಾಯಿಗಳು"
        val words = convert(amount).trim()
        return "$words ರೂಪಾಯಿಗಳು"
    }

    fun convert(number: Long): String {
        if (number == 0L) return "ಶೂನ್ಯ"
        if (number < 0L) return convert(-number)

        val parts = mutableListOf<String>()
        var remaining = number

        val crores = remaining / 10_000_000L
        remaining %= 10_000_000L
        if (crores > 0L) {
            val suffix = if (remaining > 0L) "ಕೋಟಿ" else "ಕೋಟಿ"
            parts.add("${convert(crores)} $suffix")
        }

        val lakhs = remaining / 100_000L
        remaining %= 100_000L
        if (lakhs > 0L) {
            val suffix = if (remaining > 0L) "ಲಕ್ಷದ" else "ಲಕ್ಷ"
            parts.add("${convertUnder100(lakhs.toInt())} $suffix")
        }

        val thousands = remaining / 1_000L
        remaining %= 1_000L
        if (thousands > 0L) {
            val suffix = if (remaining > 0L) "ಸಾವಿರದ" else "ಸಾವಿರ"
            val tWord = if (thousands == 1L) "ಒಂದು" else convertUnder100(thousands.toInt())
            parts.add("$tWord $suffix")
        }

        if (remaining > 0L) {
            parts.add(convertUnder1000(remaining.toInt()))
        }

        return parts.joinToString(" ").replace(Regex("\\s+"), " ").trim()
    }

    private fun convertUnder1000(n: Int): String {
        val h = n / 100
        val rem = n % 100
        if (h == 0) return convertUnder100(rem)
        if (rem == 0) return hundreds[h]
        return "${hundredsWithRemainder[h]} ${convertUnder100(rem)}"
    }

    private fun convertUnder100(n: Int): String {
        if (n < 20) return ones[n]
        val t = n / 10
        val u = n % 10
        return if (u == 0) tens[t] else "${tensPrefix[t]}${ones[u]}"
    }
}
