/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  SyncActivity.java  (HALAMAN 5 & 6 - Bobot 15% + 10%)
 *  Halaman BACKGROUND TASK. Ketika tombol "Mulai Background Task"
 *  ditekan, aplikasi menjalankan WorkManager selama +- 5 detik untuk
 *  mensimulasikan proses sinkronisasi data. Selama proses berlangsung
 *  ProgressBar ditampilkan, dan setelah selesai aplikasi mengirimkan
 *  NOTIFICATION "Sinkronisasi Berhasil".
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import java.util.List;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.databinding.ActivitySyncBinding;
import id.ac.unsia.taskreminder.prefs.PrefManager;
import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.DateUtils;
import id.ac.unsia.taskreminder.worker.SyncWorker;

public class SyncActivity extends AppCompatActivity {

    private ActivitySyncBinding binding;
    private WorkManager workManager;
    private PrefManager pref;

    private boolean sedangBerjalan = false;
    private boolean sudahDimulaiOtomatis = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySyncBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        workManager = WorkManager.getInstance(getApplicationContext());
        pref = new PrefManager(this);

        binding.toolbarSync.setNavigationOnClickListener(v -> finish());
        binding.btnSyncAction.setOnClickListener(v -> {
            if (sedangBerjalan) {
                batalkanSinkronisasi();
            } else {
                mulaiSinkronisasi();
            }
        });

        tampilkanWaktuSinkronisasiTerakhir();
        pantauProsesSinkronisasi();

        // Proses langsung dijalankan saat halaman dibuka dari tombol
        // "Mulai Background Task" pada Dashboard
        if (savedInstanceState == null && !sudahDimulaiOtomatis) {
            sudahDimulaiOtomatis = true;
            mulaiSinkronisasi();
        }
    }

    /* ------------------------- MENJALANKAN BACKGROUND TASK ------------------------- */
    private void mulaiSinkronisasi() {
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .addTag(AppConstants.WORK_SYNC_NAME)
                .build();

        workManager.enqueueUniqueWork(
                AppConstants.WORK_SYNC_NAME,
                ExistingWorkPolicy.REPLACE,
                request);

        binding.progressSync.setProgress(0);
        binding.tvPercent.setText("0%");
    }

    private void batalkanSinkronisasi() {
        workManager.cancelUniqueWork(AppConstants.WORK_SYNC_NAME);
        Toast.makeText(this, R.string.sync_cancelled, Toast.LENGTH_SHORT).show();
    }

    /* ------------------------- MEMANTAU STATUS WORKER ------------------------- */
    private void pantauProsesSinkronisasi() {
        workManager.getWorkInfosForUniqueWorkLiveData(AppConstants.WORK_SYNC_NAME)
                .observe(this, this::perbaruiTampilan);
    }

    private void perbaruiTampilan(List<WorkInfo> workInfoList) {
        if (workInfoList == null || workInfoList.isEmpty()) return;

        WorkInfo info = workInfoList.get(0);
        WorkInfo.State state = info.getState();

        if (state == WorkInfo.State.RUNNING) {
            sedangBerjalan = true;
            int progress = info.getProgress().getInt(AppConstants.KEY_PROGRESS, 0);

            binding.tvSyncStatus.setText(R.string.sync_running);
            binding.tvSyncSub.setText(R.string.sync_sub);
            binding.progressSync.setProgress(progress);
            binding.tvPercent.setText(progress + "%");
            binding.btnSyncAction.setText(R.string.btn_batalkan);
            mulaiAnimasiIkon();

        } else if (state == WorkInfo.State.SUCCEEDED) {
            sedangBerjalan = false;
            hentikanAnimasiIkon();

            Data output = info.getOutputData();
            int totalData = output.getInt(AppConstants.KEY_TOTAL_DATA, 0);

            binding.progressSync.setProgress(100);
            binding.tvPercent.setText("100%");
            binding.tvSyncStatus.setText(R.string.sync_done);
            binding.tvSyncSub.setText(getString(R.string.notif_sync_body)
                    + " (" + totalData + " data)");
            binding.btnSyncAction.setText(R.string.btn_selesai);
            tampilkanWaktuSinkronisasiTerakhir();

            if (!new PrefManager(this).isNotificationEnabled()) {
                Toast.makeText(this, R.string.notif_disabled_warning, Toast.LENGTH_LONG).show();
            }

        } else if (state == WorkInfo.State.CANCELLED || state == WorkInfo.State.FAILED) {
            sedangBerjalan = false;
            hentikanAnimasiIkon();
            binding.tvSyncStatus.setText(R.string.sync_cancelled);
            binding.tvSyncSub.setText(R.string.sync_idle);
            binding.btnSyncAction.setText(R.string.btn_mulai_sync);

        } else {
            // ENQUEUED / BLOCKED
            sedangBerjalan = true;
            binding.tvSyncStatus.setText(R.string.sync_running);
            binding.btnSyncAction.setText(R.string.btn_batalkan);
        }
    }

    private void tampilkanWaktuSinkronisasiTerakhir() {
        long lastSync = pref.getLastSync();
        binding.tvLastSyncInfo.setText(lastSync == 0
                ? "Belum pernah melakukan sinkronisasi"
                : "Sinkronisasi terakhir: " + DateUtils.formatFull(lastSync));
    }

    /* ------------------------- ANIMASI IKON ------------------------- */
    private void mulaiAnimasiIkon() {
        if (binding.ivSyncIcon.getAnimation() != null) return;

        RotateAnimation rotate = new RotateAnimation(
                0f, 360f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(1200);
        rotate.setRepeatCount(Animation.INFINITE);
        rotate.setInterpolator(new LinearInterpolator());
        binding.ivSyncIcon.startAnimation(rotate);
    }

    private void hentikanAnimasiIkon() {
        binding.ivSyncIcon.clearAnimation();
    }

    @Override
    protected void onDestroy() {
        hentikanAnimasiIkon();
        super.onDestroy();
    }
}
