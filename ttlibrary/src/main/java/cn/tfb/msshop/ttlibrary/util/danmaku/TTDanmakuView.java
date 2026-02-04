package cn.tfb.msshop.ttlibrary.util.danmaku;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;


import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTDanmakuInfo;

public class TTDanmakuView extends FrameLayout {

    private static final String TAG = "TTDanmakuView";
    private static final long DANMAKU_INTERVAL = 3000;

    private static final int WHAT_START = 0x05;
    private static final int WHAT_PAUST = 0x06;
    private static final int WHAT_ANIM_NEXT = 0x07;

    private List<View> cacheView = new ArrayList<>();
    private List<Animator> runningAnim = new ArrayList<>();

    private List<TTDanmakuInfo>  data = new ArrayList<>();

    private int width;


    private boolean isRunning = false;
    private boolean isPause = false;

    public TTDanmakuView(@NonNull Context context) {
        super(context);
    }

    public TTDanmakuView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public TTDanmakuView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    public void start(){
        width = getWidth();
        if (!isRunning){
            isRunning = true;
            handler.sendMessage(handler.obtainMessage(WHAT_START));
        }
    }

    public void pause(){
        if (isRunning){
            isRunning = false;
            isPause = true;
            for (Animator animator : runningAnim) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    animator.pause();
                }else{
                    animator.cancel();
                }
            }
            handler.removeCallbacksAndMessages(null);
        }
    }

    public void resume(){
        if (isPause){
            isPause = false;
            isRunning = true;
            for (Animator animator : runningAnim) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    animator.resume();
                }else{
                    animator.start();
                }
            }
            handler.sendMessageDelayed(handler.obtainMessage(WHAT_ANIM_NEXT),DANMAKU_INTERVAL);
        }
    }

    public void stop(){
            isRunning = false;
            isPause = false;
            for (Animator animator : runningAnim) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    animator.cancel();
                }else{
                    animator.cancel();
                    animator.cancel();
                }
            }
            handler.removeCallbacksAndMessages(null);
            clear();
    }

    public void addDanmuka(TTDanmakuInfo info){
        data.add(0,info);
        start();
    }


    public void setDanmukaList(List<TTDanmakuInfo> list){
        data = list;
    }

    private void startAnim(View view){
        measureChild(view,MeasureSpec.makeMeasureSpec(getWidth(),MeasureSpec.AT_MOST),MeasureSpec.makeMeasureSpec(getHeight(),MeasureSpec.AT_MOST));
        int viewWidth = view.getMeasuredWidth();
        ObjectAnimator animator = ObjectAnimator.ofFloat(view,"translationX",view.getTranslationX(),0-viewWidth);
        animator.setDuration(5*1000)
                .setInterpolator(new LinearInterpolator());
        animator.addListener(new MyAnimListener(this,view));
        runningAnim.add(animator);
        animator.start();
//        Log.e(TAG,"开始动画:"+animator);
    }

    private void animEnd(View view){
        removeView(view);
        view.setTranslationX(width);
        cacheView.add(view);
    }

    private void animNext(){
        if (data!=null && data.size()>0){
            View view = null;
            if (cacheView.size()>0){
                view = cacheView.get(0);
                cacheView.remove(0);
            }
            if (view == null){
                if (onDanmakuLoad == null){
                    isRunning = false;
                    isPause = false;
                    return;
                }

                view = onDanmakuLoad.onCreateView();
            }
            view = onDanmakuLoad.onBindView(view,data.get(0));
            data.remove(0);
            view.setTranslationX(width);
            addView(view);
            startAnim(view);
        }else{
            isRunning = false;
            isPause = false;
            handler.removeCallbacksAndMessages(null);
            if (onDanmakuLoad!=null)
                onDanmakuLoad.onShowDanmakuEnd();
        }
    }

    private void clear(){
        cacheView.clear();
        runningAnim.clear();
        data.clear();
        handler.removeCallbacksAndMessages(null);
        isRunning = false;
        isPause = false;
    }

    private OnDanmakuLoad<TTDanmakuInfo> onDanmakuLoad;

    public  void setOnDanmakuLoad(OnDanmakuLoad<TTDanmakuInfo> onDanmakuLoad) {
        this.onDanmakuLoad = onDanmakuLoad;
    }

    private Handler handler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(Message msg) {
            if (msg.what == WHAT_START){
                    animNext();
                    handler.sendMessageDelayed(handler.obtainMessage(WHAT_ANIM_NEXT),DANMAKU_INTERVAL);
                return true;
            }
            if (msg.what == WHAT_PAUST){

                return true;
            }
            if (msg.what == WHAT_ANIM_NEXT){
                handler.sendMessageDelayed(handler.obtainMessage(WHAT_ANIM_NEXT),DANMAKU_INTERVAL);
                animNext();
                return true;
            }


            return false;
        }
    });


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
        handler = null;
    }

    private class MyAnimListener implements Animator.AnimatorListener {
        WeakReference<View> weak;
        WeakReference<TTDanmakuView> danmakuWeak;
        public MyAnimListener(TTDanmakuView danmakuView,View view){
            weak = new WeakReference<>(view);
            danmakuWeak = new WeakReference<>(danmakuView);
        }


        @Override
        public void onAnimationStart(Animator animation) {

        }

        @Override
        public void onAnimationEnd(Animator animation) {
            if (weak != null && weak.get()!=null && danmakuWeak !=null && danmakuWeak.get()!=null){
                if (animation!=null) {
                    animation.removeListener(this);
//                    danmakuWeak.get().runningAnim.remove(animation);
                }
                danmakuWeak.get().animEnd(weak.get());
            }

        }

        @Override
        public void onAnimationCancel(Animator animation) {
            if (weak != null && weak.get()!=null && danmakuWeak !=null && danmakuWeak.get()!=null){
                if (animation!=null) {
                    animation.removeListener(this);
//                    danmakuWeak.get().runningAnim.remove(animation);
                }
                danmakuWeak.get().animEnd(weak.get());
            }

        }

        @Override
        public void onAnimationRepeat(Animator animation) {

        }
    }

    public interface OnDanmakuLoad<T>{
        View onCreateView();

        View onBindView(View view,T t);

        void onShowDanmakuEnd();
    }

}
