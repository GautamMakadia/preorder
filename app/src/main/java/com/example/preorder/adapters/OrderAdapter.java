package com.example.preorder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.schema.order.OrderItemResponse;
import com.example.preorder.schema.order.OrderResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    
    public interface OnOrderClickListener {
        void onOrderClick(OrderResponse order);
    }
    
    private Context context;
    private List<OrderResponse> orders;
    private OnOrderClickListener onOrderClickListener;
    
    public OrderAdapter(Context context, List<OrderResponse> orders) {
        this.context = context;
        this.orders = orders;
    }
    
    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.onOrderClickListener = listener;
    }
    
    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderResponse order = orders.get(position);
        
        // Set order ID
        holder.orderIdText.setText("Order #" + order.getId());
        
        // Set canteen name
        String canteenName = order.getCanteen() != null ? order.getCanteen().getName() : "Unknown Canteen";
        holder.canteenNameText.setText(canteenName);
        
        // Set order status
        holder.orderStatusText.setText(order.getStatus());
        
        // Set status color based on status
        setStatusColor(holder.orderStatusText, order.getStatus());
        
        // Set total price
        holder.totalPriceText.setText("₹" + order.getTotal());
        
        // Set item count
        holder.itemCountText.setText(order.getItemCount() + " items");
        
        // Build order items summary
        StringBuilder itemsSummary = new StringBuilder();
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (int i = 0; i < order.getOrderItems().size(); i++) {
                OrderItemResponse item = order.getOrderItems().get(i);
                if (i > 0) itemsSummary.append(", ");
                
                String itemName = item.getName();
                if (item.getSubItemType() != null && item.getSubItemType().getName() != null) {
                    itemName += " - " + item.getSubItemType().getName();
                }
                itemsSummary.append(item.getQuantity()).append("x ").append(itemName);
                
                // Limit to first 3 items to avoid too long text
                if (i >= 2 && order.getOrderItems().size() > 3) {
                    itemsSummary.append(" and ").append(order.getOrderItems().size() - 3).append(" more...");
                    break;
                }
            }
        } else {
            itemsSummary.append("No items available");
        }
        
        holder.orderItemsText.setText(itemsSummary.toString());
        
        // Set click listener for the order card
        holder.orderCard.setOnClickListener(v -> {
            if (onOrderClickListener != null) {
                onOrderClickListener.onOrderClick(order);
            }
        });
    }
    
    private void setStatusColor(TextView statusText, String status) {
        int colorRes;
        switch (status.toUpperCase()) {
            case "CREATED":
                colorRes = android.R.color.holo_orange_dark;
                break;
            case "PREPARING":
                colorRes = android.R.color.holo_blue_dark;
                break;
            case "COMPLETED":
                colorRes = android.R.color.holo_green_light;
                break;
            case "CANCELED":
                colorRes = android.R.color.holo_red_dark;
                break;
            default:
                colorRes = android.R.color.darker_gray;
                break;
        }
        statusText.setTextColor(context.getResources().getColor(colorRes));
    }
    
    @Override
    public int getItemCount() {
        return orders.size();
    }
    
    public void updateOrders(List<OrderResponse> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }
    
    static class OrderViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView orderCard;
        TextView orderIdText;
        TextView canteenNameText;
        TextView orderStatusText;
        TextView totalPriceText;
        TextView itemCountText;
        TextView orderItemsText;
        
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderCard = itemView.findViewById(R.id.orderCard);
            orderIdText = itemView.findViewById(R.id.orderIdText);
            canteenNameText = itemView.findViewById(R.id.canteenNameText);
            orderStatusText = itemView.findViewById(R.id.orderStatusText);
            totalPriceText = itemView.findViewById(R.id.totalPriceText);
            itemCountText = itemView.findViewById(R.id.itemCountText);
            orderItemsText = itemView.findViewById(R.id.orderItemsText);
        }
    }
}
