package com.example.vacationscheduler.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationscheduler.data.entity.Vacation;

import java.util.ArrayList;
import java.util.List;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {

    public interface OnItemClick { void onClick(Vacation v); }
    public interface OnItemLongClick { void onLongClick(Vacation v); }

    private final OnItemClick onClick;
    private final OnItemLongClick onLongClick;
    private List<Vacation> data = new ArrayList<>();

    public VacationAdapter(OnItemClick onClick, OnItemLongClick onLongClick) {
        this.onClick = onClick;
        this.onLongClick = onLongClick;
    }

    public void submit(List<Vacation> vacations) {
        data = vacations != null ? vacations : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new VacationViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VacationViewHolder h, int position) {
        final Vacation v = data.get(position);
        h.title.setText(v.title);
        h.subtitle.setText(v.startDate + " \u2192 " + v.endDate); // arrow

        h.itemView.setOnClickListener(view -> onClick.onClick(v));
        h.itemView.setOnLongClickListener(view -> { onLongClick.onLongClick(v); return true; });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VacationViewHolder extends RecyclerView.ViewHolder {
        final TextView title, subtitle;
        VacationViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subtitle = itemView.findViewById(android.R.id.text2);
        }
    }
}
