package com.example.sampleapp;

import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

public class ArcLayoutManager extends RecyclerView.LayoutManager {

    private final int radius = 400; // arc radius
    private final int visibleCount = 3; // always show 3
    private int offset = 0; // which item is at top of arc

    @Override
    public RecyclerView.LayoutParams generateDefaultLayoutParams() {
        return new RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.WRAP_CONTENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
        );
    }

    @Override
    public boolean canScrollVertically() {
        return true;
    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        detachAndScrapAttachedViews(recycler);

        int itemCount = getItemCount();
        if (itemCount == 0) return;

        int centerX = getWidth() - 200;  // near right side
        int centerY = getHeight() / 2;

        double angleStep = Math.PI / (visibleCount + 1); // spread evenly

        for (int i = 0; i < visibleCount && (offset + i) < itemCount; i++) {
            int position = (offset + i) % itemCount;
            View view = recycler.getViewForPosition(position);
            addView(view);
            measureChildWithMargins(view, 0, 0);

            int childWidth = getDecoratedMeasuredWidth(view);
            int childHeight = getDecoratedMeasuredHeight(view);

            double angle = angleStep * (i + 1);
            int x = (int) (centerX - radius * Math.cos(angle));
            int y = (int) (centerY - radius * Math.sin(angle));

            layoutDecorated(view, x, y, x + childWidth, y + childHeight);

            float scale = (i == 1) ? 1.2f : 0.8f; // middle one bigger
            view.setScaleX(scale);
            view.setScaleY(scale);
        }
    }

    @Override
    public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
        if (dy > 30) { // scroll down
            if (offset < getItemCount() - 1) {
                offset++;
                requestLayout();
            }
        } else if (dy < -30) { // scroll up
            if (offset > 0) {
                offset--;
                requestLayout();
            }
        }
        return dy;
    }
}
