/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  PrefManager.java
 *  Pengelola SHARED PREFERENCES aplikasi. Menyimpan pengaturan yang
 *  harus tetap ada walaupun aplikasi ditutup:
 *    - Nama pengguna
 *    - Status notifikasi (ON/OFF)
 *    - Mode gelap (dark mode)
 *    - Suara/getar notifikasi
 *    - Waktu sinkronisasi terakhir
 * =====================================================================
 */
package id.ac.unsia.taskreminder.prefs;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefManager {

    private static final String PREF_NAME = "pref_task_reminder_unsia";

    public static final String KEY_USER_NAME = "key_user_name";
    public static final String KEY_NOTIF_ENABLED = "key_notif_enabled";
    public static final String KEY_SOUND_ENABLED = "key_sound_enabled";
    public static final String KEY_DARK_MODE = "key_dark_mode";
    public static final String KEY_LAST_SYNC = "key_last_sync";
    public static final String KEY_FIRST_RUN = "key_first_run";

    private final SharedPreferences sp;

    public PrefManager(Context context) {
        sp = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /* ------------------------- NAMA PENGGUNA ------------------------- */
    public String getUserName() {
        return sp.getString(KEY_USER_NAME, "Adi");
    }

    public void setUserName(String name) {
        sp.edit().putString(KEY_USER_NAME, name).apply();
    }

    /* ------------------------- NOTIFIKASI ------------------------- */
    public boolean isNotificationEnabled() {
        return sp.getBoolean(KEY_NOTIF_ENABLED, true);
    }

    public void setNotificationEnabled(boolean enabled) {
        sp.edit().putBoolean(KEY_NOTIF_ENABLED, enabled).apply();
    }

    public boolean isSoundEnabled() {
        return sp.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        sp.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    /* ------------------------- TEMA ------------------------- */
    public boolean isDarkMode() {
        return sp.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean dark) {
        sp.edit().putBoolean(KEY_DARK_MODE, dark).apply();
    }

    /* ------------------------- SINKRONISASI ------------------------- */
    public long getLastSync() {
        return sp.getLong(KEY_LAST_SYNC, 0L);
    }

    public void setLastSync(long millis) {
        sp.edit().putLong(KEY_LAST_SYNC, millis).apply();
    }

    /* ------------------------- FIRST RUN ------------------------- */
    public boolean isFirstRun() {
        return sp.getBoolean(KEY_FIRST_RUN, true);
    }

    public void setFirstRunDone() {
        sp.edit().putBoolean(KEY_FIRST_RUN, false).apply();
    }
}
