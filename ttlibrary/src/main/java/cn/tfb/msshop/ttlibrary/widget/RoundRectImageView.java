package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.util.AttributeSet;
import android.widget.ImageView;

import cn.tfb.msshop.ttlibrary.R;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: RoundRectImageView.java
 * Author: Victor
 * Date: 2019/8/23 11:24
 * Description:
 * -----------------------------------------------------------------
 */
public class RoundRectImageView extends ImageView {
    private static final int DEFAULT_CORNER_RADIUS = 10;
    private int mCornerRadius = DEFAULT_CORNER_RADIUS;
    private int color = 0;
    private Paint paint;

    public RoundRectImageView(Context context) {
        this(context,null);
    }

    public RoundRectImageView(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public RoundRectImageView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        paint  = new Paint();
        initAttr(context,attrs,defStyle);
    }

    private void initAttr(Context context, AttributeSet attrs,int defStyle) {
        if (attrs == null) {
            return;
        }
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.RoundRectImageView,defStyle,0);
        if (a == null) {
            return;
        }
        String ads = a.getString(R.styleable.RoundRectImageView_rriv_CornerRadius);
        String sd = a.getString(R.styleable.RoundRectImageView_rriv_shape_color);

        mCornerRadius = a.getDimensionPixelSize(R.styleable.RoundRectImageView_rriv_CornerRadius, DEFAULT_CORNER_RADIUS);
        color = a.getColor(R.styleable.RoundRectImageView_rriv_shape_color,0);
        a.recycle();
    }

    /**
     * 绘制圆角矩形图片
     * @author caizhiming
     */
    @Override
    protected void onDraw(Canvas canvas) {

        Drawable drawable = getDrawable();
        Drawable bg = getBackgroundDrawable();

        if (bg!=null){
            bg.setBounds(0,0,getWidth(),getBottom());
            bg.draw(canvas);
        }

        if (drawable != null) {
            Bitmap bitmap = drawableToBitmap(drawable);
            Bitmap b = getRoundBitmap(bitmap, mCornerRadius);
            final Rect rectSrc = new Rect(0, 0, b.getWidth(), b.getHeight());
            final Rect rectDest = new Rect(getPaddingLeft(),getPaddingTop(),getWidth()-getPaddingRight(),getHeight()-getPaddingBottom());
            paint.reset();
            canvas.drawBitmap(b, rectSrc, rectDest, paint);

        }else{
            super.onDraw(canvas);
        }
    }

    /**
     * Drawable转换成一个Bitmap
     *
     * @param drawable drawable对象
     * @return
     */
    public static final Bitmap drawableToBitmap(Drawable drawable) {
        Bitmap bitmap = Bitmap.createBitmap( drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(),
                drawable.getOpacity() != PixelFormat.OPAQUE ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    /**
     * 获取圆角矩形图片方法
     * @param bitmap
     * @param roundPx,一般设置成14
     * @return Bitmap
     * @author caizhiming
     */
    private Bitmap getRoundBitmap(Bitmap bitmap, int roundPx) {
        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(),
                bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final int color = 0xff424242;

        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        final RectF rectF = new RectF(rect);
        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        int x = bitmap.getWidth();

        canvas.drawRoundRect(rectF, roundPx, roundPx, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);
        return output;
    }


    private Drawable getBackgroundDrawable(){
        if (color == 0) return null;
        float[] outerRadii = {mCornerRadius, mCornerRadius, mCornerRadius, mCornerRadius, mCornerRadius, mCornerRadius, mCornerRadius, mCornerRadius};//外矩形 左上、右上、右下、左下 圆角半径
        RoundRectShape roundRectShape = new RoundRectShape(outerRadii, null, null); //无内矩形
        ShapeDrawable sd = new ShapeDrawable(roundRectShape);
        sd.getPaint().setAntiAlias(true);
        sd.getPaint().setStyle(Paint.Style.FILL);
        sd.getPaint().setColor(color);
        return sd;
    }

    public void setBorderColor (int colorRes) {
        color = colorRes;
    }

}
