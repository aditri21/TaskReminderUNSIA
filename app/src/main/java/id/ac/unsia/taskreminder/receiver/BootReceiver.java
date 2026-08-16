/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  BootReceiver.java
 *  Menjadwalkan ulang seluruh pengingat aktivitas setelah perangkat
 *  dinyalakan ulang (BOOT_COMPLETED), karena jadwal AlarmManager akan
 *  hilang ketika perangkat restart.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.List;

import id.ac.unsia.taskreminder.data.AppDatabase;
import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.util.NotificationHelper;
import id.ac.unsia.taskreminder.util.ReminderScheduler;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        final Context appContext = context.getApplicationContext();
        NotificationHelper.createChannels(appContext);

        // Query database dijalankan di background thread
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                List<TaskEntity> tasks = AppDatabase.getInstance(appContext)
                        .taskDao()
                        .getActiveRemindersSync();
                for (TaskEntity task : tasks) {
                    ReminderScheduler.schedule(appContext, task);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
