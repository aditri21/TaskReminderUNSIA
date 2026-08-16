/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 *  Universitas : Universitas Siber Asia (UNSIA)
 * ---------------------------------------------------------------------
 *  AppConstants.java
 *  Kumpulan konstanta global aplikasi: identitas pembuat, nama channel
 *  notifikasi, key intent, dan nilai default kategori/prioritas.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.util;

public final class AppConstants {

    /* ---------------- IDENTITAS PEMBUAT APLIKASI ---------------- */
    public static final String DEVELOPER_NAME = "Adi Tri Mukti";
    public static final String DEVELOPER_NIM = "230401010146";
    public static final String DEVELOPER_KELAS = "IF701";
    public static final String DEVELOPER_PRODI = "PJJ Informatika";
    public static final String DEVELOPER_MATKUL = "Pemrograman Bergerak";
    public static final String DEVELOPER_KAMPUS = "Universitas Siber Asia";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_SIGNATURE =
            "Task Reminder UNSIA | Adi Tri Mukti | 230401010146 | IF701";

    /* ---------------- CHANNEL NOTIFIKASI ---------------- */
    public static final String CHANNEL_SYNC = "channel_sinkronisasi_unsia";
    public static final String CHANNEL_REMINDER = "channel_pengingat_unsia";
    public static final int NOTIF_ID_SYNC = 1001;
    public static final int NOTIF_ID_REMINDER_BASE = 2000;

    /* ---------------- KEY INTENT ---------------- */
    public static final String EXTRA_TASK_ID = "extra_task_id";
    public static final String EXTRA_TASK_TITLE = "extra_task_title";
    public static final String EXTRA_TASK_DESC = "extra_task_desc";
    public static final String EXTRA_OPEN_TAB = "extra_open_tab";

    /* ---------------- WORK MANAGER ---------------- */
    public static final String WORK_SYNC_NAME = "unsia_sync_work";
    public static final String KEY_PROGRESS = "key_progress";
    public static final String KEY_TOTAL_DATA = "key_total_data";

    /* ---------------- DURASI ---------------- */
    public static final long SPLASH_DURATION_MS = 3000L;  // Splash +- 3 detik
    public static final long SYNC_DURATION_MS = 5000L;    // Background task +- 5 detik

    /* ---------------- PRIORITAS ---------------- */
    public static final int PRIORITY_LOW = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_HIGH = 2;

    /* ---------------- FILTER STATUS ---------------- */
    public static final int STATUS_ALL = -1;
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_DONE = 1;

    public static final String CATEGORY_ALL = "Semua";

    private AppConstants() {
        // Kelas konstanta, tidak untuk di-instansiasi.
    }
}
