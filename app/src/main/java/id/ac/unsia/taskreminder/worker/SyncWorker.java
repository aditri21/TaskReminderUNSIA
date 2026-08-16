/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  SyncWorker.java
 *  BACKGROUND TASK menggunakan WorkManager.
 *  Proses berjalan di latar belakang selama +- 5 detik untuk
 *  mensimulasikan sinkronisasi data aktivitas. Progres dikirim ke UI
 *  melalui setProgressAsync() sehingga ProgressBar dapat bergerak,
 *  dan setelah selesai aplikasi mengirim Notification
 *  "Sinkronisasi Berhasil".
 * =====================================================================
 */
package id.ac.unsia.taskreminder.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import id.ac.unsia.taskreminder.data.AppDatabase;
import id.ac.unsia.taskreminder.data.TaskDao;
import id.ac.unsia.taskreminder.prefs.PrefManager;
import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.NotificationHelper;

public class SyncWorker extends Worker {

    private static final int TOTAL_STEP = 20;
    private static final long STEP_DELAY_MS = AppConstants.SYNC_DURATION_MS / TOTAL_STEP; // 250 ms

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        TaskDao dao = AppDatabase.getInstance(context).taskDao();

        int totalData = 0;

        // ---- Proses sinkronisasi (simulasi +- 5 detik) ----
        for (int step = 1; step <= TOTAL_STEP; step++) {

            // Jika pengguna menekan tombol BATALKAN, hentikan proses
            if (isStopped()) {
                return Result.failure();
            }

            try {
                Thread.sleep(STEP_DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return Result.failure();
            }

            int progress = (int) ((step * 100f) / TOTAL_STEP);
            setProgressAsync(new Data.Builder()
                    .putInt(AppConstants.KEY_PROGRESS, progress)
                    .build());
        }

        // ---- Finalisasi: perbarui waktu pembaruan seluruh data ----
        try {
            long now = System.currentTimeMillis();
            dao.touchAll(now);
            totalData = dao.countAllSync();

            PrefManager pref = new PrefManager(context);
            pref.setLastSync(now);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ---- Kirim notifikasi "Sinkronisasi Berhasil" ----
        NotificationHelper.showSyncNotification(context, totalData);

        Data output = new Data.Builder()
                .putInt(AppConstants.KEY_TOTAL_DATA, totalData)
                .putInt(AppConstants.KEY_PROGRESS, 100)
                .build();
        return Result.success(output);
    }
}
