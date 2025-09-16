package com.example.sampleapp;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.VH> {

    private final List<String> items;

    public MyAdapter(List<String> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ron, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        // Set your item text
        holder.textView.setText(items.get(position));

        // Set pivot for content same as CardView
        holder.contentContainer.setPivotX(holder.contentContainer.getWidth() / 2f);
        holder.contentContainer.setPivotY(holder.contentContainer.getHeight() / 2f);

        // Inverse rotation to cancel tilt
        holder.contentContainer.setRotation(-holder.cardView.getRotation());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class VH extends RecyclerView.ViewHolder {
        CardView cardView;
        FrameLayout contentContainer;
        TextView textView;

        public VH(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            contentContainer = itemView.findViewById(R.id.contentContainer);
            textView = itemView.findViewById(R.id.textView);
        }
    }

}
