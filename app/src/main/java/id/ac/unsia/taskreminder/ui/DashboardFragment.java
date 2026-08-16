/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  DashboardFragment.java  (HALAMAN 2 - Bobot 15%)
 *  Menampilkan sapaan pengguna (dari Shared Preferences), STATISTIK
 *  aktivitas (fitur pengembangan), menu utama, tombol Background Task,
 *  serta agenda terdekat.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.adapter.AgendaAdapter;
import id.ac.unsia.taskreminder.databinding.FragmentDashboardBinding;
import id.ac.unsia.taskreminder.prefs.PrefManager;
import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.DateUtils;
import id.ac.unsia.taskreminder.viewmodel.TaskViewModel;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private TaskViewModel viewModel;
    private PrefManager pref;
    private AgendaAdapter agendaAdapter;

    // Penampung nilai statistik terakhir untuk menghitung progres
    private int totalTask = 0;
    private int doneTask = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pref = new PrefManager(requireContext());
        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        setupAgendaList();
        setupMenuClick();
        observeStatistics();
    }

    /* ------------------------- AGENDA TERDEKAT ------------------------- */
    private void setupAgendaList() {
        agendaAdapter = new AgendaAdapter(task -> {
            Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
            intent.putExtra(AppConstants.EXTRA_TASK_ID, task.getId());
            startActivity(intent);
        });
        binding.rvAgenda.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAgenda.setAdapter(agendaAdapter);

        viewModel.getUpcomingTasks().observe(getViewLifecycleOwner(), tasks -> {
            agendaAdapter.submit(tasks);
            boolean empty = (tasks == null || tasks.isEmpty());
            binding.rvAgenda.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.tvEmptyAgenda.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }

    /* ------------------------- MENU UTAMA ------------------------- */
    private void setupMenuClick() {
        // Menu: Data Aktivitas -> pindah ke tab Aktivitas
        binding.cardDataAktivitas.setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(R.id.nav_aktivitas));

        // Menu: Pengaturan -> pindah ke tab Pengaturan
        binding.cardPengaturan.setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(R.id.nav_pengaturan));

        // Menu: Tentang -> buka halaman Tentang
        binding.cardTentang.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AboutActivity.class)));

        // Tombol "Mulai Background Task" -> halaman Sinkronisasi
        binding.btnBackgroundTask.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SyncActivity.class)));
    }

    /* ------------------------- STATISTIK ------------------------- */
    private void observeStatistics() {
        viewModel.getTotalCount().observe(getViewLifecycleOwner(), value -> {
            totalTask = value == null ? 0 : value;
            binding.tvStatTotal.setText(String.valueOf(totalTask));
            updateProgress();
        });

        viewModel.getDoneCount().observe(getViewLifecycleOwner(), value -> {
            doneTask = value == null ? 0 : value;
            binding.tvStatDone.setText(String.valueOf(doneTask));
            updateProgress();
        });

        viewModel.getPendingCount().observe(getViewLifecycleOwner(), value ->
                binding.tvStatPending.setText(String.valueOf(value == null ? 0 : value)));
    }

    private void updateProgress() {
        int percent = (totalTask == 0) ? 0 : Math.round((doneTask * 100f) / totalTask);
        binding.progressCompletion.setProgress(percent);
        binding.tvProgressPercent.setText(percent + "%");
        binding.tvProgressInfo.setText(
                doneTask + " dari " + totalTask + " aktivitas telah selesai");
    }

    /* ------------------------- DATA DARI SHARED PREFERENCES ------------------------- */
    @Override
    public void onResume() {
        super.onResume();
        if (binding == null) return;

        // Sapaan & nama pengguna diambil dari Shared Preferences
        binding.tvGreeting.setText(DateUtils.greetingByTime());
        binding.tvUserName.setText(pref.getUserName());

        // Indikator status notifikasi
        binding.ivNotifStatus.setAlpha(pref.isNotificationEnabled() ? 1f : 0.4f);
        binding.ivNotifStatus.setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(R.id.nav_pengaturan));

        // Informasi sinkronisasi terakhir
        long lastSync = pref.getLastSync();
        binding.tvLastSync.setText(lastSync == 0
                ? "Belum pernah melakukan sinkronisasi"
                : "Sinkronisasi terakhir: " + DateUtils.formatFull(lastSync));

        binding.tvSignature.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.text_secondary));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
