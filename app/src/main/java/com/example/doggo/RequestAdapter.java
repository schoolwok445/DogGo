package com.example.doggo;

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

import java.util.ArrayList;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    public interface OnRequestClickListener {
        void onApprove(Request request);
        void onDecline(Request request);
    }

    private List<Request> requests = new ArrayList<>();
    private boolean ownerMode;
    private final OnRequestClickListener listener;

    public RequestAdapter(boolean ownerMode, OnRequestClickListener listener) {
        this.ownerMode = ownerMode;
        this.listener = listener;
    }

    public void setRequests(List<Request> requests, boolean ownerMode) {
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
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Request request = requests.get(position);
        Context context = holder.itemView.getContext();

        holder.tvPerson.setText(request.getPersonName());
        holder.tvPost.setText(request.getPostTitle());
        holder.tvArea.setText(request.getArea() + " | " + request.getEta());

        if (Request.APPROVED.equals(request.getStatus())) {
            holder.tvStatus.setText(R.string.label_status_approved);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.success));
            holder.tvAddress.setText(context.getString(R.string.label_address_shown) + request.getAddress());
            holder.tvAddress.setTextColor(ContextCompat.getColor(context, R.color.success));
            holder.layoutButtons.setVisibility(View.GONE);
        } else if (Request.DECLINED.equals(request.getStatus())) {
            holder.tvStatus.setText(R.string.label_status_declined);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.error));
            holder.tvAddress.setText(R.string.label_address_hidden);
            holder.tvAddress.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            holder.layoutButtons.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setText(R.string.label_status_pending);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.primary));
            holder.tvAddress.setText(R.string.label_address_hidden);
            holder.tvAddress.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            holder.layoutButtons.setVisibility(ownerMode ? View.VISIBLE : View.GONE);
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

    public static class RequestViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvPerson;
        private final TextView tvStatus;
        private final TextView tvPost;
        private final TextView tvArea;
        private final TextView tvAddress;
        private final LinearLayout layoutButtons;
        private final Button btnApprove;
        private final Button btnDecline;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPerson = itemView.findViewById(R.id.tvPerson);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPost = itemView.findViewById(R.id.tvPost);
            tvArea = itemView.findViewById(R.id.tvArea);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            layoutButtons = itemView.findViewById(R.id.layoutButtons);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnDecline = itemView.findViewById(R.id.btnDecline);
        }
    }
}
