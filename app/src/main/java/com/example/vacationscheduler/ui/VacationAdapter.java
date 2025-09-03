package com.example.vacationscheduler.ui;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {
    private List<Vacation> data = new ArrayList<>();
    private final Consumer<Vacation> onClick;
    private final Consumer<Vacation> onLongClick;

    public VacationAdapter(Consumer<Vacation> onClick, Consumer<Vacation> onLongClick) {
        this.onClick = onClick; this.onLongClick = onLongClick;
    }

    public void submit(List<Vacation> vacations) {
        data = vacations;
        notifyDataSetChanged();
    }

    @Override
    public VacationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new VacationViewHolder(v);
    }

    @Override
    public void onBindViewHolder(VacationViewHolder h, int pos) {
        Vacation v = data.get(pos);
        h.title.setText(v.title);
        h.subtitle.setText(v.startDate + " → " + v.endDate);
        h.itemView.setOnClickListener(x -> onClick.accept(v));
        h.itemView.setOnLongClickListener(x -> { onLongClick.accept(v); return true; });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VacationViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        VacationViewHolder(View item) {
            super(item);
            title = item.findViewById(android.R.id.text1);
            subtitle = item.findViewById(android.R.id.text2);
        }
    }
}
