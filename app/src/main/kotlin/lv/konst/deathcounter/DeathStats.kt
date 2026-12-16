package lv.konst.deathcounter

import java.text.DecimalFormat
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Constants and pure math of the counter.
 * No Android classes are used here, so everything runs in plain JVM unit tests.
 */
object DeathStats {

    /** Annual deaths worldwide: UN World Population Prospects 2024, medium variant. */
    val DEATHS_BY_YEAR: Map<Int, Long> = mapOf(
        2025 to 63_135_984L,
        2026 to 63_637_314L,
        2027 to 64_625_684L,
        2028 to 65_677_933L,
    )

    val FIRST_YEAR: Int = DEATHS_BY_YEAR.keys.min()
    val LAST_YEAR: Int = DEATHS_BY_YEAR.keys.max()

    /** Length of the mean Gregorian year in seconds. */
    const val SECONDS_PER_YEAR: Double = 365.2425 * 86_400

    /** Narrow no-break space, the thousands separator of the displayed number. */
    const val GROUP_SEPARATOR: Char = ' '

    private val numberFormat: DecimalFormat =
        (NumberFormat.getIntegerInstance(Locale.ROOT) as DecimalFormat).apply {
            isGroupingUsed = true
            groupingSize = 3
            decimalFormatSymbols = decimalFormatSymbols.apply { groupingSeparator = GROUP_SEPARATOR }
        }

    /** Deaths per second in [year]; years outside the table use its first or last year. */
    fun deathsPerSecond(year: Int): Double =
        DEATHS_BY_YEAR.getValue(year.coerceIn(FIRST_YEAR, LAST_YEAR)) / SECONDS_PER_YEAR

    fun yearOf(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Int =
        Instant.ofEpochMilli(epochMillis).atZone(zone).year

    /** Deaths between [lastResetMillis] and [nowMillis], at the rate of the current year. */
    fun count(nowMillis: Long, lastResetMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val elapsedMillis = (nowMillis - lastResetMillis).coerceAtLeast(0L)
        return floor(elapsedMillis / 1000.0 * deathsPerSecond(yearOf(nowMillis, zone))).toLong()
    }

    /**
     * The first millisecond after [nowMillis] at which [count] is larger than it is now: the
     * moment of the next death. Redrawing at these moments makes the number grow by one.
     */
    fun nextChange(
        nowMillis: Long, lastResetMillis: Long, zone: ZoneId = ZoneId.systemDefault()
    ): Long {
        val next = count(nowMillis, lastResetMillis, zone) + 1
        val rate = deathsPerSecond(yearOf(nowMillis, zone))
        var at = lastResetMillis + ceil(next * 1000.0 / rate).toLong()
        // Rounding in floating point may land one millisecond early.
        if (count(at, lastResetMillis, zone) < next) at++
        return maxOf(at, nowMillis + 1)
    }

    /** Digit grouping with narrow spaces: 1 234 567. Call from one thread only (DecimalFormat is not thread-safe). */
    fun format(count: Long): String = numberFormat.format(count)

    /**
     * Quantity to pass to Android plurals. English has two forms, "1 death" and "N deaths", so
     * this keeps the Long count inside the Int range without changing the form.
     */
    fun pluralQuantity(count: Long): Int = if (count == 1L) 1 else 2
}
