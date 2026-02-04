package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.ViewCompat;
import android.support.v7.widget.RecyclerView;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedConstraintLayout;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedLinearLayout;

public class StoreScrollBehavoir extends CoordinatorLayout.Behavior {
    private int nowScrollViewId;


    public StoreScrollBehavoir(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean onStartNestedScroll(@NonNull CoordinatorLayout coordinatorLayout, @NonNull View child, @NonNull View directTargetChild, @NonNull View target, int axes, int type) {
        return axes == ViewCompat.SCROLL_AXIS_VERTICAL;
    }

    @Override
    public void onNestedScrollAccepted(@NonNull CoordinatorLayout coordinatorLayout, @NonNull View child, @NonNull View directTargetChild, @NonNull View target, int axes, int type) {
//

        nowScrollViewId = target.getId();
    }

    @Override
    public void onNestedPreScroll(@NonNull CoordinatorLayout coordinatorLayout, @NonNull View child, @NonNull View target, int dx, int dy, @NonNull int[] consumed, int type) {
//        super.onNestedPreScroll(coordinatorLayout, child, target, dx, dy, consumed, type);
        Log.e("ScrollBehavoir","嵌套滑动"+dy);
        if (nowScrollViewId != target.getId()){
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
        if (dy<0){
            View topView = coordinatorLayout.findViewById(R.id.cl_small_layout);
            if (topView!=null && topView.getTop()-dy>0){
                consumed[1] = topView.getTop();
                ViewCompat.offsetTopAndBottom(child,-consumed[1]);
                return;
            }

            int b = child.getTop() -dy;
            int b1 = child.getTop();
            if (b<0){
                consumed[1] = b1;
                ViewCompat.offsetTopAndBottom(child,-consumed[1]);
            }else{
                consumed[1] = dy;
                ViewCompat.offsetTopAndBottom(child,-dy);
            }
        }else{
            int b = child.getTop() -dy;
            int b1 = child.getTop();
            if (b<0){
                consumed[1] = b1;
                ViewCompat.offsetTopAndBottom(child,-consumed[1]);
            }else{
                consumed[1] = dy;
                ViewCompat.offsetTopAndBottom(child,-dy);
            }
        }


    }


    @Override
    public boolean onInterceptTouchEvent(@NonNull CoordinatorLayout parent, @NonNull View child, @NonNull MotionEvent ev) {
//        Log.e("ScrollBehavoir","触发事件"+child);
//        return true;
        return super.onInterceptTouchEvent(parent, child, ev);
    }
}
