package cn.tfb.msshop.ttlibrary.widget.behavior;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;


public class TTStoreDetailTopBehavior<V extends View> extends CoordinatorLayout.Behavior {

    private boolean isShow = true;

    private int anchorViewId;

    private OnTopShowListener onTopShowListener;

    public TTStoreDetailTopBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void onAttachedToLayoutParams(@NonNull CoordinatorLayout.LayoutParams params) {
        super.onAttachedToLayoutParams(params);
        anchorViewId =  params.getAnchorId();
        params.setAnchorId(View.NO_ID);
    }

    @Override
    public boolean onLayoutChild(CoordinatorLayout parent, View child, int layoutDirection) {
        return super.onLayoutChild(parent, child, layoutDirection);
    }

    @Override
    public boolean layoutDependsOn(CoordinatorLayout parent, View child, View dependency) {
        return dependency.getId() == anchorViewId;
    }

    @Override
    public boolean onDependentViewChanged(CoordinatorLayout parent, View child, View dependency) {
        if (dependency.getTop() > child.getHeight()){
            if (isShow){
                hideAnim(child);
                isShow = false;
            }
        }else{
            if (!isShow){
                showAnim(child);
                isShow = true;
            }
        }
        return true;
    }


    private void showAnim(final View view){
        ObjectAnimator ob = ObjectAnimator.ofFloat(view,"translationY",-view.getHeight(),0);
        ob.setDuration(100);
        ob.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                view.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                if (onTopShowListener!=null)
                    onTopShowListener.onTopShow(true);
                Log.e("bottomSheet","view translationY:"+view.getTranslationY()+"view height:"+view.getHeight());
            }
        });
        ob.start();
    }

    private void hideAnim(final View view){
        ObjectAnimator ob = ObjectAnimator.ofFloat(view,"translationY",0,-view.getHeight());
        ob.setDuration(100);
        ob.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                if (onTopShowListener!=null)
                    onTopShowListener.onTopShow(false);
                view.setVisibility(View.INVISIBLE);
                Log.e("bottomSheet","view2 translationY:"+view.getTranslationY()+"view2 height:"+view.getHeight());
            }
        });
        ob.start();
    }


    public void setOnTopShowListener(OnTopShowListener onTopShowListener) {
        this.onTopShowListener = onTopShowListener;
    }

    /**
     * A utility function to get the {@link BottomSheetBehavior} associated with the {@code view}.
     *
     * @param view The {@link View} with {@link BottomSheetBehavior}.
     * @return The {@link BottomSheetBehavior} associated with the {@code view}.
     */
    @SuppressWarnings("unchecked")
    public static <V extends View> TTStoreDetailTopBehavior<V> from(V view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof CoordinatorLayout.LayoutParams)) {
            return null;
        }
        CoordinatorLayout.Behavior behavior = ((CoordinatorLayout.LayoutParams) params)
                .getBehavior();
        if (!(behavior instanceof TTStoreDetailTopBehavior)) {
            return null;
        }
        return (TTStoreDetailTopBehavior<V>) behavior;
    }




    public interface OnTopShowListener{
        void onTopShow(boolean show);
    }
}
