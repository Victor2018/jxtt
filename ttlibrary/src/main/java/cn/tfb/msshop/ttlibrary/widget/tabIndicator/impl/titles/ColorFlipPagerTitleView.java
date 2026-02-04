package cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.titles;

import android.content.Context;
import android.text.TextPaint;
import android.util.Log;
import android.util.TypedValue;

import cn.tfb.msshop.ttlibrary.R;


/**
 * Created by hezhiqiang on 2017/12/27.
 */

public class ColorFlipPagerTitleView extends SimplePagerTitleView {
    private float mChangePercent = 0.5f;
    TextPaint paint = null;

    public ColorFlipPagerTitleView(Context context) {
        super(context);
        paint = getPaint();
    }

    @Override
    public void inLeave(int index, int totalCount, float leavePercent, boolean leftToRight) {
        paint.setFakeBoldText(true);
        if (leavePercent >= mChangePercent) {
            setTextColor(mNormalColor);
            setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
            setSelected(false);
        } else {
            setTextColor(mSelectedColor);
            setTextSize(TypedValue.COMPLEX_UNIT_PX, selectTextSize);
            setSelected(true);
        }
    }

    @Override
    public void onEnter(int index, int totalCount, float enterPercent, boolean leftToRight) {
        paint.setFakeBoldText(true);
        if (enterPercent >= mChangePercent) {
            setTextColor(mSelectedColor);
            setTextSize(TypedValue.COMPLEX_UNIT_PX, selectTextSize);
            setSelected(true);
        } else {
            setTextColor(mNormalColor);
            setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
            setSelected(false);
        }
    }

    @Override
    public void onSelected(int index, int totalCount) {
        super.onSelected(index,totalCount);
        Log.e("selected","index:"+index+"  totalCount");

    }

    public float getChangePercent() {
        return mChangePercent;
    }

    public void setChangePercent(float changePercent) {
        mChangePercent = changePercent;
    }
}
