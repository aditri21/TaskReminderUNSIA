/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  ReminderReceiver.java
 *  BroadcastReceiver yang dipanggil AlarmManager ketika tanggal & jam
 *  aktivitas tiba, lalu menampilkan notifikasi pengingat.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.NotificationHelper;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        int taskId = intent.getIntExtra(AppConstants.EXTRA_TASK_ID, 0);
        String title = intent.getStringExtra(AppConstants.EXTRA_TASK_TITLE);
        String desc = intent.getStringExtra(AppConstants.EXTRA_TASK_DESC);

        if (title == null || title.trim().isEmpty()) {
            title = "Pengingat Aktivitas";
        }

        NotificationHelper.createChannels(context);
        NotificationHelper.showReminderNotification(context, taskId, title, desc);
    }
}
