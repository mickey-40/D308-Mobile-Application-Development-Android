package com.example.vacationscheduler.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.vacationscheduler.data.entity.Excursion;
import java.util.ArrayList;
import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.Holder> {

    public interface OnClick { void onClick(Excursion e); }
    public interface OnLong { void onLong(Excursion e); }

    private final OnClick onClick;
    private final OnLong onLong;
    private List<Excursion> data = new ArrayList<>();

    public ExcursionAdapter(OnClick onClick, OnLong onLong) { this.onClick = onClick; this.onLong = onLong; }

    public void submit(List<Excursion> list){ data = list!=null ? list : new ArrayList<>(); notifyDataSetChanged(); }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p, int v) {
        View view = LayoutInflater.from(p.getContext()).inflate(android.R.layout.simple_list_item_2, p, false);
        return new Holder(view);
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int pos) {
        Excursion e = data.get(pos);
        h.t1.setText(e.title);
        h.t2.setText(String.valueOf(e.date));
        h.itemView.setOnClickListener(v -> onClick.onClick(e));
        h.itemView.setOnLongClickListener(v -> { onLong.onLong(e); return true;});
    }
    @Override public int getItemCount(){ return data.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView t1, t2;
        Holder(@NonNull View itemView){ super(itemView); t1=itemView.findViewById(android.R.id.text1); t2=itemView.findViewById(android.R.id.text2); }
    }
}
