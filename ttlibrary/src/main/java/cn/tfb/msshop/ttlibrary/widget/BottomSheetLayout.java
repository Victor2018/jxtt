package cn.tfb.msshop.ttlibrary.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ScrollView;

import cn.tfb.msshop.ttlibrary.R;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: BottomSheetLayout.java
 * Author: Victor
 * Date: 2019/3/19 10:20
 * Description:底部菜单
 * -----------------------------------------------------------------
 */
public class BottomSheetLayout extends FrameLayout {
    private String TAG = "BottomSheetLayout";
    private ValueAnimator valueAnimator;
    private int collapsedHeight;
    private float progress;
    private boolean startsCollapsed = true;
    private float scrollTranslationY;
    private float userTranslationY;
    private boolean isScrollingUp;
    private OnClickListener clickListener;
    private long animationDuration = 300;
    private ScrollView mScrollView;

    private BottomSheetLayout.OnProgressListener progressListener;
    private BottomSheetLayout.TouchToDragListener touchToDragListener = new BottomSheetLayout.TouchToDragListener(true);

    public interface OnProgressListener {
        void onProgress(float var1);
    }

    public BottomSheetLayout(@NonNull Context context) {
        this(context,null);
    }

    public BottomSheetLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs,0);
    }

    public BottomSheetLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(attrs);
    }

    private final void initView(AttributeSet attrs) {
        TypedArray a = this.getContext().obtainStyledAttributes(attrs, R.styleable.BottomSheetLayout);
        this.collapsedHeight = a.getDimensionPixelSize(R.styleable.BottomSheetLayout_collapsedHeight, 0);
        if (Build.VERSION.SDK_INT >= 16) {
            this.setMinimumHeight(Math.max(this.getMinimumHeight(), this.collapsedHeight));
        }

        a.recycle();
        ValueAnimator var10001 = ValueAnimator.ofFloat(new float[]{0.0F, 1.0F});
        this.valueAnimator = var10001;
        this.setOnTouchListener((OnTouchListener)this.touchToDragListener);
        if (this.getHeight() == 0) {
            this.addOnLayoutChangeListener((OnLayoutChangeListener)(new OnLayoutChangeListener() {
                public void onLayoutChange(View view, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {
                    BottomSheetLayout.this.removeOnLayoutChangeListener((OnLayoutChangeListener)this);
                    BottomSheetLayout.this.animate(0.0F);
                }
            }));
        } else {
            this.animate(0.0F);
        }

        mScrollView = findViewById(R.id.scrollView);
    }

    public final long getAnimationDuration() {
        return this.animationDuration;
    }

    public final void setAnimationDuration(long var1) {
        this.animationDuration = var1;
    }

    public void setOnClickListener(@Nullable OnClickListener l) {
        this.clickListener = l;
    }

    public final void setOnProgressListener(@Nullable BottomSheetLayout.OnProgressListener l) {
        this.progressListener = l;
    }

    public final boolean isExpended() {
        return this.progress == 1.0F;
    }

    public void setTranslationY(float translationY) {
        this.userTranslationY = translationY;
        super.setTranslationY(this.scrollTranslationY + this.userTranslationY);
    }

    public final void toggle() {
        ValueAnimator var10000 = this.valueAnimator;
        if (this.valueAnimator == null) {
            Log.e(TAG,"valueAnimator == null");
            return;
        }

        if (var10000.isRunning()) {
            var10000 = this.valueAnimator;
            var10000.cancel();
        }

        long duration = 0L;
        ValueAnimator var10001;
        if (this.progress > 0.5F) {
            duration = (long)((float)this.animationDuration * this.progress);
            var10001 = ValueAnimator.ofFloat(new float[]{this.progress, 0.0F});
        } else {
            duration = (long)((float)this.animationDuration * ((float)1 - this.progress));
            var10001 = ValueAnimator.ofFloat(new float[]{this.progress, 1.0F});
        }

        this.valueAnimator = var10001;
        var10000 = this.valueAnimator;

        var10000.addUpdateListener((ValueAnimator.AnimatorUpdateListener)(new ValueAnimator.AnimatorUpdateListener() {
            public final void onAnimationUpdate(ValueAnimator animation) {
                Object var10000 = animation.getAnimatedValue();
                if (var10000 == null) {
                    Log.e(TAG,"null cannot be cast to non-null type kotlin.Float");
                } else {
                    float progress = (Float)var10000;
                    BottomSheetLayout.this.animate(progress);
                }
            }
        }));
        var10000 = this.valueAnimator;

        var10000.setDuration(duration);
        var10000 = this.valueAnimator;
        var10000.start();
    }

    public final void collapse() {
        ValueAnimator var10000 = this.valueAnimator;
        if (this.valueAnimator == null) {
            Log.e(TAG,"valueAnimator == null");
            return;
        }

        if (var10000.isRunning()) {
            var10000 = this.valueAnimator;
            var10000.cancel();
        }

        ValueAnimator var10001 = ValueAnimator.ofFloat(new float[]{this.progress, 0.0F});
        this.valueAnimator = var10001;
        var10000 = this.valueAnimator;

        var10000.addUpdateListener((ValueAnimator.AnimatorUpdateListener)(new ValueAnimator.AnimatorUpdateListener() {
            public final void onAnimationUpdate(ValueAnimator animation) {
                Object var10000 = animation.getAnimatedValue();
                if (var10000 == null) {
                    Log.e(TAG,"null cannot be cast to non-null type kotlin.Float");
                } else {
                    float progress = (Float)var10000;
                    BottomSheetLayout.this.animate(progress);
                }
            }
        }));
        var10000 = this.valueAnimator;
        var10000.setDuration((long)((float)this.animationDuration * this.progress));
        var10000 = this.valueAnimator;
        var10000.start();
    }

    public final void expand() {
        ValueAnimator var10000 = this.valueAnimator;
        if (this.valueAnimator == null) {
            Log.e(TAG,"valueAnimator == null");
            return;
        }

        if (var10000.isRunning()) {
            var10000 = this.valueAnimator;
            var10000.cancel();
        }

        ValueAnimator var10001 = ValueAnimator.ofFloat(new float[]{this.progress, 1.0F});
        this.valueAnimator = var10001;
        var10000 = this.valueAnimator;

        var10000.addUpdateListener((ValueAnimator.AnimatorUpdateListener)(new ValueAnimator.AnimatorUpdateListener() {
            public final void onAnimationUpdate(ValueAnimator animation) {
                Object var10000 = animation.getAnimatedValue();
                if (var10000 == null) {
                    Log.e(TAG,"null cannot be cast to non-null type kotlin.Float");
                    return;
                } else {
                    float progress = (Float)var10000;
                    BottomSheetLayout.this.animate(progress);
                }
            }
        }));
        var10000 = this.valueAnimator;
        var10000.setDuration((long)((float)this.animationDuration * ((float)1 - this.progress)));
        var10000 = this.valueAnimator;
        var10000.start();
    }

    private final void animate(float progress) {
        this.progress = progress;
        int height = this.getHeight();
        int distance = height - this.collapsedHeight;
        this.scrollTranslationY = (float)distance * (1 - progress) * -1.0f;
        super.setTranslationY(this.scrollTranslationY + this.userTranslationY);
        BottomSheetLayout.OnProgressListener var10000 = this.progressListener;
        if (this.progressListener != null) {
            var10000.onProgress(progress);
        }

    }

    private final void animateScroll(float firstPos, float touchPos) {
        float distance = touchPos - firstPos;
        int height = this.getHeight();
        int totalDistance = height - this.collapsedHeight;
        float progress = this.progress;
        if (!this.startsCollapsed) {
            this.isScrollingUp = false;
            progress = Math.max(0.0F, (float)1 - distance / (float)totalDistance);
        } else if (this.startsCollapsed) {
            this.isScrollingUp = true;
            progress = Math.min(1.0F, -distance / (float)totalDistance);
        }

        progress = Math.max(0.0F, Math.min(1.0F, progress));
        this.animate(progress);
    }

    private final void animateScrollEnd() {
        ValueAnimator var10000 = this.valueAnimator;
        if (this.valueAnimator == null) {
            Log.e(TAG,"valueAnimator == null");
            return;
        }

        if (var10000.isRunning()) {
            var10000 = this.valueAnimator;
            var10000.cancel();
        }

        long duration = 0L;
        float progressLimit = this.isScrollingUp ? 0.2F : 0.8F;
        ValueAnimator var10001;
        if (this.progress > progressLimit) {
            duration = (long)((float)this.animationDuration * ((float)1 - this.progress));
            var10001 = ValueAnimator.ofFloat(new float[]{this.progress, 1.0F});
        } else {
            duration = (long)((float)this.animationDuration * this.progress);
            var10001 = ValueAnimator.ofFloat(new float[]{this.progress, 0.0F});
        }

        this.valueAnimator = var10001;
        var10000 = this.valueAnimator;

        var10000.addUpdateListener((ValueAnimator.AnimatorUpdateListener)(new ValueAnimator.AnimatorUpdateListener() {
            public final void onAnimationUpdate(ValueAnimator animation) {
                Object var10000 = animation.getAnimatedValue();
                if (var10000 == null) {
                    Log.e(TAG,"null cannot be cast to non-null type kotlin.Float");
                } else {
                    float progress = (Float)var10000;
                    BottomSheetLayout.this.animate(progress);
                }
            }
        }));
        var10000 = this.valueAnimator;

        var10000.setDuration(duration);
        var10000 = this.valueAnimator;
        var10000.start();
    }

    public boolean onInterceptTouchEvent(@Nullable MotionEvent ev) {
        return ev != null ? this.touchToDragListener.onTouch((View)this, ev) : false;
    }

    private boolean performChildClick(float eventX, float eventY) {
        return this.performChildClick(eventX, eventY, (ViewGroup)this, 0);
    }

    private boolean performChildClick(float eventX, float eventY, ViewGroup viewGroup, int nest) {
        int i = viewGroup.getChildCount() - 1;

        for(boolean var6 = false; i >= 0; --i) {
            View view = viewGroup.getChildAt(i);
            if (view != null) {
                if (isViewAtLocation(eventX, eventY, view)) {
                    if (view instanceof ViewGroup) {
                        boolean performChildClick = this.performChildClick(eventX - (float)((ViewGroup)view).getLeft(), eventY - (float)((ViewGroup)view).getTop(), (ViewGroup)view, nest + 1);
                        if (performChildClick) {
                            return true;
                        }
                    }

                    if (view.performClick()) {
                        return true;
                    }
                }
            }
        }

        return this.performClick();
    }

    private boolean isViewAtLocation(float rawX, float rawY, View view) {
        return (float)view.getLeft() <= rawX && (float)view.getRight() >= rawX && (float)view.getTop() <= rawY && (float)view.getBottom() >= rawY;
    }

    private final void onClick() {
        OnClickListener var10000 = this.clickListener;
        if (this.clickListener != null) {
            var10000.onClick((View)this);
        }

    }

    private final class TouchToDragListener implements OnTouchListener {
        private final int CLICK_ACTION_THRESHOLD;
        private float startX;
        private float startY;
        private double startTime;
        private final boolean touchToDrag;

        public boolean onTouch(View v, MotionEvent ev) {
            int action = ev.getAction();
            float endX;
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    if (ev.getPointerCount() == 1) {
                        this.startX = ev.getRawX();
                        this.startY = ev.getRawY();
                        this.startTime = (double) System.currentTimeMillis();
                        BottomSheetLayout.this.startsCollapsed = (double) BottomSheetLayout.this.progress < 0.5D;
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    endX = ev.getRawX();
                    float endY = ev.getRawY();
                    if (this.isAClick(this.startX, endX, this.startY, endY, System.currentTimeMillis())) {
                        if (BottomSheetLayout.this.performChildClick(ev.getX(), ev.getY())) {
                            return true;
                        }

                        if (this.touchToDrag && BottomSheetLayout.this.clickListener != null) {
                            BottomSheetLayout.this.onClick();
                            return true;
                        }
                    }

                    BottomSheetLayout.this.animateScrollEnd();
                    break;
                case  MotionEvent.ACTION_MOVE:
                    endX = ev.getRawY();
                    BottomSheetLayout.this.animateScroll(this.startY, endX);
                    BottomSheetLayout.this.invalidate();
            }

            return true;
        }

        private final boolean isAClick(float startX, float endX, float startY, float endY, long endTime) {
            float differenceX = Math.abs(startX - endX);
            float differenceY = Math.abs(startY - endY);
            double differenceTime = Math.abs(this.startTime - (double)endTime);
            return differenceX <= (float)this.CLICK_ACTION_THRESHOLD && differenceY <= (float)this.CLICK_ACTION_THRESHOLD && differenceTime <= (double)400;
        }

        public TouchToDragListener(boolean touchToDrag) {
            this.touchToDrag = touchToDrag;
            this.CLICK_ACTION_THRESHOLD = 200;
        }
    }


}
