package cn.tfb.msshop.ttlibrary.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;

import com.scwang.smartrefresh.layout.util.DesignUtil;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.DensityUtil;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.square.BitmapUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: GiftReceiveBezierView.java
 * Author: Victor
 * Date: 2019/11/14 14:02
 * Description:礼包领取用户头像沿着贝塞尔曲线移动的动画
 * -----------------------------------------------------------------
 */
public class AvatarBezierView extends View implements ValueAnimator.AnimatorUpdateListener {
    private String TAG = "AvatarBezierView";
    private int bezierAnimDuration = 5000;

    protected Context mContext;
    private int mMeasureWidth;
    private int mWidthMode;
    private int mMeasureHeight;
    private int mHeightMode;

    protected Point startPosition;
    protected Point endPosition;
    private Bitmap mBitmap;
    private float animatedFraction = 1.0f;


    public AvatarBezierView(Context context) {
        this(context, null);
    }

    public AvatarBezierView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AvatarBezierView(Context context, AttributeSet attrs, int defStyleAttr) {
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

        if (mBitmap != null) {
//            canvas.drawBitmap(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_square_gift),new Matrix(),new Paint());

            //缩小动画
            int src_w = mBitmap.getWidth();
            int src_h = mBitmap.getHeight();
            float scale_w = mContext.getResources().getDimension(R.dimen.dp_50) * animatedFraction / src_w;
            float scale_h = mContext.getResources().getDimension(R.dimen.dp_50) * animatedFraction / src_h;
            Matrix matrix = new Matrix();
            matrix.postScale(scale_w, scale_h);

            canvas.drawBitmap(mBitmap,matrix,new Paint());
        }
    }


    @SuppressLint("ObjectAnimatorBinding")
    public void startBeizerAnimation() {
        //随机生成X控制点
        if (startPosition == null || endPosition == null) return;

        int randX = 20;
        int pointX = (int) (DensityUtil.dip2px(mContext,randX));
        int pointY = (int) (startPosition.y - DensityUtil.dip2px(mContext,mContext.getResources().getDimension(R.dimen.dp_60)));
        Point controllPoint = new Point(pointX, pointY);
        BezierEvaluator bezierEvaluator = new BezierEvaluator(controllPoint);
        ValueAnimator anim = ValueAnimator.ofObject(bezierEvaluator, startPosition, endPosition);
        anim.addUpdateListener(this);
        anim.setDuration(bezierAnimDuration);
        anim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                ViewGroup viewGroup = (ViewGroup) getParent();
                viewGroup.removeView(AvatarBezierView.this);
            }
        });
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.start();

    }

    @Override
    public void onAnimationUpdate(ValueAnimator animation) {
        Point point = (Point) animation.getAnimatedValue();
        setX(point.x);
        setY(point.y);

        //getAnimatedFraction()就是mBezierEvalutor估值器对象中evaluate方法t即时间因子,
        // 从0~1变化,所以爱心透明度应该是从1~0变化正好到了顶部，t变为1，透明度变为0，即爱心消失
        setAlpha(1 - animation.getAnimatedFraction());

        /*AnimatorSet animatorSetsuofang = new AnimatorSet();//组合动画
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(this, "scaleX", 1f, 1 - animation.getAnimatedFraction());
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(this, "scaleY", 1f, 1 - animation.getAnimatedFraction());

        animatorSetsuofang.setDuration(10);
        animatorSetsuofang.setInterpolator(new DecelerateInterpolator());
        animatorSetsuofang.play(scaleX).with(scaleY);//两个动画同时开始
        animatorSetsuofang.start();*/


        if (animation.getAnimatedFraction() < 0.3f) {
            animatedFraction = 1 - animation.getAnimatedFraction();
        }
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

    public void setBitmap (Bitmap bitmap) {
        int width = (int) mContext.getResources().getDimension(R.dimen.dp_50);
        int height = (int) mContext.getResources().getDimension(R.dimen.dp_50);
        Bitmap bm = imageScale(bitmap, width,height);

        mBitmap = BitmapUtils.circleBitmap(bm);
    }

    /**
     * 调整图片大小
     *
     * @param bitmap
     *            源
     * @param dst_w
     *            输出宽度
     * @param dst_h
     *            输出高度
     * @return
     */
    public static Bitmap imageScale(Bitmap bitmap, int dst_w, int dst_h) {
        int src_w = bitmap.getWidth();
        int src_h = bitmap.getHeight();
        float scale_w = ((float) dst_w) / src_w;
        float scale_h = ((float) dst_h) / src_h;
        Matrix matrix = new Matrix();
        matrix.postScale(scale_w, scale_h);
        Bitmap dstbmp = Bitmap.createBitmap(bitmap, 0, 0, src_w, src_h, matrix,
                true);
        return dstbmp;
    }


    public Bitmap scaleCircleImage (Bitmap bitmap, int dst_w, int dst_h) {
        int src_w = bitmap.getWidth();
        int src_h = bitmap.getHeight();
        float scale_w = ((float) dst_w) / src_w;
        float scale_h = ((float) dst_h) / src_h;
        Matrix matrix = new Matrix();
        matrix.postScale(scale_w, scale_h);

        //获取Bitmap的宽度
        //以Bitmap的宽度值作为新的bitmap的宽高值。
        Bitmap dstbmp  = Bitmap.createBitmap(bitmap, 0, 0, src_w, src_h, matrix, true);
        //以此bitmap为基准，创建一个画布
        Canvas canvas = new Canvas(dstbmp);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        //在画布上画一个圆
        canvas.drawCircle(scale_w / 2, scale_w / 2, scale_w / 2, paint);

        //设置图片相交情况下的处理方式
        //setXfermode：设置当绘制的图像出现相交情况时候的处理方式的,它包含的常用模式有：
        //PorterDuff.Mode.SRC_IN 取两层图像交集部分,只显示上层图像
        //PorterDuff.Mode.DST_IN 取两层图像交集部分,只显示下层图像
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        //在画布上绘制bitmap
        canvas.drawBitmap(bitmap, 0, 0, paint);

        return dstbmp;
    }
}
