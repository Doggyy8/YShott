package nl.yshott.app

import org.junit.Assert.*
import org.junit.Test

class CalendarExportRegressionTest {
    @Test fun unicodeLinesFoldWithoutSplittingCodePoints() {
        val title = "é🙂".repeat(50)
        val ics = CalendarExport.ics(listOf(Event(title = title, date = "2026-10-12")))
        assertTrue(ics.split("\r\n").all { it.toByteArray(Charsets.UTF_8).size <= 75 })
        assertTrue(ics.replace("\r\n ", "").contains("SUMMARY:" + title + "\r\n"))
    }

    @Test fun newlineVariantsCannotCreateExtraCalendarProperties() {
        val event = Event(id = "x\r\nEND:VEVENT", title = "School", date = "2026-10-12", time = "15:00", end = "16:00",
            note = "a\r\nBEGIN:VEVENT\rb\nc", place = "a,b;c")
        val text = CalendarExport.ics(listOf(event)).replace("\r\n ", "")
        assertTrue(text.contains("DESCRIPTION:a\\nBEGIN:VEVENT\\nb\\nc\r\n"))
        assertTrue(text.contains("UID:x\\nEND:VEVENT@yshott\r\n"))
        assertTrue(text.contains("LOCATION:a\\,b\\;c\r\n"))
        assertTrue(text.contains("DTSTART:20261012T130000Z"))
        assertEquals(1, text.split("\r\n").count { it == "BEGIN:VEVENT" })
        assertEquals(1, text.split("\r\n").count { it == "END:VEVENT" })
    }

    @Test fun recurrenceEndUsesAmsterdamOffset() {
        val event = Event(title = "School", date = "2026-10-12", repeat = "weekly", until = "2026-10-26")
        assertTrue(CalendarExport.ics(listOf(event)).contains("RRULE:FREQ=WEEKLY;UNTIL=20261026T225959Z"))
    }
}
