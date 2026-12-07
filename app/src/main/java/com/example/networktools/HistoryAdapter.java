package com.example.networktools;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter = penghubung antara data (list HistoryItem) dan tampilan (item_history.xml).
 * Tiga method wajib: onCreateViewHolder, onBindViewHolder, getItemCount.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    // Interface supaya adapter tidak perlu tahu apa yang terjadi saat baris diklik;
    // itu urusan Activity yang memasangnya.
    public interface OnItemClickListener {
        void onItemClick(HistoryItem item);
    }

    private final List<HistoryItem> items;
    private final LayoutInflater inflater;
    private final OnItemClickListener listener;

    public HistoryAdapter(Context context, List<HistoryItem> items, OnItemClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Dipanggil hanya beberapa kali: membuat tampilan baris dari XML.
        // View lama yang keluar layar akan didaur ulang, itu yang membuat RecyclerView hemat.
        View itemView = inflater.inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        // Dipanggil setiap baris muncul: isi tampilan dengan data pada posisi tersebut
        final HistoryItem item = items.get(position);
        holder.tvTitle.setText(item.getType() + " • " + item.getTarget());
        holder.tvSummary.setText(item.getSummary());
        holder.tvTime.setText(item.getFormattedTime());
        holder.ivIcon.setImageResource(HistoryItem.TYPE_SUBNET.equals(item.getType())
                ? R.drawable.ic_subnet : R.drawable.ic_ping);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ViewHolder menyimpan referensi view di satu baris, supaya findViewById
    // tidak dipanggil berulang-ulang setiap scroll.
    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvTitle;
        final TextView tvSummary;
        final TextView tvTime;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSummary = itemView.findViewById(R.id.tvSummary);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
