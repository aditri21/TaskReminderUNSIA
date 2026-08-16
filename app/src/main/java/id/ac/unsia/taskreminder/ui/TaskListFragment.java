/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  TaskListFragment.java  (HALAMAN 3 - Bobot 35%)
 *  Halaman DATA AKTIVITAS. Menampilkan seluruh aktivitas dari Room
 *  Database serta menyediakan operasi:
 *      - Menampilkan seluruh aktivitas
 *      - Menambahkan aktivitas baru
 *      - Mengubah aktivitas
 *      - Menghapus aktivitas
 *  Fitur pengembangan: pencarian, filter status & kategori, tandai
 *  selesai, geser (swipe) untuk hapus/selesai, dan Undo.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.adapter.TaskAdapter;
import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.databinding.FragmentTaskListBinding;
import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.ReminderScheduler;
import id.ac.unsia.taskreminder.viewmodel.TaskViewModel;

public class TaskListFragment extends Fragment implements TaskAdapter.OnTaskActionListener {

    private FragmentTaskListBinding binding;
    private TaskViewModel viewModel;
    private TaskAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTaskListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupStatusFilter();
        setupCategoryFilter();
        setupSwipeAction();
        observeTasks();

        // Tombol tambah aktivitas
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditTaskActivity.class)));

        binding.swipeRefresh.setColorSchemeColors(
                ContextCompat.getColor(requireContext(), R.color.unsia_navy_light));
        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.resetFilter();
            resetFilterUi();
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    /* ------------------------- RECYCLER VIEW ------------------------- */
    private void setupRecyclerView() {
        adapter = new TaskAdapter(this);
        binding.rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTasks.setAdapter(adapter);
    }

    private void observeTasks() {
        viewModel.getFilteredTasks().observe(getViewLifecycleOwner(), tasks -> {
            adapter.submitList(tasks);

            boolean empty = (tasks == null || tasks.isEmpty());
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvTasks.setVisibility(empty ? View.GONE : View.VISIBLE);

            boolean sedangMencari = !viewModel.getCurrentFilter().query.isEmpty()
                    || !viewModel.getCurrentFilter().category.equals(AppConstants.CATEGORY_ALL)
                    || viewModel.getCurrentFilter().status != AppConstants.STATUS_ALL
                    || viewModel.getCurrentFilter().onlyToday;

            if (empty && sedangMencari) {
                binding.tvEmptyTitle.setText(R.string.empty_search_title);
                binding.tvEmptyDesc.setText(R.string.empty_search_desc);
            } else if (empty) {
                binding.tvEmptyTitle.setText(R.string.empty_title);
                binding.tvEmptyDesc.setText(R.string.empty_desc);
            }

            int jumlah = (tasks == null) ? 0 : tasks.size();
            binding.tvResultCount.setText("Menampilkan " + jumlah + " aktivitas");
        });
    }

    /* ------------------------- PENCARIAN ------------------------- */
    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                String keyword = s.toString();
                viewModel.setQuery(keyword);
                binding.ivClearSearch.setVisibility(
                        keyword.isEmpty() ? View.GONE : View.VISIBLE);
            }
        });

        binding.ivClearSearch.setOnClickListener(v -> binding.etSearch.setText(""));
    }

    /* ------------------------- FILTER STATUS ------------------------- */
    private void setupStatusFilter() {
        binding.chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                viewModel.setStatus(AppConstants.STATUS_ALL);
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipPending) {
                viewModel.setStatus(AppConstants.STATUS_PENDING);
            } else if (checkedId == R.id.chipDone) {
                viewModel.setStatus(AppConstants.STATUS_DONE);
            } else if (checkedId == R.id.chipToday) {
                viewModel.setOnlyToday();
            } else {
                viewModel.setStatus(AppConstants.STATUS_ALL);
            }
        });
    }

    /* ------------------------- FILTER KATEGORI ------------------------- */
    private void setupCategoryFilter() {
        ChipGroup group = binding.chipGroupCategory;
        group.removeAllViews();

        String[] kategori = getResources().getStringArray(R.array.kategori_aktivitas);
        String[] semua = new String[kategori.length + 1];
        semua[0] = AppConstants.CATEGORY_ALL;
        System.arraycopy(kategori, 0, semua, 1, kategori.length);

        for (int i = 0; i < semua.length; i++) {
            Chip chip = new Chip(requireContext());
            chip.setText(semua[i]);
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setId(View.generateViewId());
            chip.setTag(semua[i]);
            chip.setChecked(i == 0);
            group.addView(chip);
        }

        group.setOnCheckedStateChangeListener((g, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                viewModel.setCategory(AppConstants.CATEGORY_ALL);
                return;
            }
            View selected = g.findViewById(checkedIds.get(0));
            if (selected != null && selected.getTag() != null) {
                viewModel.setCategory(selected.getTag().toString());
            }
        });
    }

    private void resetFilterUi() {
        binding.etSearch.setText("");
        binding.chipAll.setChecked(true);
        if (binding.chipGroupCategory.getChildCount() > 0) {
            View first = binding.chipGroupCategory.getChildAt(0);
            if (first instanceof Chip) ((Chip) first).setChecked(true);
        }
    }

    /* ------------------------- GESER (SWIPE) ------------------------- */
    private void setupSwipeAction() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView rv,
                                  @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;

                TaskEntity task = adapter.getTaskAt(position);
                if (direction == ItemTouchHelper.LEFT) {
                    hapusDenganUndo(task);
                } else {
                    boolean statusBaru = !task.isDone();
                    onStatusChanged(task, statusBaru);
                    adapter.notifyItemChanged(position);
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv,
                                    @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int actionState, boolean isActive) {

                View itemView = vh.itemView;
                int backgroundRes = (dX < 0)
                        ? R.drawable.bg_swipe_delete
                        : R.drawable.bg_swipe_done;
                int iconRes = (dX < 0)
                        ? R.drawable.ic_delete_white
                        : R.drawable.ic_done_white;

                Drawable background = ContextCompat.getDrawable(requireContext(), backgroundRes);
                Drawable icon = ContextCompat.getDrawable(requireContext(), iconRes);

                if (background != null && dX != 0) {
                    background.setBounds(
                            itemView.getLeft(),
                            itemView.getTop(),
                            itemView.getRight(),
                            itemView.getBottom() - 20);
                    background.draw(c);
                }

                if (icon != null && dX != 0) {
                    int iconSize = 60;
                    int centerY = (itemView.getTop() + itemView.getBottom() - 20) / 2;
                    int top = centerY - iconSize / 2;
                    if (dX < 0) {
                        int right = itemView.getRight() - 50;
                        icon.setBounds(right - iconSize, top, right, top + iconSize);
                    } else {
                        int left = itemView.getLeft() + 50;
                        icon.setBounds(left, top, left + iconSize, top + iconSize);
                    }
                    icon.draw(c);
                }

                super.onChildDraw(c, rv, vh, dX, dY, actionState, isActive);
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(binding.rvTasks);
    }

    /* ------------------------- AKSI ITEM ------------------------- */

    @Override
    public void onTaskClick(TaskEntity task) {
        // Klik item -> buka halaman ubah aktivitas
        Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
        intent.putExtra(AppConstants.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onStatusChanged(TaskEntity task, boolean done) {
        viewModel.updateStatus(task.getId(), done);

        // Pengingat dibatalkan bila aktivitas ditandai selesai
        if (done) {
            ReminderScheduler.cancel(requireContext(), task.getId());
        } else {
            task.setDone(false);
            ReminderScheduler.schedule(requireContext(), task);
        }
    }

    @Override
    public void onMenuClick(View anchor, TaskEntity task) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_task_item, popup.getMenu());
        popup.getMenu().findItem(R.id.action_toggle)
                .setTitle(task.isDone() ? "Tandai Belum Selesai" : "Tandai Selesai");

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_edit) {
                onTaskClick(task);
                return true;
            } else if (id == R.id.action_toggle) {
                onStatusChanged(task, !task.isDone());
                return true;
            } else if (id == R.id.action_delete) {
                konfirmasiHapus(task);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void konfirmasiHapus(TaskEntity task) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.hapus_aktivitas)
                .setMessage(R.string.konfirmasi_hapus)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.hapus, (d, w) -> hapusDenganUndo(task))
                .show();
    }

    /** Hapus aktivitas + Snackbar "URUNGKAN" untuk mengembalikan data. */
    private void hapusDenganUndo(final TaskEntity task) {
        final Context appContext = requireContext().getApplicationContext();

        ReminderScheduler.cancel(appContext, task.getId());
        viewModel.delete(task, null);

        Snackbar.make(binding.getRoot(), R.string.aktivitas_dihapus, Snackbar.LENGTH_LONG)
                .setAction(R.string.urungkan, v -> viewModel.insert(task, newId -> {
                    // Callback berjalan di background thread milik Room
                    task.setId(newId);
                    ReminderScheduler.schedule(appContext, task);
                }))
                .setAnchorView(binding.fabAdd)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
