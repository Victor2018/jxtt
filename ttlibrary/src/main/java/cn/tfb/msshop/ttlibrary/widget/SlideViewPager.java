package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.view.MotionEvent;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/7/17
 * @description
 */
public class SlideViewPager extends ViewPager {

    private boolean enabledSlide;


    public SlideViewPager(Context context) {
        super(context);
        initView(context.obtainStyledAttributes(R.styleable.SlideViewPager));
    }

    public SlideViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        initView(context.obtainStyledAttributes(attrs,R.styleable.SlideViewPager));
    }


    private void initView(TypedArray ta){
        enabledSlide = ta.getBoolean(R.styleable.SlideViewPager_svp_enabledSlide,true);
        ta.recycle();
    }


    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (!enabledSlide) return false;
        return super.onInterceptTouchEvent(ev);
    }
}
