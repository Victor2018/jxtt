package cn.tfb.msshop.ttlibrary.widget.nested;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.view.NestedScrollingChild2;
import android.support.v4.view.NestedScrollingChildHelper;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.Scroller;

import static android.support.v4.view.ViewCompat.TYPE_NON_TOUCH;


/**
 * 实现可嵌套滑动的线性布局
 */
public class NestedLinearLayout extends LinearLayout implements NestedScrollingChild2 {

    private final int MAX_VELOCITY = 6000;
    private final int MIN_VELOCITY = -6000;

    private final int[] offset = new int[2];
    private final int[] mOffset = new int[2];
    private final int[] consumed = new int[2];

    private NestedScrollingChildHelper mScrollingChildHelper;
    private int lastY;
    private float lastYInView;
    private VelocityTracker mVelocityTracker;
    private Scroller scroller;

    public NestedLinearLayout(Context context) {
        this(context, null);
    }

    public NestedLinearLayout(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public NestedLinearLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setNestedScrollingEnabled(true);
        scroller = new Scroller(context);
    }

    private boolean isMove;


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mVelocityTracker == null) {
            mVelocityTracker = VelocityTracker.obtain();
        }

        boolean eventAddedToVelocityTracker = false;

        final MotionEvent vtev = MotionEvent.obtain(event);

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            offset[0] = offset[1] = 0;
        }
        vtev.offsetLocation(offset[0], offset[1]);
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                isMove = false;
                if (scroller.computeScrollOffset()) {
                    scroller.abortAnimation();
                    stopNestedScroll(TYPE_NON_TOUCH);
                }
                lastY = (int) event.getRawY();
                lastYInView = event.getY();
                startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL,ViewCompat.TYPE_TOUCH);
                break;
            case MotionEvent.ACTION_MOVE:
                int y = (int) (event.getRawY());
                //dy < 0 下滑， dy>0 上滑
                int dy = lastY - y;
                float inViewY = event.getY();
                float inViewDy = inViewY-lastYInView;
                if (Math.abs(inViewDy)<10 && !isMove){
                    break;
                }
                isMove = true;
                lastY = y;
                consumed[0] = 0;
                consumed[1] = 0;
                int parentUseY = 0;
                if (dispatchNestedPreScroll(0, dy, consumed, mOffset,ViewCompat.TYPE_TOUCH)){
                    parentUseY = consumed[1];
                    vtev.offsetLocation(offset[0], offset[1]);
                    offset[0] += mOffset[0];
                    offset[1] += mOffset[1];
                }
                if (dy != parentUseY){
                    dispatchNestedScroll(0,0,0,dy-parentUseY,null,ViewCompat.TYPE_TOUCH);
                }
                break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    mVelocityTracker.addMovement(vtev);
                    eventAddedToVelocityTracker = true;
                    if (isMove) {
                        mVelocityTracker.computeCurrentVelocity(1000, MAX_VELOCITY);
                        float velocityX = -mVelocityTracker.getXVelocity();
                        float velocityY = -mVelocityTracker.getYVelocity();
                        if (!dispatchNestedPreFling(velocityX, velocityY)) {
                            dispatchNestedFling(velocityX, velocityY, true);
                            velocityX = Math.max(MIN_VELOCITY, Math.min(velocityX, MAX_VELOCITY));
                            velocityY = Math.max(MIN_VELOCITY, Math.min(velocityY, MAX_VELOCITY));
                            resetFling();
                            startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL, TYPE_NON_TOUCH);
                            scroller.fling(0, 0, (int) velocityX, (int) velocityY,
                                    0, MAX_VELOCITY, MIN_VELOCITY, MAX_VELOCITY);
                            postInvalidate();
                        }
                    }else{
                        performClick();
                    }
                    if (mVelocityTracker != null) {
                        mVelocityTracker.recycle();
                        mVelocityTracker = null;
                    }
                    stopNestedScroll(ViewCompat.TYPE_TOUCH);
                    break;
        }

        if (!eventAddedToVelocityTracker) {
            mVelocityTracker.addMovement(vtev);
        }
        vtev.recycle();
        return true;
    }


    @Override
    public void setNestedScrollingEnabled(boolean enabled) {
        getScrollingChildHelper().setNestedScrollingEnabled(enabled);
    }

    @Override
    public boolean isNestedScrollingEnabled() {
        return getScrollingChildHelper().isNestedScrollingEnabled();
    }

    @Override
    public boolean startNestedScroll(int axes) {
        return getScrollingChildHelper().startNestedScroll(axes);
    }

    @Override
    public void stopNestedScroll() {
        getScrollingChildHelper().stopNestedScroll();
    }

    @Override
    public boolean hasNestedScrollingParent() {
        return getScrollingChildHelper().hasNestedScrollingParent();
    }

    @Override
    public boolean dispatchNestedScroll(int dxConsumed, int dyConsumed,
                                        int dxUnconsumed, int dyUnconsumed, int[] offsetInWindow) {
        return getScrollingChildHelper().dispatchNestedScroll(dxConsumed,
                dyConsumed, dxUnconsumed, dyUnconsumed, offsetInWindow);
    }

    @Override
    public boolean dispatchNestedPreScroll(int dx, int dy, int[] consumed,
                                           int[] offsetInWindow) {
        return getScrollingChildHelper().dispatchNestedPreScroll(dx, dy,
                consumed, offsetInWindow);
    }

    @Override
    public boolean dispatchNestedFling(float velocityX, float velocityY,
                                       boolean consumed) {
        return getScrollingChildHelper().dispatchNestedFling(velocityX,
                velocityY, consumed);
    }

    @Override
    public boolean dispatchNestedPreFling(float velocityX, float velocityY) {
        return getScrollingChildHelper().dispatchNestedPreFling(velocityX,
                velocityY);
    }

    private NestedScrollingChildHelper getScrollingChildHelper() {
        if (mScrollingChildHelper == null) {
            mScrollingChildHelper = new NestedScrollingChildHelper(this);
        }
        return mScrollingChildHelper;
    }

    private void resetFling(){
        mLastFlingX = 0;
        mLastFlingY = 0;
        scrollConsumed = new int[2];
    }


    private int mLastFlingX;
    private int mLastFlingY;
    private int[] scrollConsumed = new int[2];

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            final int x = scroller.getCurrX();
            final int y = scroller.getCurrY();
            int dx = x - mLastFlingX;
            int dy = y - mLastFlingY;
            if (dy == 0) {
                scroller.abortAnimation();
                stopNestedScroll(TYPE_NON_TOUCH);
                return;
            }
            mLastFlingX = x;
            mLastFlingY = y;
            final ViewParent parent = this.getParent();
            if (parent == null) {
                return;
            }
            consumed[0] = 0;
            consumed[1] = 0;
            dispatchNestedPreScroll(0, dy, consumed, null,ViewCompat.TYPE_NON_TOUCH);
                dx -= scrollConsumed[0];
                dy -= scrollConsumed[1];
            postInvalidateOnAnimation();
        }else{
            stopNestedScroll(TYPE_NON_TOUCH);
        }
    }


    public void stopScroll(){
        if (scroller.computeScrollOffset()){
            scroller.abortAnimation();
            stopNestedScroll(TYPE_NON_TOUCH);
        }
    }

    @Override
    public boolean startNestedScroll(int axes, int type) {
        return getScrollingChildHelper().startNestedScroll(axes,type);
    }

    @Override
    public void stopNestedScroll(int type) {
        getScrollingChildHelper().stopNestedScroll(type);
    }

    @Override
    public boolean hasNestedScrollingParent(int type) {
        return getScrollingChildHelper().hasNestedScrollingParent(type);
    }

    @Override
    public boolean dispatchNestedScroll(int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed, @Nullable int[] offsetInWindow, int type) {
        return getScrollingChildHelper().dispatchNestedScroll(dxConsumed,dyConsumed,dxUnconsumed,dyUnconsumed,offsetInWindow,type);
    }

    @Override
    public boolean dispatchNestedPreScroll(int dx, int dy, @Nullable int[] consumed, @Nullable int[] offsetInWindow, int type) {
        return getScrollingChildHelper().dispatchNestedPreScroll(dx,dy,consumed,offsetInWindow,type);
    }
}
