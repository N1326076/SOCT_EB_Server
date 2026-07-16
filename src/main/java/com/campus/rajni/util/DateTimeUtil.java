package com.campus.rajni.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

// Central place for two formats:
//   date -> "14-Apr-2026"   (dd-MMM-yyyy)
//   time -> "14.00"         (HH.mm, dot instead of colon)
public final class DateTimeUtil {

    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);

    public static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH.mm", Locale.ENGLISH);

    private DateTimeUtil() {
    }

    public static String todayAsString() {
        return LocalDate.now().format(DATE_FORMAT);
    }

    public static String nowAsTimeString() {
        return LocalTime.now().format(TIME_FORMAT);
    }

    // Combined "14-Apr-2026 14.00" style stamp, used for createdAt/updatedAt.
    public static String nowAsStampString() {
        return todayAsString() + " " + nowAsTimeString();
    }

    // Returns null if the string doesn't match dd-MMM-yyyy.
    public static LocalDate tryParseDate(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value.trim(), DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    public static LocalTime tryParseTime(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalTime.parse(value.trim(), TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    // Combines date+time strings into a sortable LocalDateTime; null if either fails to parse.
    public static LocalDateTime tryParseDateTime(String datePart, String timePart) {
        LocalDate date = tryParseDate(datePart);
        LocalTime time = tryParseTime(timePart);
        if (date == null) return null;
        return date.atTime(time != null ? time : LocalTime.MIDNIGHT);
    }

    public static boolean isValidDate(String value) {
        return tryParseDate(value) != null;
    }

    public static boolean isValidTime(String value) {
        return tryParseTime(value) != null;
    }
}