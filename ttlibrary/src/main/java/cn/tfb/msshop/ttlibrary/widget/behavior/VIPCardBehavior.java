package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import cn.tfb.msshop.ttlibrary.R;


public class VIPCardBehavior<V extends View>  extends CoordinatorLayout.Behavior<V> {

    private int anchorId;

    public int nowTop;

    public int offsetTop;

    public int maxOffsetTop;

    WeakReference<V> viewWeak;

    public VIPCardBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void onAttachedToLayoutParams(@NonNull CoordinatorLayout.LayoutParams params) {
        anchorId = params.getAnchorId();
        params.setAnchorId(View.NO_ID);
        super.onAttachedToLayoutParams(params);
    }

    @Override
    public boolean onLayoutChild(@NonNull CoordinatorLayout parent, @NonNull V child, int layoutDirection) {
        if (anchorId>0){
            View view = parent.findViewById(anchorId);
            if (view!=null){
                nowTop = view.getTop();
            }
        }
        parent.onLayoutChild(child,layoutDirection);
        ViewCompat.offsetTopAndBottom(child,nowTop);
        viewWeak = new WeakReference<>(child);
        return true;
    }

    @Override
    public boolean layoutDependsOn(@NonNull CoordinatorLayout parent, @NonNull V child, @NonNull View dependency) {
        if (anchorId>0 && dependency.getId() == anchorId) return true;
        return super.layoutDependsOn(parent, child, dependency);
    }

    @Override
    public boolean onDependentViewChanged(@NonNull CoordinatorLayout parent, @NonNull V child, @NonNull View dependency) {
        if (maxOffsetTop == 0) maxOffsetTop = dependency.getHeight()-child.getHeight();
        ViewCompat.offsetTopAndBottom(child, dependency.getTop() - child.getTop() + offsetTop);
        nowTop = child.getTop();
        return true;
    }

    public void setOffsetTop(int offsetTop){
        if (offsetTop>maxOffsetTop) offsetTop = maxOffsetTop;
        int oldOffset = this.offsetTop;
        this.offsetTop = offsetTop;
        if (viewWeak !=null && viewWeak.get()!=null) {
            ViewCompat.offsetTopAndBottom(viewWeak.get(), offsetTop-oldOffset);
            nowTop = viewWeak.get().getTop();
        }
    }

    public int getOffsetTop() {
        return offsetTop;
    }

    public int getMaxOffset(){
        return maxOffsetTop;
    }

    public static <V extends View> VIPCardBehavior<V> from(V view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof CoordinatorLayout.LayoutParams)) {
            return null;
        } else {
            CoordinatorLayout.Behavior behavior = ((CoordinatorLayout.LayoutParams)params).getBehavior();
            if (behavior instanceof VIPCardBehavior) {
                return (VIPCardBehavior<V>) behavior;
            }
        }
        return null;
    }
}
