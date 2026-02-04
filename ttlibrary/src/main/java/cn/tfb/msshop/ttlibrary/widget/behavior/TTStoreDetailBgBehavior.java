package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import cn.tfb.msshop.ttlibrary.R;


public class TTStoreDetailBgBehavior<V extends View> extends CoordinatorLayout.Behavior<V> {


    public int nowTop;
    private int anchorId;

    private int offset = 200;

    public TTStoreDetailBgBehavior(Context context, AttributeSet attrs) {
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
        parent.onLayoutChild(child, layoutDirection);
        ViewCompat.offsetTopAndBottom(child, nowTop);
        return true;
    }

    @Override
    public boolean layoutDependsOn(@NonNull CoordinatorLayout parent, @NonNull V child, @NonNull View dependency) {
        return dependency.getId() == anchorId && anchorId!=View.NO_ID;
    }

    @Override
    public boolean onDependentViewChanged(@NonNull CoordinatorLayout parent, @NonNull V child, @NonNull View dependency) {
        int t = dependency.getTop() + offset;
        int top = child.getTop();

        if (t > 0){
            ViewCompat.offsetTopAndBottom(child,  t - top);
        }else{
            ViewCompat.offsetTopAndBottom(child,-top);
        }
        nowTop = child.getTop();

        return true;
    }
}
