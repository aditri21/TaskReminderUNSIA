/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  SplashActivity.java  (HALAMAN 1 - Bobot 5%)
 *  Halaman pembuka yang menampilkan logo Universitas Siber Asia selama
 *  +- 3 detik, kemudian otomatis berpindah ke halaman Dashboard.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import id.ac.unsia.taskreminder.databinding.ActivitySplashBinding;
import id.ac.unsia.taskreminder.prefs.PrefManager;
import id.ac.unsia.taskreminder.util.AppConstants;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Animasi sederhana pada logo & teks agar tampilan lebih hidup
        binding.cardLogo.setAlpha(0f);
        binding.cardLogo.setScaleX(0.75f);
        binding.cardLogo.setScaleY(0.75f);
        binding.cardLogo.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(900)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        binding.tvAppName.setAlpha(0f);
        binding.tvAppName.animate().alpha(1f).setStartDelay(350).setDuration(800).start();
        binding.tvTagline.setAlpha(0f);
        binding.tvTagline.animate().alpha(1f).setStartDelay(600).setDuration(800).start();

        // Tandai bahwa aplikasi sudah pernah dijalankan (Shared Preferences)
        PrefManager pref = new PrefManager(this);
        if (pref.isFirstRun()) {
            pref.setFirstRunDone();
        }

        // Pindah ke Dashboard setelah +- 3 detik
        handler.postDelayed(this::goToDashboard, AppConstants.SPLASH_DURATION_MS);
    }

    private void goToDashboard() {
        if (isFinishing() || isDestroyed()) return;
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
