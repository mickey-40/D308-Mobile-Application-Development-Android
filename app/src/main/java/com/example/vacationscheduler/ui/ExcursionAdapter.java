package com.example.vacationscheduler.ui; // ← change if your adapter lives elsewhere

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationscheduler.data.entity.Excursion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.Holder> {

    public interface OnClick { void onClick(Excursion e); }
    public interface OnLong  { void onLong(Excursion e); }

    private final OnClick onClick;
    private final OnLong onLong;
    private List<Excursion> data = new ArrayList<>();

    public ExcursionAdapter(@NonNull OnClick onClick, @NonNull OnLong onLong) {
        this.onClick = onClick;
        this.onLong = onLong;
        setHasStableIds(true);

    }



    /** Replace data and refresh. (Simple; fine for small lists) */
    public void submit(@NonNull List<Excursion> list) {
        this.data = (list != null) ? list : Collections.emptyList();
        notifyDataSetChanged();
    }

    @Override public long getItemId(int position) {
        if (position < 0 || position >= data.size()) return RecyclerView.NO_ID;
        long id = data.get(position).id;
        return id > 0 ? id : RecyclerView.NO_ID;
    }

    @NonNull
    @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {
        Excursion e = data.get(pos);
        h.t1.setText(e.title != null ? e.title : "(untitled)");
        h.t2.setText(e.date != null ? e.date.toString() : "(no date)");

        // Use current adapter position at click-time to avoid stale captures
        h.itemView.setOnClickListener(v -> {
            int p = h.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION && onClick != null) {
                onClick.onClick(data.get(p));
            }
        });

        h.itemView.setOnLongClickListener(v -> {
            int p = h.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION && onLong != null) {
                onLong.onLong(data.get(p));
            }
            return true;
        });
    }


    @Override public int getItemCount() { return data.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView t1, t2;
        Holder(@NonNull View itemView) {
            super(itemView);
            t1 = itemView.findViewById(android.R.id.text1);
            t2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
