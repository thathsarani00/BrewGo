package com.brewgo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.brewgo.R;
import com.brewgo.model.Order;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    public interface OnOrderClickListener { void onOrderClick(Order order); }

    private final List<Order> orders;
    private final OnOrderClickListener listener;

    public OrderAdapter(List<Order> orders, OnOrderClickListener listener) {
        this.orders   = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvOrderId.setText("Order #" + order.getId());
        holder.tvTotal.setText(String.format("LKR %.2f", order.getTotalAmount()));
        holder.tvDate.setText(formatDate(order.getCreatedAt()));
        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));

        // Status badge styling
        String status = order.getOrderStatus() != null ? order.getOrderStatus() : "PENDING";
        holder.tvStatus.setText(formatStatus(status));
        applyStatusStyle(holder.tvStatus, status);

        // Item count
        int itemCount = order.getItems() != null ? order.getItems().size() : 0;
        holder.tvItems.setText(itemCount + (itemCount == 1 ? " item" : " items"));

        // Delivery type
        String type = order.getDeliveryType();
        if ("PICKUP".equals(type)) {
            holder.tvDeliveryType.setText("\uD83C\uDFEA  Pickup");
        } else {
            holder.tvDeliveryType.setText("\uD83D\uDE9A  Delivery");
        }
    }

    @Override
    public int getItemCount() { return orders.size(); }

    private void applyStatusStyle(TextView tv, String status) {
        int bgRes, textColor;
        switch (status) {
            case "DELIVERED":
            case "COMPLETED":
                bgRes = R.drawable.bg_status_delivered;
                textColor = R.color.statusGreen;
                break;
            case "PREPARING":
            case "READY":
                bgRes = R.drawable.bg_status_preparing;
                textColor = R.color.statusBlue;
                break;
            case "CANCELLED":
                bgRes = R.drawable.bg_status_cancelled;
                textColor = R.color.statusRed;
                break;
            case "OUT_FOR_DELIVERY":
                bgRes = R.drawable.bg_status_preparing;
                textColor = R.color.statusBlue;
                break;
            default: // PENDING, CONFIRMED
                bgRes = R.drawable.bg_status_pending;
                textColor = R.color.statusOrange;
                break;
        }
        tv.setBackgroundResource(bgRes);
        tv.setTextColor(tv.getContext().getColor(textColor));
    }

    private String formatStatus(String status) {
        if (status == null) return "Pending";
        switch (status) {
            case "PENDING": return "Pending";
            case "CONFIRMED": return "Confirmed";
            case "PREPARING": return "Preparing";
            case "READY": return "Ready";
            case "OUT_FOR_DELIVERY": return "On the way";
            case "DELIVERED":
            case "COMPLETED": return "Delivered";
            case "CANCELLED": return "Cancelled";
            default: return status;
        }
    }

    private String formatDate(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        try {
            SimpleDateFormat inFmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            Date date = inFmt.parse(raw);
            SimpleDateFormat outFmt = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US);
            return outFmt.format(date);
        } catch (ParseException e) {
            return raw;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvTotal, tvDate, tvItems, tvDeliveryType;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId     = itemView.findViewById(R.id.tvOrderId);
            tvStatus      = itemView.findViewById(R.id.tvOrderStatus);
            tvTotal       = itemView.findViewById(R.id.tvOrderTotal);
            tvDate        = itemView.findViewById(R.id.tvOrderDate);
            tvItems       = itemView.findViewById(R.id.tvOrderItems);
            tvDeliveryType = itemView.findViewById(R.id.tvDeliveryType);
        }
    }
}
