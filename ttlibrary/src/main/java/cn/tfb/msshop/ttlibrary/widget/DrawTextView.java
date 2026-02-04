package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

public class DrawTextView extends TextView {

    private int drawHeight;
    private int drawWidth;
    private Drawable drawLeft,drawRight,drawTop,drawBottom;



    public DrawTextView(Context context) {
        this(context,null);
    }

    public DrawTextView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs,0);

    }

    public DrawTextView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs,R.styleable.DrawTextView,defStyleAttr,0));
    }


    private void initView(TypedArray ta){
        drawHeight =  ta.getDimensionPixelSize(R.styleable.DrawTextView_drawHeight,0);
        drawWidth =  ta.getDimensionPixelSize(R.styleable.DrawTextView_drawWidth,0);
        drawLeft = ta.getDrawable(R.styleable.DrawTextView_drawLeft);
        drawRight = ta.getDrawable(R.styleable.DrawTextView_drawRight);
        drawTop = ta.getDrawable(R.styleable.DrawTextView_drawTop);
        drawBottom = ta.getDrawable(R.styleable.DrawTextView_drawBottom);

        if(null != drawLeft){
            drawLeft.setBounds(0,0, drawWidth, drawHeight);
        }
        if(null != drawRight){
            drawRight.setBounds(0,0, drawWidth, drawHeight);
        }
        if(null != drawTop){
            drawTop.setBounds(0,0, drawWidth, drawHeight);
        }
        if(null != drawBottom){
            drawBottom.setBounds(0,0, drawWidth, drawHeight);
        }
        ta.recycle();
        setCompoundDrawablesWithIntrinsicBounds(drawLeft, drawTop, drawRight, drawBottom);
    }
}
