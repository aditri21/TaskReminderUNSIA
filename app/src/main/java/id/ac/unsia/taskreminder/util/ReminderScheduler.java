/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  ReminderScheduler.java
 *  FITUR PENGEMBANGAN: penjadwalan pengingat otomatis menggunakan
 *  AlarmManager. Ketika tanggal & jam aktivitas tiba, sistem akan
 *  memicu ReminderReceiver yang menampilkan notifikasi pengingat.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.receiver.ReminderReceiver;

public final class ReminderScheduler {

    private ReminderScheduler() { }

    /** Menjadwalkan pengingat untuk satu aktivitas. */
    public static void schedule(Context context, TaskEntity task) {
        if (task == null) return;

        // Batalkan jadwal lama agar tidak dobel
        cancel(context, task.getId());

        // Tidak dijadwalkan bila: pengingat mati, sudah selesai, atau waktu sudah lewat
        if (!task.isReminderOn() || task.isDone()) return;
        if (task.getDateTime() <= System.currentTimeMillis()) return;

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        PendingIntent pendingIntent = buildPendingIntent(context, task);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    && !alarmManager.canScheduleExactAlarms()) {
                // Izin alarm presisi belum diberikan -> gunakan alarm biasa
                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, task.getDateTime(), pendingIntent);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, task.getDateTime(), pendingIntent);
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP, task.getDateTime(), pendingIntent);
            }
        } catch (SecurityException e) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, task.getDateTime(), pendingIntent);
        }
    }

    /** Membatalkan pengingat sebuah aktivitas (mis. saat dihapus / ditandai selesai). */
    public static void cancel(Context context, int taskId) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                taskId,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private static PendingIntent buildPendingIntent(Context context, TaskEntity task) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(AppConstants.EXTRA_TASK_ID, task.getId());
        intent.putExtra(AppConstants.EXTRA_TASK_TITLE, task.getTitle());
        intent.putExtra(AppConstants.EXTRA_TASK_DESC, task.getDescription());
        return PendingIntent.getBroadcast(
                context,
                task.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
