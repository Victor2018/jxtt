package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.support.v7.widget.AppCompatTextView;
import android.util.AttributeSet;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/3/6
 * @description 可控制drawable图片大小的TextView
 */
public class ControlDrawableTextView extends AppCompatTextView {

    private int lw;
    private int lh;
    private int tw;
    private int th;
    private int rw;
    private int rh;
    private int bw;
    private int bh;

    public ControlDrawableTextView(Context context) {
        this(context,null);
    }

    public ControlDrawableTextView(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public ControlDrawableTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs, R.styleable.ControlDrawableTextView,defStyleAttr,0));
    }

    private void initView(TypedArray ta){
        lw = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_leftDrawWidth,0);
        lh = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_leftDrawHeight,0);
        tw = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_topDrawWidth,0);
        th = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_topDrawHeight,0);
        rw = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_rightDrawWidth,0);
        rh = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_rightDrawHeight,0);
        bw = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_bottomDrawWidth,0);
        bh = ta.getDimensionPixelSize(R.styleable.ControlDrawableTextView_bottomDrawHeight,0);
        ta.recycle();
        Drawable[] drawables = getCompoundDrawables();
        setCompoundDrawablesWithIntrinsicBounds(drawables[0],drawables[1],drawables[2],drawables[3]);
    }


    @Override
    public void setCompoundDrawablesWithIntrinsicBounds(Drawable left, Drawable top, Drawable right, Drawable bottom) {
        if (left != null) {
            left.setBounds(0, 0, lw==0?left.getIntrinsicWidth():lw, lh==0?left.getIntrinsicHeight():lh);
        }
        if (right != null) {
            right.setBounds(0, 0, rw==0?right.getIntrinsicWidth():rw, rh==0?right.getIntrinsicHeight():rh);
        }
        if (top != null) {
            top.setBounds(0, 0, tw==0?top.getIntrinsicWidth():tw, th==0?top.getIntrinsicHeight():th);
        }
        if (bottom != null) {
            bottom.setBounds(0, 0, bw==0?bottom.getIntrinsicWidth():bw, bh==0?bottom.getIntrinsicHeight():bh);
        }
        setCompoundDrawables(left, top, right, bottom);
    }
}
