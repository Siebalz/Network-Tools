package com.example.networktools;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Menampilkan daftar riwayat pengujian dengan RecyclerView.
 * Klik satu baris untuk melihat detail, ikon tempat sampah untuk menghapus semua.
 */
public class HistoryActivity extends AppCompatActivity {

    private HistoryAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_history);
        UiUtils.setupToolbar(this, true);

        recyclerView = findViewById(R.id.recyclerHistory);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Adapter memegang referensi ke list yang sama dengan HistoryStore,
        // jadi kalau list berubah kita cukup memanggil notifyDataSetChanged().
        adapter = new HistoryAdapter(this, HistoryStore.getAll(), this::tampilkanDetail);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        perbaruiTampilanKosong();
    }

    // Kalau riwayat kosong, sembunyikan list dan tampilkan teks petunjuk
    private void perbaruiTampilanKosong() {
        boolean kosong = HistoryStore.getAll().isEmpty();
        tvEmpty.setVisibility(kosong ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(kosong ? View.GONE : View.VISIBLE);
    }

    private void tampilkanDetail(HistoryItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(item.getType() + " • " + item.getTarget())
                .setMessage(item.getFormattedTime() + "\n\n" + item.getDetail())
                .setPositiveButton(R.string.dialog_close, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear_all) {
            // Tidak ada yang perlu dihapus kalau sudah kosong
            if (!HistoryStore.getAll().isEmpty()) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.dialog_clear_title)
                        .setMessage(R.string.dialog_clear_message)
                        .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                            HistoryStore.clear();
                            adapter.notifyDataSetChanged(); // beri tahu RecyclerView datanya berubah
                            perbaruiTampilanKosong();
                        })
                        .setNegativeButton(R.string.dialog_cancel, null)
                        .show();
            }
            return true;
        }
        // Klik tombol Up (panah kembali) juga masuk ke sini sebagai android.R.id.home.
        // Dibiarkan ke super supaya diurus otomatis sesuai parentActivityName di manifest.
        return super.onOptionsItemSelected(item);
    }
}
