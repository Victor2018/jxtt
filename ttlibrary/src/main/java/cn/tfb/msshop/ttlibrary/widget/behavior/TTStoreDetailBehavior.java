package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.ViewCompat;
import android.support.v7.widget.RecyclerView;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedConstraintLayout;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedLinearLayout;


public class TTStoreDetailBehavior<V extends View> extends CoordinatorLayout.Behavior<V> {
    private int top;
    private int nowScrollViewID;

    public TTStoreDetailBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }


    @Override
    public boolean onLayoutChild(@NonNull CoordinatorLayout parent, @NonNull View child, int layoutDirection) {
        parent.onLayoutChild(child,layoutDirection);
        ViewCompat.offsetTopAndBottom(child,top);
        return true;
    }

    @Override
    public boolean onStartNestedScroll(@NonNull CoordinatorLayout coordinatorLayout, @NonNull View child, @NonNull View directTargetChild, @NonNull View target, int axes, int type) {
        return axes == ViewCompat.SCROLL_AXIS_VERTICAL;
    }

    @Override
    public void onNestedScrollAccepted(@NonNull CoordinatorLayout coordinatorLayout, @NonNull V child, @NonNull View directTargetChild, @NonNull View target, int axes, int type) {
        nowScrollViewID = target.getId();
    }

    @Override
    public void onNestedPreScroll(@NonNull CoordinatorLayout coordinatorLayout, @NonNull V child, @NonNull View target, int dx, int dy, @NonNull int[] consumed, int type) {

        if (dy == 0) return;
        if (nowScrollViewID != target.getId()){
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
//
//        //滑动的是vip卡片遮罩，先处理vip 卡片滑动
//        VIPCardBehavior vipBehavior = getVipShadeBehavior(coordinatorLayout);
//        if (target.getId() == R.id.ncl_vip_shade_layout && vipBehavior != null){
//            if (dy>0){
//                int t = vipBehavior.getOffsetTop();
//                int t1 = t-dy;
//                if (t1<0){
//                    vipBehavior.setOffsetTop(0);
//                    dy = dy-t;
//                    consumed[1] = consumed[1]+t;
//                }else{
//                    vipBehavior.setOffsetTop(t1);
//                    dy = dy-consumed[1];
//                    consumed[1] = dy;
//                }
//            }else{
//                int t = vipBehavior.getOffsetTop();
//                int t1 = t-dy;
//                int maxOffset = vipBehavior.getMaxOffset();
//                if (t1>maxOffset){
//                    vipBehavior.setOffsetTop(maxOffset);
//                    consumed[1] = t-maxOffset;
//                    dy = dy-consumed[1];
//                }else{
//                    vipBehavior.setOffsetTop(t1);
//                    consumed[1] = dy;
//                    dy = dy-consumed[1];
//                }
//            }
//            if (dy == 0) return;
//        }
//
//
//        //如果滑动是卡片布局下方的布局，先收起卡片，再处理其他滑动
//        if ((target.getId() == R.id.ll_discounts || target.getId() == R.id.rv_dynamic) && vipBehavior !=null){
//            if (dy>0){
//                int t = vipBehavior.getOffsetTop();
//                int t1 = t-dy;
//                if (t1<0){
//                    consumed[1] = t;
//                    vipBehavior.setOffsetTop(0);
//                    dy = dy-consumed[1];
//                }else{
//                    vipBehavior.setOffsetTop(t1);
//                    consumed[1] = dy;
//                    dy = dy-consumed[1];
//                }
//            }
//            if (dy == 0) return;
//        }



        int t = child.getTop()-dy;
        int t1 = child.getTop();
        if (dy>0){
            int b = 0;
            View view = coordinatorLayout.findViewById(R.id.ll_discounts);
            if (view == null || view.getVisibility()==View.GONE) {
                view = coordinatorLayout.findViewById(R.id.tv_dynamic_title);
                if (view!=null) b = view.getTop();
            }else{
                b = view.getBottom();
            }
            if (view!=null){
                if (b == 0) return;
                int d = b-dy;
                if (d<0){
                    int offset = b;
                    ViewCompat.offsetTopAndBottom(child, -offset);
                    consumed[1] += offset;
                    top = child.getTop();
                    return;
                }
            }
            ViewCompat.offsetTopAndBottom(child, -dy);
            consumed[1] += dy;
        }else {
            if (t>0){
                ViewCompat.offsetTopAndBottom(child,-t1);
                consumed[1] += t1;
            }else{
                ViewCompat.offsetTopAndBottom(child,-dy);
                consumed[1] += dy;
            }
        }
        top = child.getTop();
    }


    public boolean isTop(){
        if (top<0) return false;
        return true;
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

    public static <V extends View> TTStoreDetailBehavior<V> from(V view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof CoordinatorLayout.LayoutParams)) {
            return null;
        } else {
            CoordinatorLayout.Behavior behavior = ((CoordinatorLayout.LayoutParams)params).getBehavior();
            if (!(behavior instanceof TTStoreDetailBehavior)) {
                return null;
            } else {
                return (TTStoreDetailBehavior)behavior;
            }
        }
    }

}
