package com.example.sampleapp;

import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

public class CurvedLayoutManager extends RecyclerView.LayoutManager {

    private int verticalScrollOffset = 0;
    private int itemHeight = 0;
    private final int visibleCount = 4; // always show 3 items
    private int radius = 300; // semicircle radius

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

    private void layoutViews1(RecyclerView.Recycler recycler) {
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

/*            // X/Y along semicircle
            int childCenterX = (int) (centerX - radius * Math.cos(angle));
            int childCenterY = (int) (centerY + radius * Math.sin(angle));*/

            int radiusX = 200; // horizontal radius (wider than vertical)
            int radiusY = 500; // vertical radius (shorter than horizontal)

            int childCenterX = (int) (centerX - radiusX * Math.cos(angle));
            int childCenterY = (int) (centerY + radiusY * Math.sin(angle));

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

    private void layoutViews(RecyclerView.Recycler recycler) {
        int centerX = getWidth() - 200; // FAB X position
        int centerY = getHeight() / 2;

        int startIndex = verticalScrollOffset / itemHeight;
        float offsetFraction = (verticalScrollOffset % itemHeight) / (float) itemHeight;

        int totalVisible = visibleCount + 1; // one extra for smooth entry

        int radiusX = 200; // horizontal radius
        int radiusY = 500; // vertical radius
        int overlap = 40;  // fixed overlap between consecutive cards

        for (int i = 0; i < totalVisible; i++) {
            int pos = startIndex + i;
            if (pos >= getItemCount()) break;

            View child = recycler.getViewForPosition(pos);
            addView(child);
            measureChildWithMargins(child, 0, 0);

            int w = getDecoratedMeasuredWidth(child);
            int h = getDecoratedMeasuredHeight(child);

            // Smooth fractional position
            float fraction = i - offsetFraction;

            // Map fraction to semicircle angle (-90° to +90°)
            double angle = Math.PI / 2 * (fraction / (visibleCount - 1) * 2 - 1); // normalized

            // Elliptical X/Y along semicircle
            int childCenterX = (int) (centerX - radiusX * Math.cos(angle));
            int baseY = (int) (centerY + radiusY * Math.sin(angle));

            // Fixed overlap stack along Y-axis
            int childCenterY;
            if (i == 0) {
                childCenterY = baseY; // top card fully visible
            } else {
                // Overlap with previous card
                childCenterY = baseY - i * overlap;
            }

            layoutDecorated(child,
                    childCenterX - w / 2,
                    childCenterY - h / 2,
                    childCenterX + w / 2,
                    childCenterY + h / 2);

            // Scale & alpha for stack effect
            float t = Math.abs(fraction) / (visibleCount - 1);
            float scale = 1f - t * 0.3f;
            float alpha = 1f - t * 0.5f;

            child.setScaleX(scale);
            child.setScaleY(scale);
            child.setAlpha(alpha);
        }
    }







    @Override
    public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
        // Update scroll offset
        verticalScrollOffset += dy;

        // Clamp offset to valid range
        int maxOffset = (getItemCount() - 1) * itemHeight;
        if (verticalScrollOffset < 0) verticalScrollOffset = 0;
        if (verticalScrollOffset > maxOffset) verticalScrollOffset = maxOffset;

        // Relayout views with updated offset
        removeAllViews();
        layoutViews(recycler);

        return dy; // amount scrolled
    }

}
