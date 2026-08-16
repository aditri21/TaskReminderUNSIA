/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  SettingsFragment.java  (HALAMAN 4 - Bobot 20%)
 *  Halaman PENGATURAN. Seluruh nilai disimpan menggunakan SHARED
 *  PREFERENCES sehingga tetap tersimpan walaupun aplikasi ditutup:
 *      - Nama Pengguna
 *      - Status Notifikasi (ON/OFF)
 *  Fitur pengembangan: mode gelap, pengaturan suara notifikasi,
 *  pintasan sinkronisasi, dan hapus seluruh data.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.data.AppDatabase;
import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.databinding.FragmentSettingsBinding;
import id.ac.unsia.taskreminder.prefs.PrefManager;
import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.DateUtils;
import id.ac.unsia.taskreminder.util.ReminderScheduler;
import id.ac.unsia.taskreminder.viewmodel.TaskViewModel;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private PrefManager pref;
    private TaskViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pref = new PrefManager(requireContext());
        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        muatPengaturan();
        pasangListener();
    }

    /* ------------------------- MEMBACA SHARED PREFERENCES ------------------------- */
    private void muatPengaturan() {
        binding.etUserName.setText(pref.getUserName());
        tampilkanProfil(pref.getUserName());

        // Nilai switch diisi lebih dulu, listener dipasang setelahnya
        binding.switchNotif.setChecked(pref.isNotificationEnabled());
        binding.switchSound.setChecked(pref.isSoundEnabled());
        binding.switchDarkMode.setChecked(pref.isDarkMode());

        binding.switchSound.setEnabled(pref.isNotificationEnabled());
        binding.tvVersion.setText("Versi " + AppConstants.APP_VERSION);

        tampilkanWaktuSinkronisasi();
    }

    private void tampilkanProfil(String nama) {
        String tampil = TextUtils.isEmpty(nama) ? "Pengguna" : nama;
        binding.tvProfileName.setText(tampil);
        binding.tvUserInitial.setText(tampil.substring(0, 1).toUpperCase(DateUtils.LOCALE_ID));
    }

    private void tampilkanWaktuSinkronisasi() {
        long lastSync = pref.getLastSync();
        binding.tvLastSyncValue.setText(lastSync == 0
                ? "Belum pernah disinkronkan"
                : "Terakhir: " + DateUtils.formatFull(lastSync));
    }

    /* ------------------------- MENYIMPAN KE SHARED PREFERENCES ------------------------- */
    private void pasangListener() {

        // ---- Simpan nama pengguna ----
        binding.btnSaveProfile.setOnClickListener(v -> {
            String nama = binding.etUserName.getText() == null
                    ? "" : binding.etUserName.getText().toString().trim();

            if (TextUtils.isEmpty(nama)) {
                binding.tilUserName.setError("Nama pengguna tidak boleh kosong");
                return;
            }

            binding.tilUserName.setError(null);
            pref.setUserName(nama);          // <- disimpan ke Shared Preferences
            tampilkanProfil(nama);
            sembunyikanKeyboard();
            Toast.makeText(requireContext(), R.string.profil_tersimpan, Toast.LENGTH_SHORT).show();
        });

        // ---- Status notifikasi ON/OFF ----
        binding.switchNotif.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) return;
            pref.setNotificationEnabled(isChecked);   // <- Shared Preferences
            binding.switchSound.setEnabled(isChecked);
            Toast.makeText(requireContext(),
                    isChecked ? "Notifikasi diaktifkan" : "Notifikasi dinonaktifkan",
                    Toast.LENGTH_SHORT).show();
        });

        // ---- Suara & getar notifikasi ----
        binding.switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) return;
            pref.setSoundEnabled(isChecked);
            Toast.makeText(requireContext(), R.string.pengaturan_tersimpan,
                    Toast.LENGTH_SHORT).show();
        });

        // ---- Mode gelap ----
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) return;
            pref.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        });

        // ---- Pintasan sinkronisasi ----
        binding.layoutSync.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SyncActivity.class)));

        // ---- Hapus seluruh data aktivitas ----
        binding.layoutDeleteAll.setOnClickListener(v -> konfirmasiHapusSemua());

        // ---- Tentang aplikasi ----
        binding.layoutAbout.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AboutActivity.class)));
    }

    private void konfirmasiHapusSemua() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.label_hapus_semua)
                .setMessage(R.string.konfirmasi_hapus_semua)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.hapus, (d, w) -> hapusSemuaData())
                .show();
    }

    private void hapusSemuaData() {
        final Context appContext = requireContext().getApplicationContext();

        // Batalkan seluruh pengingat sebelum data dihapus
        AppDatabase.databaseExecutor.execute(() -> {
            List<TaskEntity> tasks = AppDatabase.getInstance(appContext)
                    .taskDao().getActiveRemindersSync();
            for (TaskEntity t : tasks) {
                ReminderScheduler.cancel(appContext, t.getId());
            }
        });

        viewModel.deleteAll(() -> {
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() ->
                    Toast.makeText(appContext, "Semua aktivitas telah dihapus",
                            Toast.LENGTH_SHORT).show());
        });
    }

    private void sembunyikanKeyboard() {
        View view = requireActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager)
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            view.clearFocus();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) tampilkanWaktuSinkronisasi();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
