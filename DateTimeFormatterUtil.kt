package com.privateguard.callguard.util

import android.content.Context
import android.text.format.DateUtils
import java.text.DateFormat
import java.util.Date

object DateTimeFormatterUtil {
    fun formatTimestamp(context: Context, timestampMillis: Long): String {
        return if (DateUtils.isToday(timestampMillis)) {
            DateUtils.formatDateTime(
                context,
                timestampMillis,
                DateUtils.FORMAT_SHOW_TIME
            )
        } else {
            DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT
            ).format(Date(timestampMillis))
        }
    }
}
