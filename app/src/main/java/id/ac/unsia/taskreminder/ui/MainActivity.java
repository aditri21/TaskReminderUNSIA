/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  MainActivity.java  (HALAMAN 2 - Bobot 15%)
 *  Halaman utama yang menampung tiga halaman melalui BOTTOM NAVIGATION:
 *      1. Dashboard
 *      2. Data Aktivitas
 *      3. Pengaturan
 *  Sekaligus meminta izin notifikasi pada Android 13 (API 33) ke atas.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.databinding.ActivityMainBinding;
import id.ac.unsia.taskreminder.util.AppConstants;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private final DashboardFragment dashboardFragment = new DashboardFragment();
    private final TaskListFragment taskListFragment = new TaskListFragment();
    private final SettingsFragment settingsFragment = new SettingsFragment();

    /** Launcher permintaan izin POST_NOTIFICATIONS (Android 13+). */
    private final ActivityResultLauncher<String> notifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Toast.makeText(this,
                            getString(R.string.permission_notif_denied),
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupBottomNavigation();
        requestNotificationPermissionIfNeeded();

        if (savedInstanceState == null) {
            showFragment(dashboardFragment);
            binding.bottomNav.setSelectedItemId(R.id.nav_dashboard);
        }

        handleIntentTab(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntentTab(intent);
    }

    /** Membuka tab tertentu bila aplikasi dibuka dari notifikasi. */
    private void handleIntentTab(Intent intent) {
        if (intent == null) return;
        int tab = intent.getIntExtra(AppConstants.EXTRA_OPEN_TAB, -1);
        if (tab == 1) {
            selectTab(R.id.nav_aktivitas);
        } else if (tab == 2) {
            selectTab(R.id.nav_pengaturan);
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                showFragment(dashboardFragment);
                return true;
            } else if (id == R.id.nav_aktivitas) {
                showFragment(taskListFragment);
                return true;
            } else if (id == R.id.nav_pengaturan) {
                showFragment(settingsFragment);
                return true;
            }
            return false;
        });

        // Menekan ulang menu yang sama tidak membuat fragment baru
        binding.bottomNav.setOnItemReselectedListener(item -> { });
    }

    private void showFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    /** Dipanggil dari Dashboard untuk berpindah tab. */
    public void selectTab(int menuItemId) {
        binding.bottomNav.setSelectedItemId(menuItemId);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean granted = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    @Override
    public void onBackPressed() {
        // Bila tidak berada di Dashboard, kembali ke Dashboard terlebih dulu
        if (binding.bottomNav.getSelectedItemId() != R.id.nav_dashboard) {
            binding.bottomNav.setSelectedItemId(R.id.nav_dashboard);
        } else {
            super.onBackPressed();
        }
    }
}
