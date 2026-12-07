package com.example.networktools;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Menampilkan info koneksi yang sedang aktif.
 * Datanya diambil oleh NetworkHelper, class ini hanya mengisi ke TextView.
 *
 * Bagian P3 yang dipakai: mengirim data ke Activity lain dengan intent extras
 * (lihat kirimKeSubnet).
 */
public class StatusActivity extends AppCompatActivity {

    private TextView tvStatusTitle, tvStatusDesc, tvType, tvInternet, tvIp, tvGateway, tvDns, tvIface;
    private Button btnSubnet;

    // Disimpan di field karena dipakai lagi oleh kirimKeSubnet()
    private NetworkHelper.NetInfo lastInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_status);
        UiUtils.setupToolbar(this, true); // true = tampilkan tombol Up (panah kembali)

        // Hubungkan variabel Java dengan view di XML lewat id-nya
        tvStatusTitle = findViewById(R.id.tvStatusTitle);
        tvStatusDesc = findViewById(R.id.tvStatusDesc);
        tvType = findViewById(R.id.tvType);
        tvInternet = findViewById(R.id.tvInternet);
        tvIp = findViewById(R.id.tvIp);
        tvGateway = findViewById(R.id.tvGateway);
        tvDns = findViewById(R.id.tvDns);
        tvIface = findViewById(R.id.tvIface);
        btnSubnet = findViewById(R.id.btnSubnet);
        Button btnRefresh = findViewById(R.id.btnRefresh);

        btnRefresh.setOnClickListener(v -> muatStatus());
        btnSubnet.setOnClickListener(v -> kirimKeSubnet());

        muatStatus(); // isi data pertama kali saat layar dibuka
    }

    private void muatStatus() {
        lastInfo = NetworkHelper.getInfo(this);

        // Kartu besar di atas
        tvStatusTitle.setText(lastInfo.type);
        if (!lastInfo.connected) {
            tvStatusDesc.setText(R.string.status_disconnected_desc);
        } else {
            tvStatusDesc.setText(lastInfo.internet ? R.string.status_online : R.string.status_offline);
        }

        // Daftar detail
        tvType.setText(lastInfo.type);
        tvInternet.setText(lastInfo.internet ? R.string.yes : R.string.no);
        tvIp.setText(lastInfo.ipWithPrefix());
        tvGateway.setText(lastInfo.gateway);
        tvDns.setText(lastInfo.dns);
        tvIface.setText(lastInfo.iface);

        // Tombol subnet dimatikan kalau belum ada IP yang bisa dikirim
        btnSubnet.setEnabled(lastInfo.connected && lastInfo.prefix > 0);
    }

    // Explicit intent + extras: IP dan prefix dikirim ke SubnetActivity supaya
    // kalkulator langsung terisi dengan jaringan yang sedang dipakai.
    // Kuncinya (EXTRA_IP, EXTRA_PREFIX) didefinisikan di SubnetActivity,
    // jadi pengirim dan penerima pasti memakai nama yang sama.
    private void kirimKeSubnet() {
        Intent intent = new Intent(this, SubnetActivity.class);
        intent.putExtra(SubnetActivity.EXTRA_IP, lastInfo.ip);
        intent.putExtra(SubnetActivity.EXTRA_PREFIX, lastInfo.prefix);
        startActivity(intent);
    }
}
