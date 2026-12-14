package com.example.doggo.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doggo.R;
import com.example.doggo.models.WalkRequest;

import java.util.ArrayList;
import java.util.List;

public class WalkRequestAdapter extends RecyclerView.Adapter<WalkRequestAdapter.WalkRequestViewHolder> {

    public interface OnRequestActionListener {
        void onApprove(WalkRequest request);
        void onDecline(WalkRequest request);
    }

    private List<WalkRequest> requests = new ArrayList<>();
    private boolean ownerMode;
    private final OnRequestActionListener listener;

    public WalkRequestAdapter(boolean ownerMode, OnRequestActionListener listener) {
        this.ownerMode = ownerMode;
        this.listener = listener;
    }

    public void setRequests(List<WalkRequest> requests, boolean ownerMode) {
        this.ownerMode = ownerMode;
        if (requests == null) {
            this.requests = new ArrayList<>();
        } else {
            this.requests = new ArrayList<>(requests);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WalkRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_walk_request, parent, false);
        return new WalkRequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WalkRequestViewHolder holder, int position) {
        WalkRequest request = requests.get(position);
        Context context = holder.itemView.getContext();

        holder.tvWalkerName.setText(request.getWalkerName());
        holder.tvPostTitle.setText(request.getPostTitle());
        holder.tvAreaAndEta.setText(request.getGeneralArea() + " • " + request.getEstimatedEta());

        if (WalkRequest.STATUS_APPROVED.equals(request.getStatus())) {
            holder.tvStatusBadge.setText(R.string.status_approved);
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_approved);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.doggo_success));
            holder.tvAddressState.setText(
                    context.getString(R.string.address_revealed_prefix) + request.getExactAddress());
            holder.tvAddressState.setBackgroundResource(R.drawable.bg_badge_approved);
            holder.tvAddressState.setTextColor(ContextCompat.getColor(context, R.color.doggo_success));
            holder.layoutOwnerActions.setVisibility(View.GONE);
        } else if (WalkRequest.STATUS_DECLINED.equals(request.getStatus())) {
            holder.tvStatusBadge.setText(R.string.status_declined);
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_declined);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.doggo_error));
            holder.tvAddressState.setText(R.string.address_hidden_label);
            holder.tvAddressState.setBackgroundResource(R.drawable.bg_badge_privacy);
            holder.tvAddressState.setTextColor(ContextCompat.getColor(context, R.color.doggo_privacy_text));
            holder.layoutOwnerActions.setVisibility(View.GONE);
        } else {
            holder.tvStatusBadge.setText(R.string.status_pending);
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_neutral);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.doggo_primary_dark));
            holder.tvAddressState.setText(R.string.address_hidden_label);
            holder.tvAddressState.setBackgroundResource(R.drawable.bg_badge_privacy);
            holder.tvAddressState.setTextColor(ContextCompat.getColor(context, R.color.doggo_privacy_text));
            holder.layoutOwnerActions.setVisibility(ownerMode ? View.VISIBLE : View.GONE);
        }

        holder.btnApprove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onApprove(request);
            }
        });

        holder.btnDecline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDecline(request);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public static class WalkRequestViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvWalkerName;
        private final TextView tvStatusBadge;
        private final TextView tvPostTitle;
        private final TextView tvAreaAndEta;
        private final TextView tvAddressState;
        private final LinearLayout layoutOwnerActions;
        private final Button btnApprove;
        private final Button btnDecline;

        public WalkRequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWalkerName = itemView.findViewById(R.id.tvWalkerName);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvPostTitle = itemView.findViewById(R.id.tvPostTitle);
            tvAreaAndEta = itemView.findViewById(R.id.tvAreaAndEta);
            tvAddressState = itemView.findViewById(R.id.tvAddressState);
            layoutOwnerActions = itemView.findViewById(R.id.layoutOwnerActions);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnDecline = itemView.findViewById(R.id.btnDecline);
        }
    }
}
