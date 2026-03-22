package com.brewgo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.brewgo.R;
import com.brewgo.model.CartItem;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnRemoveClickListener { void onRemove(CartItem item); }
    public interface OnQuantityChangeListener { void onChange(CartItem item); }

    private final List<CartItem> items;
    private final OnRemoveClickListener onRemove;
    private final OnQuantityChangeListener onChange;

    public CartAdapter(List<CartItem> items, OnRemoveClickListener onRemove,
                       OnQuantityChangeListener onChange) {
        this.items    = items;
        this.onRemove = onRemove;
        this.onChange = onChange;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.tvName.setText(item.getProductName());
        holder.tvPrice.setText(String.format("LKR %.2f", item.getPrice()));
        holder.tvQty.setText(String.valueOf(item.getQuantity()));
        holder.tvSubtotal.setText(String.format("LKR %.2f", item.getPrice() * item.getQuantity()));

        // Load product image
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.ic_coffee_placeholder)
                    .error(R.drawable.ic_coffee_placeholder)
                    .centerCrop()
                    .into(holder.ivImage);
        } else {
            holder.ivImage.setImageResource(R.drawable.ic_coffee_placeholder);
        }

        holder.btnIncrease.setOnClickListener(v -> {
            item.setQuantity(item.getQuantity() + 1);
            notifyItemChanged(holder.getBindingAdapterPosition());
            onChange.onChange(item);
        });

        holder.btnDecrease.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                notifyItemChanged(holder.getBindingAdapterPosition());
                onChange.onChange(item);
            } else {
                onRemove.onRemove(item);
            }
        });

        holder.btnRemove.setOnClickListener(v -> onRemove.onRemove(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvQty, tvSubtotal;
        ImageButton btnIncrease, btnDecrease, btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage     = itemView.findViewById(R.id.ivCartItemImage);
            tvName      = itemView.findViewById(R.id.tvCartItemName);
            tvPrice     = itemView.findViewById(R.id.tvCartItemPrice);
            tvQty       = itemView.findViewById(R.id.tvCartItemQty);
            tvSubtotal  = itemView.findViewById(R.id.tvCartItemSubtotal);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnRemove   = itemView.findViewById(R.id.btnRemove);
        }
    }
}
