package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

import cn.tfb.msshop.ttlibrary.util.DensityUtil;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: PullLinearLayout.java
 * Author: Victor
 * Date: 2019/9/1 11:25
 * Description:
 * -----------------------------------------------------------------
 */
public class PullLinearLayout extends LinearLayout {
    private Context mContext;
    private int mHeaderOffsetTop = 0;
    private int mHeaderOffsetBottom = 0;
    private float mStratY;

    private OnPullRefreshListener mListener;

    public PullLinearLayout(Context context) {
        this(context,null);
    }

    public PullLinearLayout(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public PullLinearLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init (Context context) {
        mContext = context;
        mHeaderOffsetTop = DensityUtil.dip2px(mContext, 100);
        mHeaderOffsetBottom = DensityUtil.dip2px(mContext, 100);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int sizeWidth = MeasureSpec.getSize(widthMeasureSpec);
        int sizeHeight = MeasureSpec.getSize(heightMeasureSpec);
        measureChildren(widthMeasureSpec, heightMeasureSpec);
        setMeasuredDimension(sizeWidth, sizeHeight);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int count = getChildCount();
        if (count < 2) {
            throw new RuntimeException("should have 2 child views almost!");
        }
        int headHeight = 0;
        for (int i = 0; i < count; i++) {
            View childView = getChildAt(i);

            if (i == 0) {
                headHeight = childView.getMeasuredHeight();
                childView.layout(0, -mHeaderOffsetTop, childView.getMeasuredWidth(), headHeight - mHeaderOffsetTop);
            } else if (i == 1) {
                childView.layout(0, headHeight - mHeaderOffsetTop - mHeaderOffsetBottom, childView.getMeasuredWidth(), headHeight - mHeaderOffsetTop - mHeaderOffsetBottom + childView.getMeasuredHeight());
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mStratY = event.getY();
                return true;
            case MotionEvent.ACTION_MOVE:
                float mCurrentY = event.getY();
                if (mCurrentY - mStratY < 0) {
                    return true;
                }
                if ((mCurrentY - mStratY) / 4 > mHeaderOffsetTop) {

                } else {
                    getChildAt(0).setTranslationY((mCurrentY - mStratY) / 4);
                    getChildAt(1).setTranslationY((mCurrentY - mStratY) / 2);
                    if (mListener != null) {
                        mListener.onMoveY((mCurrentY - mStratY) / 2);
                    }
                }
                return true;
            case MotionEvent.ACTION_UP:
                getChildAt(0).animate().translationY(0);
                getChildAt(1).animate().translationY(0);
                if (mListener != null) {
                    mListener.onMoveEnd();
                }
                return true;
            default:
                break;
        }
        return super.onTouchEvent(event);
    }

    public void setmListener(OnPullRefreshListener mListener) {
        this.mListener = mListener;
    }

    interface OnPullRefreshListener {
        void onMoveY(float distance);

        void onMoveEnd();
    }
}
