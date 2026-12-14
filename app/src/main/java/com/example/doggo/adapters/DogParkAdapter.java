package com.example.doggo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doggo.R;
import com.example.doggo.models.DogPark;

import java.util.ArrayList;
import java.util.List;

public class DogParkAdapter extends RecyclerView.Adapter<DogParkAdapter.DogParkViewHolder> {

    public interface OnDogParkClickListener {
        void onDogParkClick(DogPark park);
    }

    private List<DogPark> parks = new ArrayList<>();
    private final OnDogParkClickListener listener;

    public DogParkAdapter(OnDogParkClickListener listener) {
        this.listener = listener;
    }

    public void setParks(List<DogPark> parks) {
        if (parks == null) {
            this.parks = new ArrayList<>();
        } else {
            this.parks = new ArrayList<>(parks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DogParkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dog_park, parent, false);
        return new DogParkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DogParkViewHolder holder, int position) {
        DogPark park = parks.get(position);
        holder.tvParkName.setText(park.getName());
        holder.tvDistance.setText(park.getDistanceLabel());
        holder.tvAddress.setText(park.getAddress());
        holder.tvNeighborhood.setText(park.getNeighborhood());
        holder.tvWalkingEta.setText(park.getWalkingTimeLabel());
        holder.tvFeatures.setText(park.getFeatures());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onDogParkClick(park);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return parks.size();
    }

    public static class DogParkViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvParkName;
        private final TextView tvDistance;
        private final TextView tvAddress;
        private final TextView tvNeighborhood;
        private final TextView tvWalkingEta;
        private final TextView tvFeatures;

        public DogParkViewHolder(@NonNull View itemView) {
            super(itemView);
            tvParkName = itemView.findViewById(R.id.tvParkName);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvNeighborhood = itemView.findViewById(R.id.tvNeighborhood);
            tvWalkingEta = itemView.findViewById(R.id.tvWalkingEta);
            tvFeatures = itemView.findViewById(R.id.tvFeatures);
        }
    }
}
