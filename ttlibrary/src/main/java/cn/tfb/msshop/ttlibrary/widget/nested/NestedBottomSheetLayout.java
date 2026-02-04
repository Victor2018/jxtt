package cn.tfb.msshop.ttlibrary.widget.nested;

import android.content.Context;
import android.support.annotation.Nullable;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.NestedScrollingChild2;
import android.support.v4.view.NestedScrollingChildHelper;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.behavior.VIPCardBehavior;


public class NestedBottomSheetLayout extends CoordinatorLayout implements NestedScrollingChild2 {

    private NestedScrollingChildHelper mChildHelper;

    public NestedBottomSheetLayout(Context context) {
        super(context);
        mChildHelper = new NestedScrollingChildHelper(this);
        setNestedScrollingEnabled(true);
    }

    public NestedBottomSheetLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        mChildHelper = new NestedScrollingChildHelper(this);
        setNestedScrollingEnabled(true);
    }

    public NestedBottomSheetLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mChildHelper = new NestedScrollingChildHelper(this);
        setNestedScrollingEnabled(true);
    }

    @Override
    public boolean isNestedScrollingEnabled() {
        return mChildHelper.isNestedScrollingEnabled();
    }

    @Override
    public void setNestedScrollingEnabled(boolean enabled) {
        mChildHelper.setNestedScrollingEnabled(enabled);
    }

    @Override
    public boolean hasNestedScrollingParent() {
        return mChildHelper.hasNestedScrollingParent();
    }

    @Override
    public boolean hasNestedScrollingParent(int type) {
        return mChildHelper.hasNestedScrollingParent(type);
    }

    @Override
    public boolean onStartNestedScroll(View child, View target, int axes, int type) {
        boolean superResult = super.onStartNestedScroll(child, target, axes, type);
        return startNestedScroll(axes, type) || superResult;
    }

    @Override
    public boolean onStartNestedScroll(View child, View target, int nestedScrollAxes) {
        boolean superResult = super.onStartNestedScroll(child, target, nestedScrollAxes);
        return startNestedScroll(nestedScrollAxes) || superResult;
    }

    @Override
    public void onNestedPreScroll(View target, int dx, int dy, int[] consumed, int type) {
        int oldY = dy;
        int oldX = dx;
        if (dy>0){
            Log.e("bottomSheet","dy:"+dy);
        }
        //滑动的是vip卡片遮罩，先处理vip 卡片滑动
        VIPCardBehavior vipBehavior = getVipShadeBehavior(this);
        if (target.getId() == R.id.ncl_vip_shade_layout && vipBehavior != null){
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
        if ((target.getId() == R.id.ll_discounts || target.getId() == R.id.rv_dynamic) && vipBehavior !=null){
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
        int[] userConsumed = consumed;
        int[] parentConsumed = new int[2];
        dispatchNestedPreScroll(dx, dy, parentConsumed, null, type);
        userConsumed[0] = userConsumed[0]+parentConsumed[0];
        userConsumed[1] = userConsumed[1]+parentConsumed[1];
        dx = dx - parentConsumed[0];
        dy = dy - parentConsumed[1];
        Log.e("nested", "x:" + oldX + "  y:" + oldY + "  useX:" + userConsumed[0] + "  useY:" + userConsumed[1] + "  nowX:" + dx + " nowY:" + dy);
        if (dy!=0 && userConsumed[1] == 0) {
            super.onNestedPreScroll(target, dx, dy, userConsumed, type);
        }
    }

    @Override
    public void onNestedPreScroll(View target, int dx, int dy, int[] consumed) {
        //滑动的是vip卡片遮罩，先处理vip 卡片滑动
        VIPCardBehavior vipBehavior = getVipShadeBehavior(this);
        if (target.getId() == R.id.ncl_vip_shade_layout && vipBehavior != null){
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
        if ((target.getId() == R.id.ll_discounts || target.getId() == R.id.rv_dynamic) && vipBehavior !=null){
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
        int[] userConsumed = consumed;
        int[] parentConsumed = new int[2];
        dispatchNestedPreScroll(dx, dy, parentConsumed, null);
        userConsumed[0] = userConsumed[0]+parentConsumed[0];
        userConsumed[1] = userConsumed[1]+parentConsumed[1];
        dx = dx - parentConsumed[0];
        dy = dy - parentConsumed[1];
        super.onNestedPreScroll(target, dx, dy, userConsumed, ViewCompat.TYPE_TOUCH);
    }

    @Override
    public void onNestedScroll(View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed, int type) {
        super.onNestedScroll(target, dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, type);
        dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, null, type);
    }

    @Override
    public void onNestedScroll(View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed) {
        super.onNestedScroll(target, dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed);
        dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, null);
    }

    @Override
    public void onStopNestedScroll(View target, int type) {
        super.onStopNestedScroll(target, type);
        stopNestedScroll(type);
    }

    @Override
    public void onStopNestedScroll(View target) {
        super.onStopNestedScroll(target);
        stopNestedScroll();
    }

    @Override
    public boolean onNestedPreFling(View target, float velocityX, float velocityY) {
        boolean superResult = super.onNestedPreFling(target, velocityX, velocityY);
        return dispatchNestedPreFling(velocityX, velocityY) || superResult;
    }

    @Override
    public boolean onNestedFling(View target, float velocityX, float velocityY, boolean consumed) {
        boolean superResult = super.onNestedFling(target, velocityX, velocityY, consumed);
        return dispatchNestedFling(velocityX, velocityY, consumed) || superResult;
    }

    @Override
    public boolean startNestedScroll(int axes, int type) {
        return mChildHelper.startNestedScroll(axes, type);
    }

    @Override
    public boolean startNestedScroll(int axes) {
        return mChildHelper.startNestedScroll(axes);
    }

    @Override
    public void stopNestedScroll() {
        mChildHelper.stopNestedScroll();
    }

    @Override
    public void stopNestedScroll(int type) {
        mChildHelper.stopNestedScroll(type);
    }

    @Override
    public boolean dispatchNestedScroll(int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed, @Nullable int[] offsetInWindow, int type) {
        return mChildHelper.dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, offsetInWindow, type);
    }

    @Override
    public boolean dispatchNestedScroll(int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed, @Nullable int[] offsetInWindow) {
        return mChildHelper.dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, offsetInWindow);
    }

    @Override
    public boolean dispatchNestedPreScroll(int dx, int dy, @Nullable int[] consumed, @Nullable int[] offsetInWindow) {
        return mChildHelper.dispatchNestedPreScroll(dx, dy, consumed, offsetInWindow, ViewCompat.TYPE_TOUCH);
    }

    @Override
    public boolean dispatchNestedPreScroll(int dx, int dy, @Nullable int[] consumed, @Nullable int[] offsetInWindow, int type) {
        return mChildHelper.dispatchNestedPreScroll(dx, dy, consumed, offsetInWindow, type);
    }

    @Override
    public boolean dispatchNestedPreFling(float velocityX, float velocityY) {
        return mChildHelper.dispatchNestedPreFling(velocityX, velocityY);
    }

    @Override
    public boolean dispatchNestedFling(float velocityX, float velocityY, boolean consumed) {
        return mChildHelper.dispatchNestedFling(velocityX, velocityY, consumed);
    }



    private VIPCardBehavior getVipShadeBehavior(CoordinatorLayout parent){
        View view = parent.findViewById(R.id.ncl_vip_shade_layout);
        if (view !=null) {
            if (view.getVisibility() == View.GONE){
                return null;
            }else{
                return VIPCardBehavior.from(view);
            }
        }
        return null;
    }

}
