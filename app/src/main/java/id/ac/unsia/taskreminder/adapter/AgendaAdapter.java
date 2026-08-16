/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  AgendaAdapter.java
 *  Adapter ringkas untuk menampilkan "Agenda Terdekat" pada Dashboard.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.databinding.ItemAgendaBinding;
import id.ac.unsia.taskreminder.util.DateUtils;

public class AgendaAdapter extends RecyclerView.Adapter<AgendaAdapter.AgendaViewHolder> {

    public interface OnAgendaClickListener {
        void onAgendaClick(TaskEntity task);
    }

    private final List<TaskEntity> items = new ArrayList<>();
    private final OnAgendaClickListener listener;

    public AgendaAdapter(OnAgendaClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<TaskEntity> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AgendaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAgendaBinding binding = ItemAgendaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AgendaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AgendaViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class AgendaViewHolder extends RecyclerView.ViewHolder {

        private final ItemAgendaBinding b;

        AgendaViewHolder(ItemAgendaBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(TaskEntity task) {
            b.tvAgendaTitle.setText(task.getTitle());
            b.tvAgendaTime.setText(DateUtils.formatSmart(task.getDateTime()));
            b.tvAgendaCategory.setText(task.getCategory());

            int colorRes;
            switch (task.getPriority()) {
                case 2: colorRes = R.color.priority_high; break;
                case 0: colorRes = R.color.priority_low; break;
                default: colorRes = R.color.priority_medium; break;
            }
            b.viewAgendaDot.setBackgroundColor(
                    ContextCompat.getColor(b.getRoot().getContext(), colorRes));

            b.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onAgendaClick(task);
            });
        }
    }
}
