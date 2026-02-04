package cn.tfb.msshop.ttlibrary.widget;
/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: BottomSheetLayout
 * Author: Victor
 * Date: 2020/1/3 13:46
 * Description:
 * -----------------------------------------------------------------
 */

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.Loger;

/**
 *
 */
public class SquareBottomSheetLayout extends FrameLayout {
    private String TAG = "SquareBottomSheetLayout";
    private ValueAnimator valueAnimator;
    private int collapsedHeight = 0;

    private float progress = 0f;
    private boolean startsCollapsed = true;

    private float scrollTranslationY = 0f;
    private float userTranslationY = 0f;

    private boolean isScrollingUp = false;

    private OnClickListener clickListener;

    private long animationDuration = 300;
    private LMRecyclerView mLMRecyclerView;

    private OnProgressListener progressListener = null;

    private TouchToDragListener touchToDragListener = new TouchToDragListener(true);

    public void setOnProgressListener (OnProgressListener listener) {
        progressListener = listener;
    }

    public boolean isExpended() {
        return progress == 1f;
    }

    public SquareBottomSheetLayout(Context context) {
        this(context,null);
    }

    public SquareBottomSheetLayout(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public SquareBottomSheetLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(attrs);
    }

    public void setOnClickListener(OnClickListener l) {
        clickListener = l;
    }

    @Override
    public void setTranslationY(float translationY) {
        userTranslationY = translationY;
        super.setTranslationY(scrollTranslationY + userTranslationY);
    }

    private void initView(AttributeSet attrs) {
        TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.SquareBottomSheetLayout);
        int collapsedHeight = a.getDimensionPixelSize(R.styleable.SquareBottomSheetLayout_squareCollapsedHeight, 0);

        setCollapsedHeight(collapsedHeight);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            setMinimumHeight(Math.max(getMinimumHeight(), collapsedHeight));
        }

        a.recycle();

        valueAnimator = ValueAnimator.ofFloat(0f, 1f);

        setOnTouchListener(touchToDragListener);

        if (getHeight() == 0) {
            addOnLayoutChangeListener(new OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    removeOnLayoutChangeListener(this);
                    animate(0f);
                }
            });
        } else {
            animate(0f);
        }


    }

    public void setCollapsedHeight(int height) {
        collapsedHeight = height;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            setMinimumHeight(Math.max(getMinimumHeight(), collapsedHeight));
        }
    }

    public void toggle() {
        if (valueAnimator.isRunning()) {
            valueAnimator.cancel();
        }
        long duration;
        if (progress > 0.5f) {
            duration = (long) (animationDuration * progress);
            valueAnimator = ValueAnimator.ofFloat(progress, 0f);
        } else {
            duration = (long) (animationDuration * (1 - progress));
            valueAnimator = ValueAnimator.ofFloat(progress, 1f);
        }

        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float progress = (float) animation.getAnimatedValue();
                animate(progress);
            }
        });

        valueAnimator.setDuration(duration);

        valueAnimator.start();
    }

    public void collapse() {
        if (valueAnimator.isRunning()) {
            valueAnimator.cancel();
        }
        valueAnimator = ValueAnimator.ofFloat(progress, 0f);

        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float progress = (float) animation.getAnimatedValue();
                animate(progress);
            }
        });

        valueAnimator.setDuration((long) (animationDuration * progress));

        valueAnimator.start();
    }

    public void expand() {
        if (valueAnimator.isRunning()) {
            valueAnimator.cancel();
        }
        valueAnimator = ValueAnimator.ofFloat(progress, 1f);

        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float progress = (float) animation.getAnimatedValue();
                animate(progress);
            }
        });

        valueAnimator.setDuration((long) (animationDuration * (1 - progress)));

        valueAnimator.start();
    }

    //1 is expanded, 0 is collapsed
    private void animate(float progress) {
        this.progress = progress;
        int height = getHeight();
        int distance = height - collapsedHeight;
        scrollTranslationY = distance * (1 - progress);
        super.setTranslationY(scrollTranslationY + userTranslationY);
        if (progressListener != null) {
            progressListener.onProgress(progress);
        }
    }

    private void animateScroll(float firstPos, float touchPos) {
        float distance = touchPos - firstPos;
        int height = getHeight();
        int totalDistance = height - collapsedHeight;
        float progress = this.progress;
        if (!startsCollapsed) {
            isScrollingUp = false;
            progress = Math.max(0f, 1 - distance / totalDistance);
        } else if (startsCollapsed) {
            isScrollingUp = true;
            progress = Math.min(1f, -distance / totalDistance);
        }
        progress = Math.max(0f, Math.min(1f, progress));
        animate(progress);
    }

    private void animateScrollEnd() {
        if (valueAnimator.isRunning()) {
            valueAnimator.cancel();
        }
        long duration;
        float progressLimit = isScrollingUp? 0.2f : 0.8f;

        if (progress > progressLimit) {
            duration = (long) (animationDuration * (1 - progress));
            valueAnimator = ValueAnimator.ofFloat(progress, 1f);
        } else {
            duration = (long) (animationDuration * progress);
            valueAnimator = ValueAnimator.ofFloat(progress, 0f);
        }

        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float progress = (float) animation.getAnimatedValue();
                animate(progress);
            }
        });

        valueAnimator.setDuration(duration);

        valueAnimator.start();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (ev != null) {
            return touchToDragListener.onTouch(this, ev);
        }
        return false;
    }

    private boolean performChildClick(float eventX, float eventY) {
        return performChildClick(eventX, eventY, this, 0);
    }

    private boolean performChildClick(float eventX, float eventY, ViewGroup viewGroup, int nest) {

        for (int i=0;i < viewGroup.getChildCount() - 1;i++) {
            View view = viewGroup.getChildAt(i);
            if (isViewAtLocation(eventX, eventY, view)) {
                if (view instanceof ViewGroup) {
                    boolean performChildClick = performChildClick(eventX - view.getLeft(),
                            eventY - view.getTop(), (ViewGroup) view, nest + 1);
                    if (performChildClick) {
                        return true;
                    }
                }
                if (view.performClick()) {
                    return true;
                }
            }
        }
        return performClick();
    }

    private boolean isViewAtLocation(float rawX, float rawY, View view) {
        if (view.getLeft() <= rawX && view.getRight() >= rawX) {
            if (view.getTop() <= rawY && view.getBottom() >= rawY) {
                return true;
            }
        }
        return false;
    }

    class TouchToDragListener implements OnTouchListener {
        private int CLICK_ACTION_THRESHOLD = 200;
        private float startX;
        private float startY;
        private float startTime;
        private boolean touchToDrag;

        public TouchToDragListener (boolean touchToDrag) {
            this.touchToDrag = touchToDrag;
        }

        @Override
        public boolean onTouch(View v, MotionEvent ev) {
            int action = ev.getAction();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    if (ev.getPointerCount() == 1) {
                        startX = ev.getRawX();
                        startY = ev.getRawY();
                        startTime = System.currentTimeMillis();
                        startsCollapsed = progress < 0.5;
                    }
                    break;
                case MotionEvent.ACTION_MOVE:
                    float y = ev.getRawY();
                    boolean scrollDown = (y - startY) > 0;

                    if (scrollDown) {
                        if (mLMRecyclerView != null) {
                            if (mLMRecyclerView.getChildCount() > 0) {
                                boolean rvScrollTop = mLMRecyclerView.canScrollVertically(-1);
                                if (rvScrollTop) {
                                    return false;
                                }
                            }
                        }
                    }

                    animateScroll(startY, y);

                    invalidate();
                    break;
                case MotionEvent.ACTION_UP:
                    float endX = ev.getRawX();
                    float endY = ev.getRawY();
                    if (isAClick(startX, endX, startY, endY, System.currentTimeMillis())) {
                        if (performChildClick(ev.getX(), ev.getY())) {
                            return false;
                        }
                        if (touchToDrag && clickListener != null) {
                            onClick();// WE HAVE A CLICK!!
                            return false;
                        }
                    }
                    animateScrollEnd();
                    break;
            }

            if (mLMRecyclerView != null) {
                if (mLMRecyclerView.getChildCount() == 0) {
                    return true;
                }
            }
            Loger.e(TAG,"onTouch()......progress = " + progress);
            return progress > 0f && progress < 1f;
        }

        private boolean isAClick(float startX, float endX, float startY, float endY, float endTime) {
            float differenceX = Math.abs(startX - endX);
            float differenceY = Math.abs(startY - endY);
            float differenceTime = Math.abs(startTime - endTime);
            return !(differenceX > CLICK_ACTION_THRESHOLD || differenceY > CLICK_ACTION_THRESHOLD || differenceTime > 400);
        }
    }

    private void onClick() {
        if (clickListener != null) {
            clickListener.onClick(this);
        }
    }

    public interface OnProgressListener {
        void onProgress(float progress);
    }

    public void setRecyclerView (LMRecyclerView recyclerView) {
        mLMRecyclerView = recyclerView;
    }
}
