/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.IslamicEvent
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Generates standard .ics (iCalendar) exports for Islamic calendar events so users
 * can import Eid, Ramadan, Ashura, and Arafa dates into their device calendar app.
 */
object IcsExporter {

    fun exportIslamicEventToIcs(
        context: Context,
        event: IslamicEvent,
        approxGregorianCal: Calendar
    ) {
        val ics = buildIcsContent(
            events = listOf(event to approxGregorianCal)
        )
        shareIcsFile(context, "saharnoor_${event.hijriMonth}_${event.hijriDay}.ics", ics, event.titleEn)
    }

    fun exportEventsBatchToIcs(
        context: Context,
        eventsWithDates: List<Pair<IslamicEvent, Calendar>>
    ) {
        val ics = buildIcsContent(eventsWithDates)
        shareIcsFile(context, "saharnoor_islamic_events.ics", ics, "SaharNoor Islamic Calendar")
    }

    private fun buildIcsContent(events: List<Pair<IslamicEvent, Calendar>>): String {
        val dateFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val stampFmt = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val nowStamp = stampFmt.format(System.currentTimeMillis())

        return buildString {
            appendLine("BEGIN:VCALENDAR")
            appendLine("VERSION:2.0")
            appendLine("PRODID:-//SaharNoor//Islamic Calendar v2.0//EN")
            appendLine("CALSCALE:GREGORIAN")
            events.forEachIndexed { idx, (ev, cal) ->
                val startStr = dateFmt.format(cal.time)
                val nextCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val endStr = dateFmt.format(nextCal.time)
                appendLine("BEGIN:VEVENT")
                appendLine("UID:saharnoor-${ev.hijriMonth}-${ev.hijriDay}-$idx@saharnoor.app")
                appendLine("DTSTAMP:$nowStamp")
                appendLine("DTSTART;VALUE=DATE:$startStr")
                appendLine("DTEND;VALUE=DATE:$endStr")
                appendLine("SUMMARY:${escapeIcs(ev.titleEn)}")
                appendLine("DESCRIPTION:${escapeIcs("${ev.noteEn} (Hijri dates are moon-sighting dependent)")}")
                appendLine("END:VEVENT")
            }
            appendLine("END:VCALENDAR")
        }
    }

    private fun escapeIcs(text: String): String =
        text.replace("\\", "\\\\").replace(",", "\\,").replace(";", "\\;").replace("\n", "\\n")

    private fun shareIcsFile(context: Context, fileName: String, content: String, subject: String) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/calendar"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export Calendar (.ics)"))
    }
}
