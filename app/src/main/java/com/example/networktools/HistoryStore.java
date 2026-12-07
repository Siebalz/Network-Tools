package com.example.networktools;

import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan riwayat sederhana di memori (hilang saat aplikasi benar-benar ditutup).
 * Untuk penyimpanan permanen nanti bisa diganti SharedPreferences atau SQLite.
 */
public final class HistoryStore {

    private static final int MAX_ITEMS = 100;
    // static: satu list yang sama dipakai semua Activity, jadi data dari PingActivity
    // bisa dibaca oleh HistoryActivity.
    private static final List<HistoryItem> ITEMS = new ArrayList<>();

    private HistoryStore() {
    }

    // Disisipkan di indeks 0 supaya yang terbaru tampil paling atas di RecyclerView.
    // Dibatasi 100 item supaya memori tidak terus bertambah.
    public static void add(HistoryItem item) {
        ITEMS.add(0, item);
        while (ITEMS.size() > MAX_ITEMS) {
            ITEMS.remove(ITEMS.size() - 1);
        }
    }

    public static List<HistoryItem> getAll() {
        return ITEMS;
    }

    public static void clear() {
        ITEMS.clear();
    }
}
