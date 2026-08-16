/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  TaskReminderApp.java
 *  Kelas Application. Dijalankan paling awal ketika aplikasi dibuka:
 *    1. Menerapkan tema (mode gelap/terang) dari Shared Preferences
 *    2. Membuat Notification Channel
 * =====================================================================
 */
package id.ac.unsia.taskreminder;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import id.ac.unsia.taskreminder.prefs.PrefManager;
import id.ac.unsia.taskreminder.util.NotificationHelper;

public class TaskReminderApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // 1. Terapkan mode gelap sesuai pengaturan tersimpan (Shared Preferences)
        PrefManager pref = new PrefManager(this);
        AppCompatDelegate.setDefaultNightMode(
                pref.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);

        // 2. Siapkan channel notifikasi (sinkronisasi & pengingat)
        NotificationHelper.createChannels(this);
    }
}
