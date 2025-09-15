package com.example.preorder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.schema.canteen.CanteenResponse;

import java.util.List;

public class CanteenAdapter extends RecyclerView.Adapter<CanteenAdapter.CanteenViewHolder> {

    private Context context;
    private List<CanteenResponse> canteenList;
    private OnCanteenClickListener listener;

    public interface OnCanteenClickListener {
        void onCanteenClick(CanteenResponse canteen);
    }

    public CanteenAdapter(Context context, List<CanteenResponse> canteenList) {
        this.context = context;
        this.canteenList = canteenList;
    }

    public void setOnCanteenClickListener(OnCanteenClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CanteenViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_canteen, parent, false);
        return new CanteenViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CanteenViewHolder holder, int position) {
        CanteenResponse canteen = canteenList.get(position);
        holder.canteenName.setText(canteen.getName());
        
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCanteenClick(canteen);
            }
        });
    }

    @Override
    public int getItemCount() {
        return canteenList.size();
    }

    public static class CanteenViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView canteenName;

        public CanteenViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            canteenName = itemView.findViewById(R.id.canteenName);
        }
    }
}
