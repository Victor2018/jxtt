package cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.titles;

import android.content.Context;
import android.graphics.Typeface;
import android.support.annotation.LayoutRes;
import android.support.annotation.NonNull;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.IMeasureablePagerTitleView;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public class TTCustomTitleView extends FrameLayout implements IMeasureablePagerTitleView {
    private float mChangePercent = 0.5f;
    protected int mSelectedColor;
    protected int mNormalColor;
    public float textSize;
    public float selectTextSize;
    private int textId;
    private TextView tv;

    public TTCustomTitleView(@NonNull Context context) {
        super(context);
        init();
    }

    private void init(){

    }

    public void setLayout(int layout){
        removeAllViews();
        View view = inflate(getContext(),layout,null);
        if (view !=null){
            addView(view);
        }
    }

    public void setTextId(int textId){
        this.textId = textId;
        tv = findViewById(this.textId);
    }


    @Override
    public int getContentLeft() {
        return 0;
    }

    @Override
    public int getContentTop() {
        return 0;
    }

    @Override
    public int getContentRight() {
        return 0;
    }

    @Override
    public int getContentBottom() {
        return 0;
    }

    @Override
    public void onSelected(int index, int totalCount) {
        if (tv == null){
            tv = findViewById(textId);
        }
        if (tv != null) {
//            tv.setTextColor(mSelectedColor);
//            tv.setTypeface(Typeface.DEFAULT_BOLD);
        }
    }

    @Override
    public void onDeselect(int index, int totalCount) {
        if (tv == null){
            tv = findViewById(textId);
        }
        if (tv != null){
//            tv.setTextColor(mNormalColor);
//            tv.setTypeface(Typeface.DEFAULT_BOLD);
        }

    }

    @Override
    public void inLeave(int index, int totalCount, float leavePercent, boolean leftToRight) {
        if (listener!=null) listener.onSelect(this,leavePercent<mChangePercent);
    }

    @Override
    public void onEnter(int index, int totalCount, float enterPercent, boolean leftToRight) {
        if (listener!=null) listener.onSelect(this,enterPercent>=mChangePercent);
    }

    @Override
    public void setText(CharSequence text) {
        if (tv == null){
            tv = findViewById(textId);
        }
        if (tv != null){
            tv.setText(text);
        }
    }

    private OnTitleSelectListener listener;

    public void setOnTitleSelectListener(OnTitleSelectListener listener){
        this.listener = listener;
    }


   public interface OnTitleSelectListener{
        void onSelect(View view,boolean isSelect);
    }

}
