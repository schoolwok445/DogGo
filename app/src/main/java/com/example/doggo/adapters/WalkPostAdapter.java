package com.example.doggo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doggo.R;
import com.example.doggo.models.WalkPost;

import java.util.ArrayList;
import java.util.List;

public class WalkPostAdapter extends RecyclerView.Adapter<WalkPostAdapter.WalkPostViewHolder> {

    public interface OnWalkPostClickListener {
        void onWalkPostClick(WalkPost post);
    }

    private List<WalkPost> walkPosts = new ArrayList<>();
    private final OnWalkPostClickListener listener;

    public WalkPostAdapter(OnWalkPostClickListener listener) {
        this.listener = listener;
    }

    public void setWalkPosts(List<WalkPost> walkPosts) {
        if (walkPosts == null) {
            this.walkPosts = new ArrayList<>();
        } else {
            this.walkPosts = new ArrayList<>(walkPosts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WalkPostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_walk_post, parent, false);
        return new WalkPostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WalkPostViewHolder holder, int position) {
        WalkPost post = walkPosts.get(position);
        holder.tvPostTitle.setText(post.getTitle());

        String ownerPart = post.getOwnerName() != null && !post.getOwnerName().isEmpty()
                ? " • " + post.getOwnerName()
                : "";
        holder.tvDogAndOwner.setText(post.getDogName() + ownerPart);
        holder.tvWalkTime.setText(post.getWalkTime());
        holder.tvGeneralArea.setText(post.getGeneralArea());

        String eta = post.getEstimatedEta();
        if (eta == null || eta.trim().isEmpty()) {
            eta = holder.itemView.getContext().getString(R.string.default_eta_placeholder);
        }
        holder.tvEstimatedEta.setText(eta);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onWalkPostClick(post);
            }
        });
    }

    @Override
    public int getItemCount() {
        return walkPosts.size();
    }

    public static class WalkPostViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvPostTitle;
        private final TextView tvDogAndOwner;
        private final TextView tvWalkTime;
        private final TextView tvGeneralArea;
        private final TextView tvEstimatedEta;

        public WalkPostViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPostTitle = itemView.findViewById(R.id.tvPostTitle);
            tvDogAndOwner = itemView.findViewById(R.id.tvDogAndOwner);
            tvWalkTime = itemView.findViewById(R.id.tvWalkTime);
            tvGeneralArea = itemView.findViewById(R.id.tvGeneralArea);
            tvEstimatedEta = itemView.findViewById(R.id.tvEstimatedEta);
        }
    }
}
