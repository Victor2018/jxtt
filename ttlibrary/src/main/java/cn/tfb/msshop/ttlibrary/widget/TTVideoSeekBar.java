package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.SeekBar;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/8/27
 * @description
 */
public class TTVideoSeekBar extends SeekBar {

    public static final int STATUS_SEEKING = 0x01;
    public static final int STATUS_NONE = 0x00;

    public float scale;

    public Drawable pickProgressDrawable;
    public int pickHeight;
    public int baseHeight;

    public Drawable baseDrawable;
    public Drawable baseThumb;
    public int maxHeight;
    public int baseMaxHeight;

    public int mMaxHeight;

    private OnSeekBarChangeListener listener;

    private boolean enable;
    private int status;

    public TTVideoSeekBar(Context context) {
        this(context,null);
    }

    public TTVideoSeekBar(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public TTVideoSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs,R.styleable.TTVideoSeekBar));

    }

    private void initView(TypedArray ta) {
        pickProgressDrawable = ta.getDrawable(R.styleable.TTVideoSeekBar_ttSeek_pick_progressDrawable);
        pickHeight = ta.getDimensionPixelSize(R.styleable.TTVideoSeekBar_ttSeek_pick_height,30);
        baseThumb = ta.getDrawable(R.styleable.TTVideoSeekBar_android_thumb);
        baseHeight = ta.getDimensionPixelSize(R.styleable.TTVideoSeekBar_android_layout_height,0);
        baseMaxHeight = ta.getDimensionPixelSize(R.styleable.TTVideoSeekBar_android_maxHeight,0);
        maxHeight = ta.getDimensionPixelSize(R.styleable.TTVideoSeekBar_ttSeek_pick_maxHeight,0);
        ta.recycle();
        baseDrawable = getProgressDrawable();
        change(false);
        status = STATUS_NONE;
    }


    private void initScale(){
        scale = (getWidth()-getPaddingLeft()-getPaddingRight())/getMax();
    }


    public void setOnSeekBarChangeListener(OnSeekBarChangeListener l) {
        listener = l;
    }


    float downX;
    int oldProgress;

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!enable) return false;
        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN){
            status = STATUS_SEEKING;
            Log.e("ttvideoSeekBar","down");
            removeCallbacks(runnable);
            if (listener!=null)
                listener.onStartTrackingTouch(this);
            change(true);
            initScale();
            downX = event.getX();
            oldProgress = getProgress();
            setPressed(true);
            requestLayout();
            invalidate();
        }else if(action == MotionEvent.ACTION_MOVE){
            Log.e("ttvideoSeekBar","move");
            float moveX = downX - event.getX();
            int pro = (int) (oldProgress - (moveX/scale));
            if (pro>getMax()) pro = getMax();
            if (pro<0) pro = 0;
            setProgress(pro,true);
            if (listener!=null)
                listener.onProgressChanged(this,pro,true);
        }else if(action == MotionEvent.ACTION_UP){
            Log.e("ttvideoSeekBar","up");
            setPressed(false);
            close();
        }else if(action == MotionEvent.ACTION_CANCEL){
            setPressed(false);
            close();
        }
        return true;
    }

    @Override
    public synchronized void setProgress(int progress) {
        if (status != STATUS_SEEKING)
        super.setProgress(progress);
    }

    @Override
    public void setProgress(int progress, boolean internal) {
        if (internal)
        super.setProgress(progress);
    }

    public void setEnable(boolean enable){
        this.enable = enable;
    }

    private void close(){
        status = STATUS_NONE;
        if (listener!=null)
            listener.onStopTrackingTouch(this);
        postDelayed(runnable,2000);
    }

    private Runnable runnable = new Runnable() {
        @Override
        public void run() {
            change(false);
        }
    };

    private void change(boolean open) {
        mMaxHeight = open?maxHeight:baseMaxHeight;
       ViewGroup.LayoutParams lp =  getLayoutParams();
       if (lp!=null) {
           if (baseHeight == 0) baseHeight = lp.height;
           lp.height = open ? pickHeight : baseHeight;
           setLayoutParams(lp);
       }
       setProgressDrawable(open?pickProgressDrawable:baseDrawable);
       setThumb(open?baseThumb:null);
    }

    @Override
    protected synchronized void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        Drawable d = getProgressDrawable();

        int thumbHeight = getThumb() == null ? 0 : getThumb().getIntrinsicHeight();
        int dw = 0;
        int dh = 0;
        if (d != null) {
            dw = Math.max(0, Math.min(mMaxHeight, d.getIntrinsicWidth()));
            dh = Math.max(0, Math.min(mMaxHeight, d.getIntrinsicHeight()));
            dh = Math.max(thumbHeight, dh);
        }
        dw += getPaddingLeft() + getPaddingRight();
        dh += getPaddingTop() + getPaddingBottom();

        setMeasuredDimension(resolveSizeAndState(dw, widthMeasureSpec, 0),
                dh);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(runnable);
    }
}
