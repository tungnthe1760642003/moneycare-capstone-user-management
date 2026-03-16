package com.management.user.Utils;

import java.time.*;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for handling Vietnam timezone operations.
 * Vietnam uses Indochina Time (ICT) with offset +07:00 year-round (no DST).
 */
public class TimeZoneUtil {

    public static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    public static final ZoneOffset VIETNAM_OFFSET = ZoneOffset.of("+07:00");

    /**
     * Get current time in Vietnam timezone as OffsetDateTime
     */
    public static OffsetDateTime nowVietnam() {
        return OffsetDateTime.now(VIETNAM_ZONE);
    }

    /**
     * Get current date in Vietnam timezone
     */
    public static LocalDate todayVietnam() {
        return LocalDate.now(VIETNAM_ZONE);
    }

    /**
     * Convert OffsetDateTime to Vietnam timezone
     */
    public static OffsetDateTime toVietnamTime(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.atZoneSameInstant(VIETNAM_ZONE).toOffsetDateTime();
    }

    /**
     * Start of day in Vietnam timezone (00:00:00+07:00)
     */
    public static OffsetDateTime startOfDayVietnam(LocalDate date) {
        if (date == null) {
            date = LocalDate.now(VIETNAM_ZONE);
        }
        return date.atStartOfDay(VIETNAM_ZONE).toOffsetDateTime();
    }

    /**
     * End of day in Vietnam timezone (23:59:59+07:00)
     */
    public static OffsetDateTime endOfDayVietnam(LocalDate date) {
        if (date == null) {
            date = LocalDate.now(VIETNAM_ZONE);
        }
        return date.atStartOfDay(VIETNAM_ZONE)
                .plusDays(1)
                .minusSeconds(1)
                .toOffsetDateTime();
    }

    /**
     * Format OffsetDateTime to ISO format string
     */
    public static String formatIso(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(dateTime);
    }

    /**
     * Parse ISO format string to OffsetDateTime
     */
    public static OffsetDateTime parseIso(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        return OffsetDateTime.parse(dateString, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    /**
     * Format OffsetDateTime to Vietnamese display format (dd/MM/yyyy HH:mm:ss)
     */
    public static String formatVietnames(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        OffsetDateTime vietnamTime = toVietnamTime(dateTime);
        return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").format(vietnamTime);
    }

    /**
     * Get date in Vietnam timezone from OffsetDateTime
     */
    public static LocalDate getDateInVietnam(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.atZoneSameInstant(VIETNAM_ZONE).toLocalDate();
    }
}
