package com.example.sampleapp;

import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

public class CurvedLayoutManager extends RecyclerView.LayoutManager {

    private int verticalScrollOffset = 0;
    private int itemHeight = 0;
    private final int visibleCount = 4; // always show 3 items
    private int radius = 400; // semicircle radius

    @Override
    public RecyclerView.LayoutParams generateDefaultLayoutParams() {
        return new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }

    @Override
    public boolean canScrollVertically() {
        return true;
    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        if (getItemCount() == 0) return;

        detachAndScrapAttachedViews(recycler);

        if (itemHeight == 0) {
            View sample = recycler.getViewForPosition(0);
            addView(sample);
            measureChildWithMargins(sample, 0, 0);
            itemHeight = getDecoratedMeasuredHeight(sample);
            detachAndScrapView(sample, recycler);
        }

        layoutViews(recycler);
    }

    private void layoutViews(RecyclerView.Recycler recycler) {
        int centerX = getWidth() - 200; // FAB X position
        int centerY = getHeight() / 2;

        int startIndex = verticalScrollOffset / itemHeight;
        float offsetFraction = (verticalScrollOffset % itemHeight) / (float) itemHeight;

        int totalVisible = visibleCount + 1; // one extra for smooth entry

        for (int i = 0; i < totalVisible; i++) {
            int pos = startIndex + i;
            if (pos >= getItemCount()) break;

            View child = recycler.getViewForPosition(pos);
            addView(child);
            measureChildWithMargins(child, 0, 0);

            int w = getDecoratedMeasuredWidth(child);
            int h = getDecoratedMeasuredHeight(child);

            // Calculate position along the arc
            float fraction = i - offsetFraction;

            // Map fraction to semicircle angle (-90° to +90°)
            double angle = Math.PI / 2 * (fraction / (visibleCount - 1) * 2 - 1); // normalized

            // X/Y along semicircle
            int childCenterX = (int) (centerX - radius * Math.cos(angle));
            int childCenterY = (int) (centerY + radius * Math.sin(angle));

            layoutDecorated(child,
                    childCenterX - w / 2,
                    childCenterY - h / 2,
                    childCenterX + w / 2,
                    childCenterY + h / 2);

            // Scale & alpha
            float t = (float) Math.abs(angle) / (float)(Math.PI/2);
            float scale = 1f - t * 0.3f;
            float alpha = 1f - t * 0.5f;
            child.setScaleX(scale);
            child.setScaleY(scale);
            child.setAlpha(alpha);
        }
    }

    @Override
    public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
        verticalScrollOffset += dy;

        int maxOffset = Math.max(0, (getItemCount() - visibleCount) * itemHeight);
        if (verticalScrollOffset < 0) verticalScrollOffset = 0;
        if (verticalScrollOffset > maxOffset) verticalScrollOffset = maxOffset;

        detachAndScrapAttachedViews(recycler);
        layoutViews(recycler);
        return dy;
    }
}
