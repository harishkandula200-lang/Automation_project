package com.framework.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * DateTimeUtils — Date and Time Utility for Test Data and Reports
 *
 * Use cases:
 *  - Generating unique test data with timestamps (avoid collision in parallel runs)
 *  - Formatting dates for input fields
 *  - Generating report file names with run timestamps
 */
public final class DateTimeUtils {

    private DateTimeUtils() {}

    public static final DateTimeFormatter DATE_FORMAT       = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATETIME_FORMAT   = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter FILE_NAME_FORMAT  = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    public static final DateTimeFormatter DISPLAY_FORMAT    = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public static String currentTimestamp() {
        return LocalDateTime.now().format(FILE_NAME_FORMAT);
    }

    public static String today() {
        return LocalDate.now().format(DATE_FORMAT);
    }

    public static String currentDateTimeForDisplay() {
        return LocalDateTime.now().format(DATETIME_FORMAT);
    }

    /** Generates a unique string appended with current time — useful for test data */
    public static String uniqueString(String prefix) {
        return prefix + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmssSSS"));
    }

    public static String getCurrentIST() {
        return LocalDateTime.now(ZoneId.of("Asia/Kolkata"))
            .format(DATETIME_FORMAT);
    }
}
