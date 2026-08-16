/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  DateUtils.java
 *  Kumpulan fungsi bantu untuk memformat tanggal & jam dalam Bahasa
 *  Indonesia serta menghitung rentang hari (hari ini / minggu ini).
 * =====================================================================
 */
package id.ac.unsia.taskreminder.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    public static final Locale LOCALE_ID = new Locale("id", "ID");

    private static final SimpleDateFormat FMT_DATE =
            new SimpleDateFormat("dd MMM yyyy", LOCALE_ID);
    private static final SimpleDateFormat FMT_DATE_LONG =
            new SimpleDateFormat("EEEE, dd MMMM yyyy", LOCALE_ID);
    private static final SimpleDateFormat FMT_TIME =
            new SimpleDateFormat("HH:mm", LOCALE_ID);
    private static final SimpleDateFormat FMT_FULL =
            new SimpleDateFormat("dd MMM yyyy • HH:mm", LOCALE_ID);

    private DateUtils() { }

    public static String formatDate(long millis) {
        return FMT_DATE.format(new Date(millis));
    }

    public static String formatDateLong(long millis) {
        return FMT_DATE_LONG.format(new Date(millis));
    }

    public static String formatTime(long millis) {
        return FMT_TIME.format(new Date(millis));
    }

    public static String formatFull(long millis) {
        return FMT_FULL.format(new Date(millis));
    }

    /** Label ramah pengguna: Hari Ini / Besok / Kemarin / tanggal biasa. */
    public static String formatSmart(long millis) {
        if (isToday(millis)) return "Hari Ini • " + formatTime(millis);
        if (isTomorrow(millis)) return "Besok • " + formatTime(millis);
        if (isYesterday(millis)) return "Kemarin • " + formatTime(millis);
        return formatFull(millis);
    }

    public static boolean isToday(long millis) {
        return isSameDay(millis, System.currentTimeMillis());
    }

    public static boolean isTomorrow(long millis) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, 1);
        return isSameDay(millis, c.getTimeInMillis());
    }

    public static boolean isYesterday(long millis) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -1);
        return isSameDay(millis, c.getTimeInMillis());
    }

    public static boolean isSameDay(long a, long b) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTimeInMillis(a);
        c2.setTimeInMillis(b);
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }

    /** Millis pada pukul 00:00:00 hari ini. */
    public static long startOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Millis pada pukul 23:59:59 hari ini. */
    public static long endOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTimeInMillis();
    }

    /** Sapaan berdasarkan jam perangkat: Selamat pagi/siang/sore/malam. */
    public static String greetingByTime() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 4 && hour < 11) return "Selamat pagi,";
        if (hour >= 11 && hour < 15) return "Selamat siang,";
        if (hour >= 15 && hour < 19) return "Selamat sore,";
        return "Selamat malam,";
    }

    /** Menggabungkan tanggal dari satu Calendar dengan jam dari nilai jam/menit. */
    public static long combine(int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.set(year, month, day, hour, minute, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
