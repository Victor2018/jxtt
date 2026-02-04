package cn.tfb.msshop.ttlibrary.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import cn.tfb.msshop.ttlibrary.R;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: ExpandLayout.java
 * Author: Victor
 * Date: 2019/4/8 15:20
 * Description:
 * -----------------------------------------------------------------
 */
public class UMExpandLayout extends RelativeLayout {
    private OnCollapseListener mOnCollapseListener;
    public UMExpandLayout(Context context) {
        this(context, null);
    }

    public UMExpandLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public UMExpandLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        initView();
    }

    private View layoutView;
    private int viewHeight;
    private boolean isExpand;
    private long animationDuration;

    private void initView() {
        layoutView = this;
        isExpand = true;
        animationDuration = 100;
        setViewDimensions();
    }

    /**
     * @param isExpand 初始状态是否折叠
     */
    public void initExpand(boolean isExpand) {
        this.isExpand = isExpand;
        if (!isExpand) {
            animateToggle();
        }
        expand();
    }

    /**
     * 设置动画时间
     *
     * @param animationDuration 动画时间
     */
    public void setAnimationDuration(long animationDuration) {
        this.animationDuration = animationDuration;
    }

    /**
     * 获取 subView 的总高度
     * View.post() 的 runnable 对象中的方法会在 View 的 measure、layout 等事件后触发
     */
    private void setViewDimensions() {
        layoutView.post(new Runnable() {
            @Override
            public void run() {
                if (viewHeight <= 0) {
                    viewHeight = layoutView.getMeasuredHeight();
                }
            }
        });
    }

    public static void setViewHeight(View view, int height) {
        final ViewGroup.LayoutParams params = view.getLayoutParams();
        params.height = height;
        view.requestLayout();
    }

    /**
     * 切换动画实现
     */
    private void animateToggle() {
//        ValueAnimator heightAnimation = isExpand ? ValueAnimator.ofFloat(0f, viewHeight) : ValueAnimator.ofFloat(viewHeight, 0f);
        ValueAnimator heightAnimation = isExpand ? ValueAnimator.ofFloat(viewHeight, getResources().getDimension(R.dimen.dp_55)):
                ValueAnimator.ofFloat(getResources().getDimension(R.dimen.dp_55), viewHeight);
        heightAnimation.setDuration(animationDuration / 2);
        heightAnimation.setStartDelay(animationDuration / 2);

        heightAnimation.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float val = (float) animation.getAnimatedValue();
                setViewHeight(layoutView, (int) val);
            }
        });

        heightAnimation.start();
    }

    public boolean isExpand() {
        return isExpand;
    }

    /**
     * 折叠view
     */
    public void collapse() {
        isExpand = false;
        animateToggle();
    }

    /**
     * 展开view
     */
    public void expand() {
        isExpand = true;
        animateToggle();
    }

    public void toggleExpand() {
        if (mOnCollapseListener != null) {
            mOnCollapseListener.OnCollapse(!isExpand);
        }
        if (isExpand) {
            collapse();
        } else {
            expand();
        }
    }

    public void setOnCollapseListener (OnCollapseListener listener) {
        mOnCollapseListener = listener;
    }

    public interface OnCollapseListener {
        void OnCollapse (boolean isCollapse);
    }
}
