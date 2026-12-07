package com.example.networktools;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * Kumpulan fungsi yang dipakai berulang oleh banyak Activity, supaya kodenya
 * tidak ditulis ulang di tiap layar.
 */
public final class UiUtils {

    private UiUtils() {
    }

    // Membuat aplikasi tampil sampai ke belakang status bar dan navigation bar.
    // Android 15 ke atas memang memaksa begitu, jadi semua layar disamakan.
    // Status bar dibuat transparan dengan ikon putih karena latarnya toolbar biru.
    // Harus dipanggil SEBELUM setContentView().
    public static void enableEdgeToEdge(ComponentActivity activity) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT));
    }

    // Memasang Toolbar dari layout/toolbar.xml sebagai ActionBar. Dengan begitu
    // fungsi options menu (onCreateOptionsMenu) dan tombol Up bisa dipakai.
    // Harus dipanggil SETELAH setContentView(). Layout wajib punya view id "root".
    //
    // showUp = true menampilkan panah kembali di kiri toolbar.
    public static void setupToolbar(AppCompatActivity activity, boolean showUp) {
        final MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        activity.setSupportActionBar(toolbar);
        if (showUp && activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Karena layar tampil sampai ke belakang status bar, isinya perlu diberi
        // jarak (padding) supaya tidak tertutup status bar, navigation bar, dan keyboard.
        final int baseHeight = activity.getResources().getDimensionPixelSize(R.dimen.toolbar_height);
        View root = activity.findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime()); // ime = keyboard

            // Kiri, kanan, dan bawah diberi jarak di layout utama.
            // Bagian bawah memilih yang terbesar antara nav bar dan keyboard.
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom));

            // Bagian atas: toolbar dibuat lebih tinggi sebesar status bar,
            // jadi warna biru toolbar ikut menutupi area status bar.
            toolbar.setPadding(toolbar.getPaddingLeft(), bars.top, toolbar.getPaddingRight(), 0);
            ViewGroup.LayoutParams lp = toolbar.getLayoutParams();
            lp.height = baseHeight + bars.top;
            toolbar.setLayoutParams(lp);
            return insets;
        });
    }

    // Menyalin teks ke clipboard
    public static void copyText(Context context, String text) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("network-tools", text));
            Toast.makeText(context, R.string.toast_copied, Toast.LENGTH_SHORT).show();
        }
    }

    // Implicit intent ACTION_SEND: kita tidak menentukan aplikasi tujuan,
    // Android menampilkan daftar aplikasi yang bisa menerima teks (app chooser).
    public static void shareText(Context context, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_chooser)));
    }
}
