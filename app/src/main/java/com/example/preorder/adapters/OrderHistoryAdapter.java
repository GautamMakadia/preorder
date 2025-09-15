package com.example.preorder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.models.OrderHistory;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderHistoryViewHolder> {

    private Context context;
    private List<OrderHistory> orderHistoryList;
    private SimpleDateFormat dateFormat;

    public OrderHistoryAdapter(Context context, List<OrderHistory> orderHistoryList) {
        this.context = context;
        this.orderHistoryList = orderHistoryList;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public OrderHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new OrderHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderHistoryViewHolder holder, int position) {
        OrderHistory order = orderHistoryList.get(position);

        holder.textOrderId.setText("Order #" + order.getId());
        holder.textCanteenName.setText(order.getCanteenName());
        holder.textOrderDate.setText(dateFormat.format(order.getOrderDate()));
        holder.textTotalAmount.setText("₹" + String.format("%.2f", order.getTotalAmount()));
        holder.textOrderStatus.setText(order.getStatus());

        // Build items string
        StringBuilder itemsBuilder = new StringBuilder();
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (int i = 0; i < order.getItems().size(); i++) {
                OrderHistory.OrderItem item = order.getItems().get(i);
                itemsBuilder.append(item.getQuantity())
                           .append("x ")
                           .append(item.getItemName());
                if (i < order.getItems().size() - 1) {
                    itemsBuilder.append(", ");
                }
            }
        } else {
            itemsBuilder.append("No items");
        }
        holder.textOrderItems.setText(itemsBuilder.toString());

        // Set status color
        switch (order.getStatus().toLowerCase()) {
            case "pending":
                holder.textOrderStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
                break;
            case "confirmed":
            case "preparing":
                holder.textOrderStatus.setTextColor(context.getResources().getColor(android.R.color.holo_blue_dark));
                break;
            case "ready":
            case "completed":
                holder.textOrderStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
                break;
            case "cancelled":
                holder.textOrderStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
                break;
            default:
                holder.textOrderStatus.setTextColor(context.getResources().getColor(android.R.color.black));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return orderHistoryList.size();
    }

    public static class OrderHistoryViewHolder extends RecyclerView.ViewHolder {
        TextView textOrderId;
        TextView textCanteenName;
        TextView textOrderDate;
        TextView textTotalAmount;
        TextView textOrderStatus;
        TextView textOrderItems;

        public OrderHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textOrderId = itemView.findViewById(R.id.textOrderId);
            textCanteenName = itemView.findViewById(R.id.textCanteenName);
            textOrderDate = itemView.findViewById(R.id.textOrderDate);
            textTotalAmount = itemView.findViewById(R.id.textTotalAmount);
            textOrderStatus = itemView.findViewById(R.id.textOrderStatus);
            textOrderItems = itemView.findViewById(R.id.textOrderItems);
        }
    }
}
