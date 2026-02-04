package cn.tfb.msshop.widget.tabIndicator.impl.titles;

import android.content.Context;
import android.text.TextPaint;
import android.util.TypedValue;

import cn.tfb.msshop.R;

import static android.util.TypedValue.COMPLEX_UNIT_PX;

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
            setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.px28dp));
        } else {
            setTextColor(mSelectedColor);
            setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.px36dp));
        }
    }

    @Override
    public void onEnter(int index, int totalCount, float enterPercent, boolean leftToRight) {
        paint.setFakeBoldText(true);
        if (enterPercent >= mChangePercent) {
            setTextColor(mSelectedColor);
            setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.px36dp));
        } else {
            setTextColor(mNormalColor);
            setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.px28dp));
        }
    }

    @Override
    public void onSelected(int index, int totalCount) {
    }

    public float getChangePercent() {
        return mChangePercent;
    }

    public void setChangePercent(float changePercent) {
        mChangePercent = changePercent;
    }
}
