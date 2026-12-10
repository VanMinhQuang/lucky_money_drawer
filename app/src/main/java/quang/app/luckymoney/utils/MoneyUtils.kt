package quang.app.luckymoney.utils

import quang.app.luckymoney.R

object MoneyUtils {
    /** Số tiền tối đa cho một phong bao. Ô nhập trên tờ tiền đủ chỗ hiện trọn số này. */
    const val MAX_ENVELOPE_AMOUNT: Long = 99_999_999L

    private val MAX_AMOUNT_DIGITS = MAX_ENVELOPE_AMOUNT.toString().length

    /**
     * Chuẩn hoá chuỗi người dùng nhập/dán vào ô số tiền thành chuỗi chữ số thuần
     * (bỏ dấu chấm, ký tự lạ, số 0 ở đầu).
     *
     * Trả về `null` nếu số vượt [MAX_ENVELOPE_AMOUNT] — khi đó phải giữ nguyên giá trị cũ,
     * để những gì hiển thị trên ô luôn đúng là số sẽ được bỏ vào phong bao.
     */
    fun normalizeAmountDigits(input: String): String? {
        val raw = input.filter { it in '0'..'9' }
        // Chỉ toàn số 0 thì giữ lại đúng một "0" để người dùng thấy phím đã ăn (vẫn không xác nhận được).
        val digits = raw.trimStart('0').ifEmpty { raw.take(1) }
        if (digits.length > MAX_AMOUNT_DIGITS) return null
        if (digits.isNotEmpty() && digits.toLong() > MAX_ENVELOPE_AMOUNT) return null
        return digits
    }

    /**
     * Breaks down an amount into the largest available denominations.
     * Denominations: 500k, 200k, 100k, 50k, 20k, 10k, 5k, 2k, 1k.
     */
    fun getMoneyBreakdown(amount: Int): List<Int> {
        val denominations = listOf(
            500_000 to R.drawable.money_500k,
            200_000 to R.drawable.money_200k,
            100_000 to R.drawable.money_100k,
            50_000 to R.drawable.money_50k,
            20_000 to R.drawable.money_20k,
            10_000 to R.drawable.money_10k,
            5_000 to R.drawable.money_5k,
            2_000 to R.drawable.money_2k,
            1_000 to R.drawable.money_1k
        )

        val result = mutableListOf<Int>()
        var remaining = amount

        for ((value, drawableRes) in denominations) {
            while (remaining >= value) {
                result.add(drawableRes)
                remaining -= value
            }
        }

        return result
    }

    /**
     * Formats an amount to Vietnamese currency string.
     * Example: 17000 -> 17.000đ
     */
    fun formatCurrency(amount: Int): String {
        return "%,dđ".format(amount).replace(',', '.')
    }

    /**
     * Groups a raw digit string into thousands with "." separators.
     * Example: "1234567" -> "1.234.567"
     */
    fun groupThousands(digits: String): String =
        digits.reversed().chunked(3).joinToString(".").reversed()
}
