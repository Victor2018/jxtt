package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.constraint.ConstraintLayout;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

/**
 * @author AJY
 * @date 2019/11/4
 * @description
 */
public class MapEmptyRecyclerViewBehavior extends CoordinatorLayout.Behavior<ConstraintLayout> {

    private int anchorViewId;

    public MapEmptyRecyclerViewBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean onLayoutChild(CoordinatorLayout parent, ConstraintLayout child, int layoutDirection) {
        View view =  parent.findViewById(anchorViewId);
        if (view == null) return false;
        if (view.getTop() == 0 && view.getBottom() == 0){
            child.layout(child.getLeft(),view.getMeasuredHeight(),child.getLeft()+child.getMeasuredWidth(),view.getMeasuredHeight()+child.getMeasuredHeight());
        }else{
            child.layout(child.getLeft(),view.getBottom(),child.getLeft()+child.getMeasuredWidth(),view.getBottom()+child.getMeasuredHeight());
        }
        return true;
    }

    @Override
    public void onAttachedToLayoutParams(@NonNull CoordinatorLayout.LayoutParams params) {
        super.onAttachedToLayoutParams(params);
        anchorViewId = params.getAnchorId();
        params.setAnchorId(View.NO_ID);
    }

    @Override
    public boolean layoutDependsOn(CoordinatorLayout parent, ConstraintLayout child, View dependency) {
        return true;
    }

    @Override
    public boolean onDependentViewChanged(CoordinatorLayout parent, ConstraintLayout child, View dependency) {
        View view = parent.findViewById(anchorViewId);
        if (view!=null) {

            ViewGroup.LayoutParams lp =  child.getLayoutParams();
            lp.height = parent.getHeight() - view.getBottom();
            child.setLayoutParams(lp);


            int cTop = child.getTop();
            int aBottom = view.getBottom();

            Log.e("aBottom",aBottom+"  "+ cTop);
            int offset = aBottom-cTop;
            ViewCompat.offsetTopAndBottom(child,offset);

        }
        return true;
    }

    @Override
    public boolean onMeasureChild(CoordinatorLayout parent, ConstraintLayout child, int parentWidthMeasureSpec, int widthUsed, int parentHeightMeasureSpec, int heightUsed) {
        View view = parent.findViewById(anchorViewId);
        if (view!=null){
            int widthMode =  View.MeasureSpec.getMode(parentWidthMeasureSpec);
            int width = View.MeasureSpec.getSize(parentWidthMeasureSpec);
            int heightMode =  View.MeasureSpec.getMode(parentHeightMeasureSpec);
            int height = View.MeasureSpec.getSize(parentHeightMeasureSpec);
            if (widthMode == View.MeasureSpec.AT_MOST||widthMode == View.MeasureSpec.EXACTLY){
//                View view2 = parent.findViewById(R.id.layout4);
                height = height-view.getMeasuredHeight();
//                if (view2!=null) height = height-view2.getMeasuredHeight();
                //测量
                parent.onMeasureChild(child,View.MeasureSpec.makeMeasureSpec(width,widthMode),widthUsed,View.MeasureSpec.makeMeasureSpec(height,heightMode),heightUsed);
                return true;
            }
        }
        return super.onMeasureChild(parent, child, parentWidthMeasureSpec, widthUsed, parentHeightMeasureSpec, heightUsed);
    }
}
