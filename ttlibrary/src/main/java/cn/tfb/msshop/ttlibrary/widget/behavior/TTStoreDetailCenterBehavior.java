package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import cn.tfb.msshop.ttlibrary.R;


public class TTStoreDetailCenterBehavior<V extends View> extends CoordinatorLayout.Behavior<V> {


    public int nowTop;
    private int anchorId;
    private int marginTop;

    public TTStoreDetailCenterBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void onAttachedToLayoutParams(@NonNull CoordinatorLayout.LayoutParams params) {
        anchorId = params.getAnchorId();
        params.setAnchorId(View.NO_ID);
        marginTop = params.topMargin;
        super.onAttachedToLayoutParams(params);
    }

    @Override
    public boolean onLayoutChild(@NonNull CoordinatorLayout parent, @NonNull V child, int layoutDirection) {
        if (anchorId>0) {
           View view = parent.findViewById(anchorId);
           if (view!=null) {
               nowTop = view.getBottom();
           }
        }
        parent.onLayoutChild(child,layoutDirection);
        ViewCompat.offsetTopAndBottom(child,nowTop);
        nowTop = child.getTop();
        return true;
    }

    @Override
    public boolean layoutDependsOn(@NonNull CoordinatorLayout parent, @NonNull V child, @NonNull View dependency) {
        return anchorId != View.NO_ID && (anchorId == dependency.getId());
    }

    @Override
    public boolean onDependentViewChanged(@NonNull CoordinatorLayout parent, @NonNull V child, @NonNull View dependency) {
        ViewCompat.offsetTopAndBottom(child, dependency.getBottom()-child.getTop()+marginTop);
        Log.e("bottomSheet","监听到位置变化:"+child+"  top:"+child.getTop() +" bottom:"+child.getBottom());
        nowTop = child.getTop();
        return true;
    }


    public int getAnchorId(){
        return anchorId;
    }

    public View findVisibilityAnchorView(View parent,View view){
        if (view.getVisibility() == View.GONE){
            TTStoreDetailCenterBehavior<View> behavior = TTStoreDetailCenterBehavior.from(view);
            if (behavior!=null){
                int id = behavior.getAnchorId();
                View v = parent.findViewById(id);
                if (v == null) return null;
                return findVisibilityAnchorView(parent,v);
            }else{
                return null;
            }
        }
        return view;
    }



    public static <V extends View> TTStoreDetailCenterBehavior<V> from(V view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof CoordinatorLayout.LayoutParams)) {
            return null;
        } else {
            CoordinatorLayout.Behavior behavior = ((CoordinatorLayout.LayoutParams)params).getBehavior();
            if (behavior instanceof TTStoreDetailCenterBehavior) {
                return (TTStoreDetailCenterBehavior<V>) behavior;
            }
        }
        return null;
    }
}
