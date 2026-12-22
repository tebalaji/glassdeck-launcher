package com.glassdeck.launcher.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AgendaEvent(
    val id: Long,
    val title: String,
    val timeLabel: String
)

object CalendarHelper {
    fun hasCalendarPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun loadUpcomingEvents(context: Context, maxEvents: Int = 3): List<AgendaEvent> =
        withContext(Dispatchers.IO) {
            if (!hasCalendarPermission(context)) return@withContext emptyList()

            val now = System.currentTimeMillis()
            val endWindow = now + 24L * 60L * 60L * 1000L * 2L // Next 48 hours
            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, now)
            ContentUris.appendId(builder, endWindow)

            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.ALL_DAY
            )

            val events = mutableListOf<AgendaEvent>()
            val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
            val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())

            try {
                context.contentResolver.query(
                    builder.build(),
                    projection,
                    null,
                    null,
                    "${CalendarContract.Instances.BEGIN} ASC"
                )?.use { cursor ->
                    while (cursor.moveToNext() && events.size < maxEvents) {
                        val id = cursor.getLong(0)
                        val title = cursor.getString(1)?.takeIf { it.isNotBlank() } ?: "Untitled event"
                        val begin = cursor.getLong(2)
                        val allDay = cursor.getInt(3) == 1
                        val label = if (allDay) {
                            "${dayFmt.format(Date(begin))} · All day"
                        } else {
                            "${dayFmt.format(Date(begin))} · ${timeFmt.format(Date(begin))}"
                        }
                        events.add(AgendaEvent(id = id, title = title, timeLabel = label))
                    }
                }
            } catch (_: SecurityException) {
                return@withContext emptyList()
            } catch (_: Exception) {
                return@withContext emptyList()
            }

            events
        }
}
