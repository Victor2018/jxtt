package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;


import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;


/**
 * Created by dell on 2017/12/20.
 *
 * 可添加中间突出按钮的tabbar
 * 需要在使用此控件的layout.xml文件的根布局中添加
 * android:clipChildren="false"
 * android:clipToPadding="false"
 *
 */

public class TTTabCentreBar extends LinearLayout {

    private static final String TAG = TTTabCentreBar.class.getCanonicalName();

    private int itemCount;
    private int centreViewWidth;
    private int centreViewHeight;
    private Drawable centreViewBg;
    private int itemLayoutRes;//item布局



    public TTTabCentreBar(Context context) {
        this(context,null);
    }

    public TTTabCentreBar(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public TTTabCentreBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.TTTabCentreBar);
        initView(ta);
        setView();
    }



    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public TTTabCentreBar(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.TTTabCentreBar);
        initView(ta);
        setView();
    }

    private void initView(TypedArray ta) {
        itemCount = ta.getInt(R.styleable.TTTabCentreBar_itemCount,0);
        centreViewWidth = ta.getDimensionPixelSize(R.styleable.TTTabCentreBar_centreViewWidth, ScreenUtil.dip2px(40));
        centreViewHeight = ta.getDimensionPixelSize(R.styleable.TTTabCentreBar_centreViewHeight,ScreenUtil.dip2px(40));
        centreViewBg = ta.getDrawable(R.styleable.TTTabCentreBar_centrVieweBg);
        itemLayoutRes = ta.getResourceId(R.styleable.TTTabCentreBar_itemLayout,0);
        ta.recycle();
    }


    private void setView() {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        if (itemCount == 0){
            setCentreView();
         return;
        }
        for (int i = 0; i < itemCount; i++) {
            if (itemCount%2 == 0 &&i == itemCount/2){
                setCentreView();
            }
            if (itemLayoutRes !=0) {
                View view = LayoutInflater.from(getContext()).inflate(itemLayoutRes, null);
                LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,1.0f);
                view.setLayoutParams(lp);
                view.setTag(TAG+i);
                if (onTabLoad!=null) onTabLoad.onTabLoad(view,i);
                final int finalI = i;
                view.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        onTabClick(view,finalI);
                    }
                });
                addView(view);
            }
        }
    }


    private void onTabClick(View view, int position){
        if (onTabClick!=null) {
            if (!onTabClick.onTabClick(view, position)){
                setTabSelector(position);
            }
        }
    }

    private void setCentreView(){
        if (centreViewBg!=null){
            LinearLayout ll = new LinearLayout(getContext());
            LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT,1.0f);
            ll.setLayoutParams(lp);
            ll.setGravity(Gravity.CENTER);

            View view = new View(getContext());
            view.setBackgroundDrawable(centreViewBg);
            LayoutParams lp2 = new LayoutParams(centreViewWidth,centreViewHeight);
            view.setLayoutParams(lp2);
            view.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (onTabClick!=null)
                        onTabClick.onCentreClick(view);
                }
            });
            ll.addView(view);
            addView(ll);
        }
    }


    /**
     * 设置tab中子控件为选中状态
     * @param i
     */
    public void setTabSelector(int i){
        for (int i1 = 0; i1 < itemCount; i1++) {
            if (i1 == i) setTabSelector(findViewWithTag(TAG+i1),true);
            else setTabSelector(findViewWithTag(TAG+i1),false);
        }
    }

    /**
     * 设置tab为选中状态
     * @param view
     * @param selected
     */
    private void setTabSelector(View view, boolean selected){
        view.setSelected(selected);
        if (view instanceof ViewGroup){
            ViewGroup group = (ViewGroup)view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (group.getChildAt(i) instanceof ViewGroup)
                    setTabSelector(group.getChildAt(i),selected);
                else group.getChildAt(i).setSelected(selected);
            }
        }

    }


    public void refresh(){
        this.removeAllViews();
        setView();
    }

    private OnTabLoad onTabLoad;

    public void setOnTabLoad(OnTabLoad onTabLoad) {
        this.onTabLoad = onTabLoad;
        refresh();
    }

    private onTabClick onTabClick;

    public void setOnTabClick(TTTabCentreBar.onTabClick onTabClick) {
        this.onTabClick = onTabClick;
    }

    /**
     * tab加载监听
     */
    public interface OnTabLoad{
        void onTabLoad(View view, int position);
    }

    /**
     * tab点击监听
     */

    public interface onTabClick{
        /**
         * tab点击监听
         * @param view
         * @param position
         * @return 返回值控制tab是否为选中状态
         * 返回false 设置点击项为选中状态，返回true不改变选中状态
         * 默认是false 即默认设置当前点击项为选中状态
         */
        boolean onTabClick(View view, int position);

        /**
         * 点击中心图标按钮
         * @param view
         */
        void onCentreClick(View view);
    }

}
