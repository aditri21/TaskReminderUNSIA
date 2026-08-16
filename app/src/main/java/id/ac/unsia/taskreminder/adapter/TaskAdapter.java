/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  TaskAdapter.java
 *  Adapter RecyclerView untuk menampilkan daftar aktivitas. Memakai
 *  ListAdapter + DiffUtil agar perubahan data tampil dengan animasi
 *  halus dan efisien.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.databinding.ItemTaskBinding;
import id.ac.unsia.taskreminder.util.DateUtils;

public class TaskAdapter extends ListAdapter<TaskEntity, TaskAdapter.TaskViewHolder> {

    /** Callback interaksi item ke Fragment. */
    public interface OnTaskActionListener {
        void onTaskClick(TaskEntity task);
        void onStatusChanged(TaskEntity task, boolean done);
        void onMenuClick(View anchor, TaskEntity task);
    }

    private final OnTaskActionListener listener;

    public TaskAdapter(OnTaskActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<TaskEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TaskEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull TaskEntity o, @NonNull TaskEntity n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull TaskEntity o, @NonNull TaskEntity n) {
                    return o.getTitle().equals(n.getTitle())
                            && o.getDescription().equals(n.getDescription())
                            && o.getDateTime() == n.getDateTime()
                            && o.getCategory().equals(n.getCategory())
                            && o.getPriority() == n.getPriority()
                            && o.isDone() == n.isDone()
                            && o.isReminderOn() == n.isReminderOn();
                }
            };

    public TaskEntity getTaskAt(int position) {
        return getItem(position);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding binding = ItemTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /* ------------------------- VIEW HOLDER ------------------------- */

    class TaskViewHolder extends RecyclerView.ViewHolder {

        private final ItemTaskBinding b;

        TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(final TaskEntity task) {
            b.tvTitle.setText(task.getTitle());

            // Deskripsi disembunyikan bila kosong
            if (task.getDescription().trim().isEmpty()) {
                b.tvDescription.setVisibility(View.GONE);
            } else {
                b.tvDescription.setVisibility(View.VISIBLE);
                b.tvDescription.setText(task.getDescription());
            }

            b.tvDateTime.setText(DateUtils.formatSmart(task.getDateTime()));
            b.tvCategory.setText(task.getCategory());
            b.tvPriority.setText(task.getPriorityLabel());

            // Warna penanda prioritas
            int priorityColor;
            switch (task.getPriority()) {
                case 2: priorityColor = R.color.priority_high; break;
                case 0: priorityColor = R.color.priority_low; break;
                default: priorityColor = R.color.priority_medium; break;
            }
            int color = ContextCompat.getColor(b.getRoot().getContext(), priorityColor);
            b.viewPriority.setBackgroundColor(color);
            b.tvPriority.setTextColor(color);

            // Ikon lonceng tampil bila pengingat aktif
            b.ivReminder.setVisibility(
                    task.isReminderOn() && !task.isDone() ? View.VISIBLE : View.GONE);

            // Tanda aktivitas terlambat
            if (task.isLate()) {
                b.tvDateTime.setTextColor(ContextCompat.getColor(
                        b.getRoot().getContext(), R.color.status_late));
            } else {
                b.tvDateTime.setTextColor(ContextCompat.getColor(
                        b.getRoot().getContext(), R.color.text_secondary));
            }

            // Judul dicoret bila aktivitas sudah selesai
            if (task.isDone()) {
                b.tvTitle.setPaintFlags(b.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                b.getRoot().setAlpha(0.6f);
            } else {
                b.tvTitle.setPaintFlags(b.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                b.getRoot().setAlpha(1f);
            }

            // setOnCheckedChangeListener dikosongkan dulu agar tidak terpicu saat recycle
            b.cbDone.setOnCheckedChangeListener(null);
            b.cbDone.setChecked(task.isDone());
            b.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null && isChecked != task.isDone()) {
                    listener.onStatusChanged(task, isChecked);
                }
            });

            b.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onTaskClick(task);
            });

            b.btnMore.setOnClickListener(v -> {
                if (listener != null) listener.onMenuClick(v, task);
            });
        }
    }
}
