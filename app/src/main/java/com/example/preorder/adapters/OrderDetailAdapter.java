package com.example.preorder.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.schema.order.OrderItemResponse;

import java.util.ArrayList;
import java.util.List;

public class OrderDetailAdapter extends RecyclerView.Adapter<OrderDetailAdapter.OrderDetailViewHolder> {
    
    private List<OrderItemResponse> orderItems = new ArrayList<>();
    
    public void setOrderItems(List<OrderItemResponse> orderItems) {
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public OrderDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_detail, parent, false);
        return new OrderDetailViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull OrderDetailViewHolder holder, int position) {
        OrderItemResponse orderItem = orderItems.get(position);
        holder.bind(orderItem);
    }
    
    @Override
    public int getItemCount() {
        return orderItems.size();
    }
    
    static class OrderDetailViewHolder extends RecyclerView.ViewHolder {
        private TextView itemNameText;
        private TextView itemQuantityText;
        private TextView itemPriceText;
        
        public OrderDetailViewHolder(@NonNull View itemView) {
            super(itemView);
            itemNameText = itemView.findViewById(R.id.itemNameText);
            itemQuantityText = itemView.findViewById(R.id.itemQuantityText);
            itemPriceText = itemView.findViewById(R.id.itemPriceText);
        }
        
        public void bind(OrderItemResponse orderItem) {
            itemNameText.setText(orderItem.getName() != null ? orderItem.getName() : "Unknown Item");
            itemQuantityText.setText("x" + orderItem.getQuantity());
            
            // Calculate total price for this item (quantity * unit price)
            double totalPrice = orderItem.getQuantity() * orderItem.getPrice();
            itemPriceText.setText("₹" + String.format("%.0f", totalPrice));
        }
    }
}
