package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * 装载语音评论的RecyclerView
 * @author AJY
 * @date 2019/5/14
 * @description
 */
public class VoiceRecyclerView extends RecyclerView {
    public VoiceRecyclerView(Context context) {
        super(context);
    }

    public VoiceRecyclerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public VoiceRecyclerView(Context context, @Nullable AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (onInterceptTouchListener !=null) onInterceptTouchListener.onTouch(this,ev);
        return super.dispatchTouchEvent(ev);
    }

    private OnInterceptTouchListener onInterceptTouchListener;

    public void setOnInterceptTouchListener(OnInterceptTouchListener onInterceptTouchListener) {
        this.onInterceptTouchListener = onInterceptTouchListener;
    }

    public interface OnInterceptTouchListener{
        void onTouch(View v, MotionEvent event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        return super.onTouchEvent(e);
    }
}
