package cn.tfb.msshop.ttlibrary.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.DensityUtil;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: GiftReceiveBezierView.java
 * Author: Victor
 * Date: 2019/11/14 14:02
 * Description:广场语音搜索沿着贝塞尔曲线移动的动画
 * -----------------------------------------------------------------
 */
public class VoiceSearchBezierView extends View implements ValueAnimator.AnimatorUpdateListener {
    private String TAG = "VoiceSearchBezierView";
    private int bezierAnimDuration = 500;

    protected Context mContext;
    private int mMeasureWidth;
    private int mWidthMode;
    private int mMeasureHeight;
    private int mHeightMode;

    protected Point startPosition;
    protected Point endPosition;


    public VoiceSearchBezierView(Context context) {
        this(context, null);
    }

    public VoiceSearchBezierView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VoiceSearchBezierView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mContext = context;
    }


    public void setStartPosition(Point startPosition) {
//        startPosition.y -= 10;
        this.startPosition = startPosition;
    }

    public void setEndPosition(Point endPosition) {
        this.endPosition = endPosition;
    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        mWidthMode = MeasureSpec.getMode(widthMeasureSpec);
        mHeightMode = MeasureSpec.getMode(heightMeasureSpec);
        mMeasureWidth = MeasureSpec.getSize(widthMeasureSpec);
        mMeasureHeight = MeasureSpec.getSize(heightMeasureSpec);
        if(mWidthMode == MeasureSpec.AT_MOST && mHeightMode == MeasureSpec.AT_MOST){
            setMeasuredDimension((int)mContext.getResources().getDimension(R.dimen.dp_50),(int)mContext.getResources().getDimension(R.dimen.dp_50));
        }else if(mWidthMode == MeasureSpec.AT_MOST){
            setMeasuredDimension((int)mContext.getResources().getDimension(R.dimen.dp_50),mMeasureHeight);
        }else if(mHeightMode == MeasureSpec.AT_MOST){
            setMeasuredDimension(mMeasureWidth,(int)mContext.getResources().getDimension(R.dimen.dp_50));
        }else{
            setMeasuredDimension(mMeasureWidth,mMeasureHeight);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawBitmap(BitmapFactory.decodeResource(getResources(), R.mipmap.gif_voice_search),new Matrix(),new Paint());
    }


    @SuppressLint("ObjectAnimatorBinding")
    public void startBeizerAnimation() {
        //随机生成X控制点
        if (startPosition == null || endPosition == null) return;

        int randX = 200;
        int pointX = (int) (DensityUtil.dip2px(mContext,randX));
        int pointY = (int) (startPosition.y - DensityUtil.dip2px(mContext,mContext.getResources().getDimension(R.dimen.dp_60)));
        Point controllPoint = new Point(pointX, pointY);
        BezierEvaluator bezierEvaluator = new BezierEvaluator(controllPoint);
        ValueAnimator anim = ValueAnimator.ofObject(bezierEvaluator, startPosition, endPosition);
        anim.addUpdateListener(this);
        anim.setDuration(bezierAnimDuration);
        if (adapter!=null){
            anim.addListener(adapter);
        }else {
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    ViewGroup viewGroup = (ViewGroup) getParent();
                    viewGroup.removeView(VoiceSearchBezierView.this);
                }
            });
        }
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.start();

    }


    private AnimatorListenerAdapter adapter;
    public void setAnimListener(AnimatorListenerAdapter animListener){
        this.adapter = animListener;
    }

    @Override
    public void onAnimationUpdate(ValueAnimator animation) {
        Point point = (Point) animation.getAnimatedValue();
        setX(point.x);
        setY(point.y);

        //getAnimatedFraction()就是mBezierEvalutor估值器对象中evaluate方法t即时间因子,
        // 从0~1变化,所以爱心透明度应该是从1~0变化正好到了顶部，t变为1，透明度变为0，即爱心消失
//        setAlpha(1 - animation.getAnimatedFraction());
        invalidate();
    }


    public class BezierEvaluator implements TypeEvaluator<Point> {

        private Point controllPoint;

        public BezierEvaluator(Point controllPoint) {
            this.controllPoint = controllPoint;
        }

        @Override
        public Point evaluate(float t, Point startValue, Point endValue) {
            int x = (int) ((1 - t) * (1 - t) * startValue.x + 2 * t * (1 - t) * controllPoint.x + t * t * endValue.x);
            int y = (int) ((1 - t) * (1 - t) * startValue.y + 2 * t * (1 - t) * controllPoint.y + t * t * endValue.y);
            return new Point(x, y);
        }
    }

}
