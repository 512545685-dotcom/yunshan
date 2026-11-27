package com.example.data

import kotlin.math.roundToInt

enum class SwimStroke(
    val displayName: String,
    val kcalPerMinute: Double,
) {
    FREESTYLE("自由泳", 9.8),
    BREASTSTROKE("蛙泳", 8.2),
    BACKSTROKE("仰泳", 7.8),
    BUTTERFLY("蝶泳", 12.0),
    MIXED("混合泳", 9.5);

    companion object {
        fun fromKey(key: String): SwimStroke =
            entries.firstOrNull { it.name == key } ?: FREESTYLE
    }
}

enum class PoolType(
    val displayName: String,
    val shortLabel: String,
    val lengthMeters: Int?,
) {
    POOL_25M("25米短池", "25m 池", 25),
    POOL_50M("50米长池", "50m 池", 50),
    OPEN_WATER("公开水域", "公开水域", null);

    companion object {
        fun fromKey(key: String): PoolType =
            entries.firstOrNull { it.name == key } ?: POOL_25M
    }
}

enum class SwimMood(val displayName: String) {
    GREAT("状态极佳"),
    RELAXED("轻松惬意"),
    PUSHED("突破极限"),
    TIRED("略有疲惫");

    companion object {
        fun fromKey(key: String): SwimMood =
            entries.firstOrNull { it.name == key } ?: GREAT
    }
}

data class SwimSession(
    val id: Long = 0L,
    val dateKey: Int,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val stroke: SwimStroke,
    val poolType: PoolType,
    val mood: SwimMood,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val paceSecondsPer100m: Int
        get() = if (distanceMeters <= 0 || durationMinutes <= 0) {
            0
        } else {
            ((durationMinutes * 60.0) / (distanceMeters / 100.0)).roundToInt()
        }

    val formattedPace: String
        get() = formatPace(paceSecondsPer100m)

    val estimatedCalories: Int
        get() = (durationMinutes * stroke.kcalPerMinute).roundToInt()

    val lapsCount: Int?
        get() = poolType.lengthMeters?.let { len ->
            if (distanceMeters > 0) (distanceMeters / len).coerceAtLeast(1) else 0
        }
}

fun formatPace(secondsPer100m: Int): String {
    if (secondsPer100m <= 0) return "--'--\""
    val mins = secondsPer100m / 60
    val secs = secondsPer100m % 60
    return "%d'%02d\"".format(mins, secs)
}

fun formatDistanceCompact(meters: Int): String =
    if (meters >= 1000) {
        val km = meters / 1000.0
        if (meters % 1000 == 0) "${meters / 1000} km"
        else "%.2f km".format(km).trimEnd('0').trimEnd('.')
    } else {
        "$meters 米"
    }

fun formatDurationChinese(totalMinutes: Int): String {
    if (totalMinutes < 60) return "${totalMinutes} 分钟"
    val hours = totalMinutes / 60
    val rem = totalMinutes % 60
    return if (rem == 0) "${hours} 小时" else "${hours} 小时 ${rem} 分"
}
