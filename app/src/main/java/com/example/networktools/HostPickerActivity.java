package com.example.networktools;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Layar daftar host yang dibuka dari PingActivity lewat startActivityForResult().
 * Kebalikan dari StatusActivity: di sini Activity kedua yang MENGIRIM data balik
 * ke Activity pertama (setResult lalu finish).
 */
public class HostPickerActivity extends AppCompatActivity {

    // Kunci extra untuk data yang dikembalikan. Dipakai juga oleh PingActivity.
    public static final String EXTRA_HOST = "com.example.networktools.EXTRA_HOST";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_host_picker);
        UiUtils.setupToolbar(this, true);

        // Daftar host diambil dari strings.xml (string-array common_hosts)
        String[] hosts = getResources().getStringArray(R.array.common_hosts);

        // RecyclerView butuh tiga hal: data, adapter (menyiapkan tiap baris),
        // dan layout manager (mengatur susunan baris, di sini vertikal).
        HostAdapter adapter = new HostAdapter(this, hosts, this::pilih);

        RecyclerView recyclerView = findViewById(R.id.recyclerHosts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    // Dipanggil adapter saat salah satu baris diklik
    private void pilih(String host) {
        Intent replyIntent = new Intent();
        replyIntent.putExtra(EXTRA_HOST, host);
        setResult(RESULT_OK, replyIntent); // paket jawaban yang diterima onActivityResult
        finish();                          // tutup layar ini, kembali ke PingActivity
    }

    // Secara default tombol Up membuat ulang parent (PingActivity), yang membuat isian
    // form hilang. Dengan finish() saja, PingActivity yang lama tetap utuh.
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
