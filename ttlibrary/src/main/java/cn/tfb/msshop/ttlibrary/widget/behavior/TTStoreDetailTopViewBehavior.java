package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.ViewCompat;
import android.support.v7.widget.RecyclerView;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedConstraintLayout;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedLinearLayout;


public class TTStoreDetailTopViewBehavior<V extends View>  extends CoordinatorLayout.Behavior<V> {

    public static final int STATE_DRAGGING = 1;
    public static final int STATE_CUSTOM = 2;
    public static final int STATE_EXPANDED = 3;
    public static final int STATE_COLLAPSED = 4;

    private boolean autoPeek = true;

    private int viewHeight;
    private WeakReference<View> viewWeak;

    private int status = STATE_COLLAPSED;

    private int parentHeight;

    private int nowTop;
    private int peekHeight;
    private int middlePeekHeight;

    private int maxOffsetHeight;
    private int middleOffsetHeight;
    private int minOffsetHeight;

    private int nowScrollViewID = View.NO_ID;

    private boolean animing;


    public TTStoreDetailTopViewBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean onLayoutChild(@NonNull CoordinatorLayout parent, @NonNull View child, int layoutDirection) {
        Log.e("tag","重新布局");
        parentHeight = parent.getHeight();
        parent.onLayoutChild(child,layoutDirection);
        viewHeight = child.getHeight();
        if (autoPeek) peekHeight = viewHeight;
        maxOffsetHeight = parent.getHeight() - peekHeight;
        if (autoPeek) middlePeekHeight = 300;
        middleOffsetHeight = middlePeekHeight;

//        if (animing){
//            ViewCompat.offsetTopAndBottom(child,nowTop);
//        }else if (status == STATE_COLLAPSED){
//            ViewCompat.offsetTopAndBottom(child,maxOffsetHeight);
//        }else if (status == STATE_EXPANDED){
//            ViewCompat.offsetTopAndBottom(child, minOffsetHeight);
//        }else if (status == STATE_CUSTOM){
            ViewCompat.offsetTopAndBottom(child,nowTop);
//        }

        viewWeak = new WeakReference<>(child);
        return true;
    }

    @Override
    public boolean onStartNestedScroll(@NonNull CoordinatorLayout coordinatorLayout, @NonNull View child, @NonNull View directTargetChild, @NonNull View target, int axes, int type) {
        return axes == ViewCompat.SCROLL_AXIS_VERTICAL;
    }

    @Override
    public void onNestedScrollAccepted(@NonNull CoordinatorLayout coordinatorLayout, @NonNull View child, @NonNull View directTargetChild, @NonNull View target, int axes, int type) {
        nowScrollViewID = target.getId();
    }

    @Override
    public void onNestedPreScroll(@NonNull CoordinatorLayout coordinatorLayout, @NonNull V child, @NonNull View target, int dx, int dy, @NonNull int[] consumed, int type) {
        if (nowScrollViewID != target.getId() || animing){
            super.onNestedPreScroll(coordinatorLayout, child, target, dx, dy, consumed, type);
            if (target instanceof RecyclerView)
                ((RecyclerView) target).stopScroll();
            if (target instanceof NestedLinearLayout)
                ((NestedLinearLayout) target).stopScroll();
            if (target instanceof NestedConstraintLayout)
                ((NestedConstraintLayout) target).stopScroll();
            return;
        }

        if (target.getId() == nowScrollViewID && type == ViewCompat.TYPE_NON_TOUCH && child.getTop() >= middleOffsetHeight && child.getBottom()<= maxOffsetHeight) {
            super.onNestedPreScroll(coordinatorLayout, child, target, dx, dy, consumed, type);
            if (target instanceof RecyclerView)
                ((RecyclerView) target).stopScroll();
            if (target instanceof NestedLinearLayout)
                ((NestedLinearLayout) target).stopScroll();
            if (target instanceof NestedConstraintLayout)
                ((NestedConstraintLayout) target).stopScroll();
            return;
        }

        if (dy<0 && target.canScrollVertically(-1)){
            return;
        }


        //滑动的是vip卡片遮罩，先处理vip 卡片滑动
        VIPCardBehavior vipBehavior = getVipShadeBehavior(coordinatorLayout);
        if (target.getId() == R.id.ndll_layout3 && vipBehavior != null){
            if (dy>0){
                int t = vipBehavior.getOffsetTop();
                int t1 = t-dy;
                if (t1<0){
                    consumed[1] = t;
                    vipBehavior.setOffsetTop(0);
                    dy = dy-consumed[1];
                }else{
                    vipBehavior.setOffsetTop(t1);
                    consumed[1] = dy;
                    dy = dy-consumed[1];
                }
            }else{
                int t = vipBehavior.getOffsetTop();
                int t1 = t-dy;
                int maxOffset = vipBehavior.getMaxOffset();
                if (t1>maxOffset){
                    vipBehavior.setOffsetTop(maxOffset);
                    consumed[1] = t-maxOffset;
                    dy = dy-consumed[1];
                }else{
                    vipBehavior.setOffsetTop(t1);
                    consumed[1] = dy;
                    dy = dy-consumed[1];
                }
            }
            if (dy == 0) return;
        }


        //如果滑动是卡片布局下方的布局，先收起卡片，再处理其他滑动
        if ((target.getId() == R.id.ndll_layout4 || target.getId() == R.id.rv_dynamic) && vipBehavior !=null){
            if (dy>0){
                int t = vipBehavior.getOffsetTop();
                int t1 = t-dy;
                if (t1<0){
                    consumed[1] = t;
                    vipBehavior.setOffsetTop(0);
                    dy = dy-consumed[1];
                }else{
                    vipBehavior.setOffsetTop(t1);
                    consumed[1] = dy;
                    dy = dy-consumed[1];
                }
            }
            if (dy == 0) return;
        }


        int b = child.getTop() -dy;
        int b1 = child.getTop();

        if (status == STATE_COLLAPSED) {
            if (b > maxOffsetHeight) {
                int offset = (b1 - maxOffsetHeight);
                consumed[1] = consumed[1] + offset;
                ViewCompat.offsetTopAndBottom(child, -offset);
                status = STATE_COLLAPSED;
                nowScrollViewID = View.NO_ID;
                if (onScrollListener!=null) onScrollListener.onStateChange(status);
            } else if (b < middleOffsetHeight) {
                int offset = (b1 - middleOffsetHeight);
                consumed[1] = consumed[1] + offset;
                ViewCompat.offsetTopAndBottom(child, -offset);
                status = STATE_EXPANDED;
                nowScrollViewID = View.NO_ID;
                if (onScrollListener!=null) onScrollListener.onStateChange(status);
            } else {
                int offset = dy;
                consumed[1] =  consumed[1] + offset;
                ViewCompat.offsetTopAndBottom(child, -offset);
            }
        }else if (status == STATE_EXPANDED){
            if (dy>0){
                status = STATE_CUSTOM;
                View view = coordinatorLayout.findViewById(R.id.rv_dynamic);
                if (view!=null){
                    int d = view.getTop()-dy;
                    if (d<0){
                        int offset = view.getTop();
                        consumed[1] =  consumed[1] + offset;
                        ViewCompat.offsetTopAndBottom(child, offset);
                        return;
                    }
                }
                consumed[1] = consumed[1] +  dy;
                ViewCompat.offsetTopAndBottom(child, -dy);
                if (onScrollListener!=null) onScrollListener.onStateChange(status);
            }else{
                if (b< middleOffsetHeight){
                    int offset = (b1 - middleOffsetHeight);
                    consumed[1] = consumed[1] + offset;
                    ViewCompat.offsetTopAndBottom(child, -offset);
                }else if (b>maxOffsetHeight) {
                    int offset = (b1 - maxOffsetHeight);
                    consumed[1] = consumed[1] + offset ;
                    ViewCompat.offsetTopAndBottom(child, -offset);
                }else{
                    consumed[1] = consumed[1] +  dy;
                    ViewCompat.offsetTopAndBottom(child, -dy);
                }
            }
        }else if (status == STATE_CUSTOM){
            View view = coordinatorLayout.findViewById(R.id.rv_dynamic);
            if (view!=null){
                int d = view.getTop()-dy;
                if (d<0){
                    int offset = view.getTop();
                    consumed[1] = consumed[1] + offset ;
                    ViewCompat.offsetTopAndBottom(child, -offset);
                    return;
                }
            }
            if (b> middleOffsetHeight){
                int offset = (b1 - middleOffsetHeight);
                consumed[1] = consumed[1] + offset ;
                ViewCompat.offsetTopAndBottom(child, -offset);
                status = STATE_EXPANDED;
                nowScrollViewID = View.NO_ID;
                if (onScrollListener!=null) onScrollListener.onStateChange(status);
            }else{
                consumed[1] = consumed[1] +  dy;
                ViewCompat.offsetTopAndBottom(child, -dy);
            }
        }
        nowTop = child.getTop();
        callListener();
    }

    @Override
    public void onStopNestedScroll(@NonNull CoordinatorLayout coordinatorLayout, @NonNull View child, @NonNull View target, int type) {
        if (animing)  return;
        if (status == STATE_EXPANDED){
         if (child.getTop()>(middleOffsetHeight +40)){
             //自动滑动到底部
             animView(child.getTop(),maxOffsetHeight);
         }else{
             //滑动到中间
             animView(child.getTop(), middleOffsetHeight);
         }
        }else if (status == STATE_COLLAPSED){
            if (child.getTop()<(maxOffsetHeight-40)){
                //滑动到中间
                animView(child.getTop(), middleOffsetHeight);
            }else{
                //滑动到底部
                animView(child.getTop(),maxOffsetHeight);
            }
        }
    }

    @Override
    public boolean onNestedPreFling(@NonNull CoordinatorLayout coordinatorLayout, @NonNull V child, @NonNull View target, float velocityX, float velocityY) {
        return super.onNestedPreFling(coordinatorLayout, child, target, velocityX, velocityY);
    }

    private void animView(int fromValue, int toValue){

        if (fromValue == toValue){
            nowTop = toValue;
            callListener();
            if (toValue == middleOffsetHeight){
                status = STATE_EXPANDED;
                if (onScrollListener!=null) onScrollListener.onStateChange(status);
            }else if (toValue == middleOffsetHeight){
                status = STATE_COLLAPSED;
                if (onScrollListener!=null) onScrollListener.onStateChange(status);
            }
            return;
        }
        nowScrollViewID = View.NO_ID;
        ValueAnimator animator = ValueAnimator.ofInt(fromValue,toValue);
        animator.addUpdateListener(updateListener);
        animator.addListener(animListener);
        long d = Math.abs(fromValue - toValue)/100 * 40;
        animator.setDuration(d<40?40:d);
        animator.start();
    }

    private ValueAnimator.AnimatorUpdateListener updateListener = new ValueAnimator.AnimatorUpdateListener() {
        @Override
        public void onAnimationUpdate(ValueAnimator animation) {
            if (viewWeak!=null && viewWeak.get()!=null){
                int d = (Integer) animation.getAnimatedValue()-viewWeak.get().getTop();
                if (d!=0) {
                    ViewCompat.offsetTopAndBottom(viewWeak.get(), d);
                    nowTop = viewWeak.get().getTop();
                    callListener();
                }
            }
        }
    };

    private AnimatorListenerAdapter animListener = new AnimatorListenerAdapter() {
        @Override
        public void onAnimationStart(Animator animation) {
            super.onAnimationStart(animation);
            animing = true;
        }

        @Override
        public void onAnimationEnd(Animator animation) {
            super.onAnimationEnd(animation);
            animing = false;
            if (viewWeak!=null && viewWeak.get()!=null){
                if (viewWeak.get().getTop() == middleOffsetHeight) {
                    status = STATE_EXPANDED;
                    if (onScrollListener!=null) onScrollListener.onStateChange(status);
                }else if (viewWeak.get().getTop() == maxOffsetHeight){
                    status = STATE_COLLAPSED;
                    if (onScrollListener!=null) onScrollListener.onStateChange(status);
                }
            }
        }
    };

    private void callListener(){
        if (onScrollListener!=null)
            onScrollListener.onScrolling(parentHeight - nowTop-peekHeight);
    }

    public void setPeekHeight(int height){
        autoPeek = false;
        if (peekHeight == height) return;

        peekHeight = height;
        if (parentHeight!=0){
            maxOffsetHeight = Math.max(0,parentHeight - peekHeight);
        }
        if (this.viewWeak != null && status == STATE_COLLAPSED) {
            View view = this.viewWeak.get();
            if (view != null) {
                view.requestLayout();
            }
        }
    }

    public void setMiddlePeekHeight(int height){
        if (middlePeekHeight == height) return;
        middlePeekHeight = height;
        if (parentHeight!=0){
            middleOffsetHeight = Math.min(minOffsetHeight,middlePeekHeight);
        }
        if (this.viewWeak != null && status == STATE_EXPANDED) {
            View view = this.viewWeak.get();
            if (view != null) {
                view.requestLayout();
            }
        }
    }

    public void setMinOffset(int height){
        if (minOffsetHeight == height) return;
        minOffsetHeight = height;
        if (this.viewWeak != null && status == STATE_CUSTOM) {
            View view = this.viewWeak.get();
            if (view != null) {
                view.requestLayout();
            }
        }
    }

    private VIPCardBehavior getVipShadeBehavior(CoordinatorLayout parent){
        View view = parent.findViewById(R.id.ndll_layout3);
        if (view !=null) {
            if (view.getVisibility() == View.GONE){
                return null;
            }else{
                return VIPCardBehavior.from(view);
            }
        }
        return null;
    }

    public static <V extends View> TTStoreDetailTopViewBehavior<V> from(V view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof CoordinatorLayout.LayoutParams)) {
            return null;
        } else {
            CoordinatorLayout.Behavior behavior = ((CoordinatorLayout.LayoutParams)params).getBehavior();
            if (!(behavior instanceof TTStoreDetailTopViewBehavior)) {
                return null;
            } else {
                return (TTStoreDetailTopViewBehavior)behavior;
            }
        }
    }


    private OnScrollListener onScrollListener;

    public void setOnScrollListener(OnScrollListener onScrollListener) {
        this.onScrollListener = onScrollListener;
    }

    public interface OnScrollListener{
        void onStateChange(int state);
        void onScrolling(float v);
    }
}
