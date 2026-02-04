package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.util.AttributeSet;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/12/3
 * @description
 */
public class TopValueSeekBar extends android.support.v7.widget.AppCompatSeekBar {
    private float textSize;
    private int textColor;
    private int textStyle;
    private float valuePadding;
    private TextPaint mTextPaint;


    public TopValueSeekBar(Context context) {
        this(context,null);
    }

    public TopValueSeekBar(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public TopValueSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs,R.styleable.TopValueSeekBar,defStyleAttr,0));
    }

    private void initView(TypedArray ta){
        mTextPaint = new TextPaint();
        mTextPaint.setAntiAlias(true);//设置抗锯齿
        mTextPaint.setTextAlign(Paint.Align.LEFT);
        textSize = ta.getDimension(R.styleable.TopValueSeekBar_android_textSize,20);
        textColor = ta.getColor(R.styleable.TopValueSeekBar_android_textColor,0);
        textStyle = ta.getInt(R.styleable.TopValueSeekBar_android_textStyle,-1);
        valuePadding = ta.getDimension(R.styleable.TopValueSeekBar_tvs_value_padding,0);
        ta.recycle();

        setTypeface(textStyle);
        setTextColor(textColor);
        setTextSize(textSize);
    }


    public void setTypeface(int style) {
        Typeface tf;
        if (style > 0) {
            tf = Typeface.defaultFromStyle(style);
            int typefaceStyle = tf != null ? tf.getStyle() : 0;
            int need = style & ~typefaceStyle;
            mTextPaint.setFakeBoldText((need & Typeface.BOLD) != 0);
            mTextPaint.setTextSkewX((need & Typeface.ITALIC) != 0 ? -0.25f : 0);
        } else {
            mTextPaint.setFakeBoldText(false);
            mTextPaint.setTextSkewX(0);
        }
        invalidate();
    }

    public void setTextColor(int color){
        mTextPaint.setColor(color);
        invalidate();
    }

    public void setTextSize(float size){
        mTextPaint.setTextSize(size);
        invalidate();
    }


    @Override
    protected synchronized void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawValue(canvas);
    }

    private void drawValue(Canvas canvas){
        final int saveCount = canvas.save();
        canvas.translate(getPaddingLeft() - getThumbOffset(), getPaddingTop());
        float textW = mTextPaint.measureText(String.valueOf(getProgress()));
        int centerX = (int) ((getThumb().getBounds().left+getThumb().getBounds().right)/2 - textW/2);
        int startY = (int) (getThumb().getBounds().top - valuePadding);

        if (centerX < 0){
            centerX = 0;
        }

        if (centerX+textW>getWidth()){
            centerX = (int) (getWidth()-textW);
        }

        canvas.drawText(String.valueOf(getProgress()),centerX,startY,mTextPaint);
        canvas.restoreToCount(saveCount);
    }

    @Override
    protected synchronized void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        Drawable d = getProgressDrawable();
        int thumbHeight = getThumb() == null ? 0 : getThumb().getIntrinsicHeight();
        int dw = 0;
        int dh = 0;
        if (d != null) {
            dw = Math.max(24, Math.min(48, d.getIntrinsicWidth()));
            dh = Math.max(24, Math.min(48, d.getIntrinsicHeight()));
        }
        dh = Math.max(thumbHeight, dh);
        dh = (int) (dh +(Math.abs(mTextPaint.descent()) + Math.abs(mTextPaint.ascent())+valuePadding)*2);
        dw += getPaddingLeft() + getPaddingRight();
        dh += getPaddingTop() + getPaddingBottom();

        setMeasuredDimension(resolveSizeAndState(dw, widthMeasureSpec, 0),
                resolveSizeAndState(dh, heightMeasureSpec, 0));
    }
}
