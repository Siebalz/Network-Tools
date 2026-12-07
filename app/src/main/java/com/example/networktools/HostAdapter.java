package com.example.networktools;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Adapter RecyclerView untuk daftar host. Strukturnya sama dengan HistoryAdapter,
 * hanya datanya array String biasa.
 */
public class HostAdapter extends RecyclerView.Adapter<HostAdapter.HostViewHolder> {

    public interface OnHostClickListener {
        void onHostClick(String host);
    }

    private final String[] hosts;
    private final LayoutInflater inflater;
    private final OnHostClickListener listener;

    public HostAdapter(Context context, String[] hosts, OnHostClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.hosts = hosts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_host, parent, false);
        return new HostViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull HostViewHolder holder, int position) {
        final String host = hosts[position];
        holder.tvHost.setText(host);
        holder.itemView.setOnClickListener(v -> listener.onHostClick(host));
    }

    @Override
    public int getItemCount() {
        return hosts.length;
    }

    static class HostViewHolder extends RecyclerView.ViewHolder {
        final TextView tvHost;

        HostViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHost = itemView.findViewById(R.id.tvHost);
        }
    }
}
