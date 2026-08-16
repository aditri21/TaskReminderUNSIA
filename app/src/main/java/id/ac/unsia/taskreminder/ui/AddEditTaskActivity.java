/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  AddEditTaskActivity.java  (bagian HALAMAN 3 - Bobot 35%)
 *  Form TAMBAH dan UBAH aktivitas. Data disimpan ke ROOM DATABASE.
 *  Bila pengingat diaktifkan, aplikasi otomatis menjadwalkan notifikasi
 *  melalui AlarmManager pada tanggal & jam yang dipilih.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.Calendar;

import id.ac.unsia.taskreminder.R;
import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.databinding.ActivityAddEditTaskBinding;
import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.DateUtils;
import id.ac.unsia.taskreminder.util.ReminderScheduler;
import id.ac.unsia.taskreminder.viewmodel.TaskViewModel;

public class AddEditTaskActivity extends AppCompatActivity {

    private ActivityAddEditTaskBinding binding;
    private TaskViewModel viewModel;

    private int taskId = -1;                 // -1 berarti mode TAMBAH
    private boolean sudahDimuat = false;     // penanda agar form tidak diisi berulang
    private TaskEntity taskLama = null;

    private final Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        taskId = getIntent().getIntExtra(AppConstants.EXTRA_TASK_ID, -1);

        siapkanToolbar();
        siapkanPilihanKategori();
        siapkanPemilihTanggalJam();

        if (taskId == -1) {
            siapkanModeTambah();
        } else {
            siapkanModeUbah();
        }

        binding.btnSave.setOnClickListener(v -> simpanAktivitas());
        binding.btnDelete.setOnClickListener(v -> konfirmasiHapus());
    }

    private void siapkanToolbar() {
        binding.toolbarForm.setTitle(taskId == -1
                ? getString(R.string.tambah_aktivitas)
                : getString(R.string.edit_aktivitas));
        binding.toolbarForm.setNavigationOnClickListener(v -> finish());
    }

    /* ------------------------- MODE TAMBAH ------------------------- */
    private void siapkanModeTambah() {
        // Default: satu jam dari sekarang, menit dibulatkan ke 00
        calendar.add(Calendar.HOUR_OF_DAY, 1);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        perbaruiTampilanTanggalJam();
        binding.chipMedium.setChecked(true);
        binding.switchReminder.setChecked(true);
        binding.btnDelete.setVisibility(View.GONE);
    }

    /* ------------------------- MODE UBAH ------------------------- */
    private void siapkanModeUbah() {
        binding.btnDelete.setVisibility(View.VISIBLE);

        viewModel.getTaskById(taskId).observe(this, task -> {
            if (task == null || sudahDimuat) return;
            sudahDimuat = true;
            taskLama = task;

            binding.etTitle.setText(task.getTitle());
            binding.etDescription.setText(task.getDescription());
            binding.actCategory.setText(task.getCategory(), false);
            binding.switchReminder.setChecked(task.isReminderOn());

            switch (task.getPriority()) {
                case AppConstants.PRIORITY_HIGH:
                    binding.chipHigh.setChecked(true);
                    break;
                case AppConstants.PRIORITY_LOW:
                    binding.chipLow.setChecked(true);
                    break;
                default:
                    binding.chipMedium.setChecked(true);
                    break;
            }

            calendar.setTimeInMillis(task.getDateTime());
            perbaruiTampilanTanggalJam();
        });
    }

    /* ------------------------- KATEGORI ------------------------- */
    private void siapkanPilihanKategori() {
        String[] kategori = getResources().getStringArray(R.array.kategori_aktivitas);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, kategori);
        binding.actCategory.setAdapter(adapter);

        if (taskId == -1) {
            binding.actCategory.setText(kategori[0], false);
        }
    }

    /* ------------------------- TANGGAL & JAM ------------------------- */

    /**
     * Field Tanggal dan Jam tidak boleh diketik manual, isinya hanya boleh
     * diubah lewat DatePickerDialog / TimePickerDialog.
     *
     * Catatan: TextInputEditText di dalam TextInputLayout sering TIDAK
     * memanggil OnClickListener ketika dibuat tidak dapat difokus, karena
     * sentuhan lebih dulu diproses oleh TextInputLayout. Karena itu pada
     * layout ditambahkan lapisan View transparan (overlayDate / overlayTime)
     * tepat di atas masing-masing field. Lapisan itulah yang menerima
     * sentuhan pengguna, sehingga pemilih tanggal & jam PASTI terbuka.
     */
    private void siapkanPemilihTanggalJam() {

        // 1) Matikan papan ketik pada kedua field
        matikanInputManual(binding.etDate);
        matikanInputManual(binding.etTime);

        // 2) Lapisan transparan di atas field -> jalur utama membuka pemilih
        binding.overlayDate.setOnClickListener(v -> tampilkanDatePicker());
        binding.overlayTime.setOnClickListener(v -> tampilkanTimePicker());

        // 3) Jalur cadangan: klik pada field maupun pada ikon di ujung field
        binding.etDate.setOnClickListener(v -> tampilkanDatePicker());
        binding.etTime.setOnClickListener(v -> tampilkanTimePicker());
        binding.tilDate.setEndIconOnClickListener(v -> tampilkanDatePicker());
        binding.tilTime.setEndIconOnClickListener(v -> tampilkanTimePicker());
    }

    /** Membuat EditText hanya bisa diisi lewat dialog, bukan lewat keyboard. */
    private void matikanInputManual(EditText editText) {
        editText.setInputType(InputType.TYPE_NULL);
        editText.setKeyListener(null);
        editText.setCursorVisible(false);
        editText.setFocusable(false);
        editText.setFocusableInTouchMode(false);
        editText.setLongClickable(false);
    }

    private void tampilkanDatePicker() {
        // Tutup papan ketik bila sedang terbuka agar dialog tampil penuh
        sembunyikanKeyboard();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    perbaruiTampilanTanggalJam();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void tampilkanTimePicker() {
        sembunyikanKeyboard();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    calendar.set(Calendar.SECOND, 0);
                    perbaruiTampilanTanggalJam();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true);
        dialog.show();
    }

    private void perbaruiTampilanTanggalJam() {
        binding.etDate.setText(DateUtils.formatDate(calendar.getTimeInMillis()));
        binding.etTime.setText(DateUtils.formatTime(calendar.getTimeInMillis()));
    }

    /** Menyembunyikan papan ketik sebelum dialog pemilih ditampilkan. */
    private void sembunyikanKeyboard() {
        View fokus = getCurrentFocus();
        if (fokus != null) {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(fokus.getWindowToken(), 0);
            fokus.clearFocus();
        }
    }

    /* ------------------------- SIMPAN ------------------------- */
    private void simpanAktivitas() {
        String judul = binding.etTitle.getText() == null
                ? "" : binding.etTitle.getText().toString().trim();
        String deskripsi = binding.etDescription.getText() == null
                ? "" : binding.etDescription.getText().toString().trim();
        String kategori = binding.actCategory.getText() == null
                ? "Lainnya" : binding.actCategory.getText().toString().trim();

        // ---- Validasi input ----
        if (TextUtils.isEmpty(judul)) {
            binding.tilTitle.setError(getString(R.string.error_judul_kosong));
            binding.etTitle.requestFocus();
            return;
        }
        binding.tilTitle.setError(null);

        if (TextUtils.isEmpty(binding.etDate.getText())) {
            Toast.makeText(this, R.string.error_tanggal_kosong, Toast.LENGTH_SHORT).show();
            return;
        }

        int prioritas = AppConstants.PRIORITY_MEDIUM;
        int checkedChip = binding.chipGroupPriority.getCheckedChipId();
        if (checkedChip == R.id.chipHigh) {
            prioritas = AppConstants.PRIORITY_HIGH;
        } else if (checkedChip == R.id.chipLow) {
            prioritas = AppConstants.PRIORITY_LOW;
        }

        final TaskEntity task = (taskLama != null) ? taskLama : new TaskEntity();
        task.setTitle(judul);
        task.setDescription(deskripsi);
        task.setDateTime(calendar.getTimeInMillis());
        task.setCategory(TextUtils.isEmpty(kategori) ? "Lainnya" : kategori);
        task.setPriority(prioritas);
        task.setReminderOn(binding.switchReminder.isChecked());
        task.setUpdatedAt(System.currentTimeMillis());

        if (taskId == -1) {
            // ---- TAMBAH data baru ke Room Database ----
            task.setCreatedAt(System.currentTimeMillis());
            viewModel.insert(task, newId -> {
                task.setId(newId);
                ReminderScheduler.schedule(getApplicationContext(), task);
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.aktivitas_disimpan, Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        } else {
            // ---- UBAH data yang sudah ada ----
            task.setId(taskId);
            viewModel.update(task, () -> {
                ReminderScheduler.schedule(getApplicationContext(), task);
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.aktivitas_diperbarui, Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        }
    }

    /* ------------------------- HAPUS ------------------------- */
    private void konfirmasiHapus() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.hapus_aktivitas)
                .setMessage(R.string.konfirmasi_hapus)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.hapus, (d, w) -> hapusAktivitas())
                .show();
    }

    private void hapusAktivitas() {
        if (taskLama == null) {
            finish();
            return;
        }
        ReminderScheduler.cancel(getApplicationContext(), taskLama.getId());
        viewModel.delete(taskLama, () -> runOnUiThread(() -> {
            Toast.makeText(this, R.string.aktivitas_dihapus, Toast.LENGTH_SHORT).show();
            finish();
        }));
    }
}
