package com.example.appdemo.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;
import com.example.appdemo.model.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private Context context;
    private List<Category> list;
    private OnItemClickListener listener;
    private int selectedPosition = -1;

    public interface OnItemClickListener {
        void onClick(Category category);
    }

    public CategoryAdapter(Context context, List<Category> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = list.get(position);

        holder.txtName.setText(category.name);

        // Map Icon string to drawable resource
        int iconResId = context.getResources().getIdentifier(category.icon, "drawable", context.getPackageName());
        if (iconResId != 0) {
            holder.imgIcon.setImageResource(iconResId);
        } else {
            holder.imgIcon.setImageResource(R.mipmap.ic_launcher); // Fallback
        }

        // Chọn item để highlight
        if (position == selectedPosition) {
            holder.iconContainer.setBackgroundResource(R.drawable.bg_button_primary);
        } else {
            holder.iconContainer.setBackgroundResource(R.drawable.bg_icon_circle);
        }

        holder.itemView.setOnClickListener(v -> {
            int previousPosition = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousPosition);
            notifyItemChanged(selectedPosition);

            if (listener != null) {
                listener.onClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtName;
        LinearLayout iconContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            txtName = itemView.findViewById(R.id.txtName);
            iconContainer = itemView.findViewById(R.id.iconContainer);
        }
    }
}
