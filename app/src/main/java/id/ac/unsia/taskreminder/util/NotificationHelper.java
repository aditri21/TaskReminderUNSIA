/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  NotificationHelper.java
 *  Mengelola pembuatan Notification Channel serta penampilan notifikasi:
 *    1. Notifikasi "Sinkronisasi Berhasil" (setelah background task)
 *    2. Notifikasi pengingat aktivitas (dari AlarmManager)
 *  Notifikasi hanya dikirim bila pengguna mengaktifkan notifikasi pada
 *  halaman Pengaturan (tersimpan di Shared Preferences).
 * =====================================================================
 */
package id.ac.unsia.taskreminder.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.prefs.PrefManager;
import id.ac.unsia.taskreminder.ui.MainActivity;

public final class NotificationHelper {

    private NotificationHelper() { }

    /** Membuat channel notifikasi (wajib pada Android 8.0 / API 26 ke atas). */
    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        NotificationChannel syncChannel = new NotificationChannel(
                AppConstants.CHANNEL_SYNC,
                context.getString(R.string.notif_channel_sync),
                NotificationManager.IMPORTANCE_DEFAULT);
        syncChannel.setDescription(context.getString(R.string.notif_channel_sync_desc));

        NotificationChannel reminderChannel = new NotificationChannel(
                AppConstants.CHANNEL_REMINDER,
                context.getString(R.string.notif_channel_reminder),
                NotificationManager.IMPORTANCE_HIGH);
        reminderChannel.setDescription(context.getString(R.string.notif_channel_reminder_desc));
        reminderChannel.enableVibration(true);

        manager.createNotificationChannel(syncChannel);
        manager.createNotificationChannel(reminderChannel);
    }

    /**
     * Notifikasi hasil BACKGROUND TASK.
     * Judul : "Sinkronisasi Berhasil"
     * Isi   : "Semua aktivitas berhasil diperbarui."
     */
    public static void showSyncNotification(Context context, int totalData) {
        PrefManager pref = new PrefManager(context);
        if (!pref.isNotificationEnabled()) return;

        String body = context.getString(R.string.notif_sync_body);
        if (totalData > 0) {
            body = body + " (" + totalData + " data)";
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, AppConstants.CHANNEL_SYNC)
                        .setSmallIcon(R.drawable.ic_sync_white)
                        .setContentTitle(context.getString(R.string.notif_sync_title))
                        .setContentText(body)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true)
                        .setContentIntent(buildMainIntent(context, 0));

        if (!pref.isSoundEnabled()) {
            builder.setSilent(true);
        }

        safeNotify(context, AppConstants.NOTIF_ID_SYNC, builder);
    }

    /** Notifikasi PENGINGAT aktivitas pada tanggal & jam yang dipilih pengguna. */
    public static void showReminderNotification(Context context, int taskId,
                                                String title, String description) {
        PrefManager pref = new PrefManager(context);
        if (!pref.isNotificationEnabled()) return;

        String body = (description == null || description.trim().isEmpty())
                ? "Saatnya mengerjakan aktivitas ini."
                : description;

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, AppConstants.CHANNEL_REMINDER)
                        .setSmallIcon(R.drawable.ic_notification_small)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setSubText(context.getString(R.string.notif_reminder_title))
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setAutoCancel(true)
                        .setContentIntent(buildMainIntent(context, taskId));

        if (!pref.isSoundEnabled()) {
            builder.setSilent(true);
        }

        safeNotify(context, AppConstants.NOTIF_ID_REMINDER_BASE + taskId, builder);
    }

    private static PendingIntent buildMainIntent(Context context, int requestCode) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(AppConstants.EXTRA_OPEN_TAB, 1); // buka tab Aktivitas
        return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Menampilkan notifikasi dengan penanganan izin POST_NOTIFICATIONS. */
    private static void safeNotify(Context context, int id, NotificationCompat.Builder builder) {
        try {
            NotificationManagerCompat managerCompat = NotificationManagerCompat.from(context);
            if (!managerCompat.areNotificationsEnabled()) return;
            managerCompat.notify(id, builder.build());
        } catch (SecurityException e) {
            // Izin notifikasi belum diberikan pengguna (Android 13+)
            e.printStackTrace();
        }
    }
}
