package cn.tfb.msshop.ttlibrary.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.support.v4.content.ContextCompat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * @author AJY
 * @date 2019/8/12
 * @description
 */
public class TTRecordButton extends View {

    private int centreSize;
    private int centreSelectedSize;
    private int ringNoneSize;
    private int ringSelectedSize;
    private int ringSelectedMaxSize;
    private int ringDstSize;
    private int ringDstMaxSize;

    private int centreNoneColor;
    private int centreSelectedColor;

    private int ringNoneColor;
    private int ringSelectedColor;
    private int ringSelectedMaxColor;

    private int ringDstNoneColor;
    private int ringDstSelectedColor;

    private Drawable centreDrawable;
    private int centreDrawableWidth;
    private int centreDrawableHeight;


    private Paint centrePaint;
    private Paint ringPaint;

    private int mRingColor;
    private int mRingDstColor;

    private float mRingSize;
    private float mRingDstSize;
    private float mCentreSize;

    public TTRecordButton(Context context) {
        this(context,null);
    }

    public TTRecordButton(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs,0);
    }

    public TTRecordButton(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs, R.styleable.TTRecordButton,defStyleAttr,0));
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public TTRecordButton(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView(context.obtainStyledAttributes(attrs, R.styleable.TTRecordButton,defStyleAttr,defStyleRes));
    }


    private void initView(TypedArray ta){
        centreDrawable = ta.getDrawable(R.styleable.TTRecordButton_tt_rb_centreDrawable);
        centreDrawableHeight = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_centreDrawableHeight,ScreenUtil.dip2px(18));
        centreDrawableWidth = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_centreDrawableWidth,ScreenUtil.dip2px(13));
        centreSize = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_centreSize,ScreenUtil.dip2px(58));
        centreSelectedSize = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_centreSelectedSize,ScreenUtil.dip2px(48));
        ringNoneSize = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_ringNoneSize,ScreenUtil.dip2px(70));
        ringSelectedSize = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_ringSelectorSize,ScreenUtil.dip2px(82));
        ringSelectedMaxSize = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_ringSelectorMaxSize,ScreenUtil.dip2px(92));
        ringDstSize = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_ringDstSize,ScreenUtil.dip2px(68));
        ringDstMaxSize = ta.getDimensionPixelSize(R.styleable.TTRecordButton_tt_rb_ringDstMaxSize,ScreenUtil.dip2px(72));
        centreNoneColor = ta.getColor(R.styleable.TTRecordButton_tt_rb_centreNoneColor,ContextCompat.getColor(getContext(),R.color.color_ff4066));
        centreSelectedColor = ta.getColor(R.styleable.TTRecordButton_tt_rb_centreSelectedColor,ContextCompat.getColor(getContext(),R.color.white));
        ringDstNoneColor = ta.getColor(R.styleable.TTRecordButton_tt_rb_ringNoneColor,ContextCompat.getColor(getContext(),R.color.white));
        ringSelectedColor = ta.getColor(R.styleable.TTRecordButton_tt_rb_ringSelectedColor,ContextCompat.getColor(getContext(),R.color.color_ff4066));
        ringSelectedMaxColor = ta.getColor(R.styleable.TTRecordButton_tt_rb_ringSelectedMaxColor,ContextCompat.getColor(getContext(),R.color.color_ff4066));
        ta.recycle();

        ringNoneColor=ringDstSelectedColor = Color.TRANSPARENT;

        mCentreSize = centreSize;
        mRingSize = ringNoneSize;
        mRingDstSize = ringNoneSize;

        mRingColor = ringNoneColor;
        mRingDstColor = ringDstNoneColor;

        centrePaint = new Paint();
        centrePaint.setAntiAlias(true);
        centrePaint.setColor(colorChange(0,centreNoneColor,centreSelectedColor));

        ringPaint = new Paint();
        ringPaint.setAntiAlias(true);
        ringPaint.setStyle(Paint.Style.FILL);


    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int width;
        if (widthMode == MeasureSpec.EXACTLY) {
            width = widthSize;
        } else {
            width = getPaddingLeft() +  ringSelectedMaxSize + getPaddingRight();
        }
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);
        int height;
        if (heightMode == MeasureSpec.EXACTLY) {
            height = heightSize;
        } else {
            height = getPaddingTop() +  ringSelectedMaxSize + getPaddingBottom();
        }
        setMeasuredDimension(width, height);

    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

//        int saveId =  canvas.saveLayer(0,0,getWidth(),getHeight(),ringPaint,Canvas.ALL_SAVE_FLAG);
        ringPaint.setColor(mRingColor);
        canvas.drawCircle(getWidth()/2,getHeight()/2,mRingSize/2,ringPaint);
        ringPaint.setXfermode( new PorterDuffXfermode(PorterDuff.Mode.SRC_OUT));
        ringPaint.setColor(mRingDstColor);
        canvas.drawCircle(getWidth()/2,getHeight()/2,mRingDstSize/2,ringPaint);
        ringPaint.setXfermode(null);
//        canvas.restoreToCount(saveId);
        canvas.drawCircle(getWidth()/2,getHeight()/2,mCentreSize/2,centrePaint);

        if (centreDrawable!=null){
            centreDrawable.setBounds((getWidth()-centreDrawableWidth)/2,(getHeight()-centreDrawableHeight)/2,(getWidth()+centreDrawableWidth)/2,(getHeight()+centreDrawableHeight)/2);
            centreDrawable.draw(canvas);
        }
    }

    private int colorChange(int progress,int fromColor,int toColor){
        int A,R,G,B;
        A = Color.alpha(fromColor)+(Color.alpha(toColor) - Color.alpha(fromColor)) * progress / 100;
        R = Color.red(fromColor) + (Color.red(toColor) - Color.red(fromColor)) * progress / 100;
        G = Color.green(fromColor) + (Color.green(toColor) - Color.green(fromColor)) * progress / 100;
        B = Color.blue(fromColor) + (Color.blue(toColor) - Color.blue(fromColor)) *  progress / 100;
        int cl = Color.argb(A,R, G, B);
        return cl;
    }


    boolean isStart;

    public void startAnim(){
        isStart = true;
        Log.e("recode","开始动画");
        if (startAnimator ==null)
            animRecordStart();
    }

    public void stopAnim(){
        isStart = false;
        Log.e("recode","停止动画");
        if (recordingAnim!=null) {
            recordingAnim.cancel();
            recordingAnim = null;
        }
        if (startAnimator!=null){
            startAnimator.cancel();
            startAnimator = null;
        }
    }

    ValueAnimator startAnimator;
    private void animRecordStart(){
        startAnimator = ValueAnimator.ofInt(0,100);
        startAnimator.setDuration(500);
        startAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                centrePaint.setColor(colorChange((int) animation.getAnimatedValue(),centreNoneColor,centreSelectedColor));
                mRingColor = colorChange((int) animation.getAnimatedValue(),ringNoneColor,ringSelectedColor);
                mRingDstColor = colorChange((int) animation.getAnimatedValue(),ringDstNoneColor,ringDstSelectedColor);
                mCentreSize = (float) (centreSize-(centreSize -centreSelectedSize)/100.0*(int)animation.getAnimatedValue());
                mRingSize = (float) (ringNoneSize+(ringSelectedSize -ringNoneSize)/100.0*(int)animation.getAnimatedValue());
                mRingDstSize = (float) (ringDstSize+(ringDstMaxSize-ringDstSize)/100.0*(int)animation.getAnimatedValue());
                postInvalidate();
            }
        });
        startAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                startAnimator = null;
                animRecording();
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                super.onAnimationCancel(animation);
                startAnimator = null;
//                animRecording();
                oldRingSize = mRingSize;
                oldRingDstSize = mRingDstSize;
                animRecordPause();
            }
        });
        startAnimator.start();
    }

    ValueAnimator recordingAnim;
    private void animRecording(){
        if (!isStart) return;
        recordingAnim = ValueAnimator.ofInt(0,100);
        recordingAnim.setRepeatMode(ValueAnimator.REVERSE);
        recordingAnim.setRepeatCount(ValueAnimator.INFINITE);
        recordingAnim.setDuration(500);
        recordingAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                mRingSize = (float) (ringSelectedSize +(ringSelectedMaxSize - ringSelectedSize)/100.0*(int)animation.getAnimatedValue());
                mRingDstSize = (float) (ringDstMaxSize-(ringDstMaxSize-ringDstSize)/100.0*(int)animation.getAnimatedValue());
                mRingColor = colorChange((int) animation.getAnimatedValue(),ringSelectedColor,ringSelectedMaxColor);
                postInvalidate();
            }
        });
        recordingAnim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationCancel(Animator animation) {
                super.onAnimationCancel(animation);
                recordingAnim = null;
                oldRingSize = mRingSize;
                oldRingDstSize = mRingDstSize;
                animRecordPause();
            }
        });
        recordingAnim.start();
    }

    private float oldRingSize;
    private float oldRingDstSize;

    private void animRecordPause(){
        ValueAnimator animator = ValueAnimator.ofInt(100,0);
        animator.setDuration(500);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                centrePaint.setColor(colorChange((int) animation.getAnimatedValue(),centreNoneColor,centreSelectedColor));
                mRingColor = colorChange((int) animation.getAnimatedValue(),ringNoneColor,ringSelectedColor);
                mRingDstColor = colorChange((int) animation.getAnimatedValue(),ringDstNoneColor,ringDstSelectedColor);
                mCentreSize = (float) (centreSize-(centreSize -centreSelectedSize)/100.0*(int)animation.getAnimatedValue());
                mRingSize = (float) (ringNoneSize+(oldRingSize -ringNoneSize)/100.0*(int)animation.getAnimatedValue());
                mRingDstSize = (float) (ringNoneSize+(oldRingDstSize-ringNoneSize)/100.0*(int)animation.getAnimatedValue());
                postInvalidate();
            }
        });
        animator.start();
    }

}
