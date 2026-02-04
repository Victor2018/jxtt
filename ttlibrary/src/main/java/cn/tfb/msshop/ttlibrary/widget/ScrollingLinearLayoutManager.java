package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.graphics.PointF;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.LinearSmoothScroller;
import android.support.v7.widget.RecyclerView;
import android.view.View;

import cn.tfb.msshop.ttlibrary.util.Loger;

public class ScrollingLinearLayoutManager extends LinearLayoutManager {
    private String TAG = "ScrollingLinearLayoutManager";
    private int duration;
    private int maxDuration = 50 * 1000;
    private SmoothScroller mSmoothScroller;

    public ScrollingLinearLayoutManager(Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
//        this.duration = duration;
    }

    @Override
    public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state,
                                       int position) {
        try {
            View firstVisibleChild = recyclerView.getChildAt(0);
            if (firstVisibleChild == null) {
                Loger.e(TAG,"smoothScrollToPosition()......firstVisibleChild == null");
               return;
            }
            int itemHeight = firstVisibleChild.getHeight();
            int currentPosition = recyclerView.getChildLayoutPosition(firstVisibleChild);
            int distanceInPixels = Math.abs((currentPosition - position) * itemHeight);
            if (distanceInPixels == 0) {
                distanceInPixels = (int) Math.abs(firstVisibleChild.getY());
            }
            if (recyclerView.getAdapter() != null) {
                duration = recyclerView.getAdapter().getItemCount() * 1000;
                if (duration > maxDuration) {
                    duration = maxDuration;
                }
            }
            if (mSmoothScroller == null) {
                mSmoothScroller = new SmoothScroller(recyclerView.getContext(), distanceInPixels, duration);
            }
            mSmoothScroller.setTargetPosition(position);
            startSmoothScroll(mSmoothScroller);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private class SmoothScroller extends LinearSmoothScroller {
        private final float distanceInPixels;
        private final float duration;

        public SmoothScroller(Context context, int distanceInPixels, int duration) {
            super(context);
            this.distanceInPixels = distanceInPixels;
            this.duration = duration;
        }

        @Override
        public PointF computeScrollVectorForPosition(int targetPosition) {
            return ScrollingLinearLayoutManager.this
                    .computeScrollVectorForPosition(targetPosition);
        }

        @Override
        protected int calculateTimeForScrolling(int dx) {
            float proportion = (float) dx / distanceInPixels;
            return (int) (duration * proportion);
        }
    }

    public int getDuration () {
        return duration;
    }
}
