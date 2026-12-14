package com.example.doggo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ParkAdapter extends RecyclerView.Adapter<ParkAdapter.ParkViewHolder> {

    public interface OnParkClickListener {
        void onParkClick(Park park);
    }

    private List<Park> parks = new ArrayList<>();
    private final OnParkClickListener listener;

    public ParkAdapter(OnParkClickListener listener) {
        this.listener = listener;
    }

    public void setParks(List<Park> parks) {
        if (parks == null) {
            this.parks = new ArrayList<>();
        } else {
            this.parks = new ArrayList<>(parks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ParkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_park, parent, false);
        return new ParkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ParkViewHolder holder, int position) {
        Park park = parks.get(position);
        holder.tvName.setText(park.getName());
        holder.tvAddress.setText(park.getAddress() + " (" + park.getArea() + ")");
        holder.tvDistance.setText(park.getDistanceText() + " | " + park.getWalkTimeText());
        holder.tvNotes.setText(park.getNotes());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onParkClick(park);
            }
        });
    }

    @Override
    public int getItemCount() {
        return parks.size();
    }

    public static class ParkViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvName;
        private final TextView tvAddress;
        private final TextView tvDistance;
        private final TextView tvNotes;

        public ParkViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvNotes = itemView.findViewById(R.id.tvNotes);
        }
    }
}
