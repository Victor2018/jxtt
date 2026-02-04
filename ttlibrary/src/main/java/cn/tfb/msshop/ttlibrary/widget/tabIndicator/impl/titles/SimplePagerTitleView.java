package cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.titles;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.support.v7.widget.AppCompatTextView;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.Gravity;

import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.IMeasureablePagerTitleView;


/**
 * 带文本的指示器标题
 */
public class SimplePagerTitleView extends AppCompatTextView implements IMeasureablePagerTitleView {
    protected int mSelectedColor;
    protected int mNormalColor;
    public float textSize;
    public float selectTextSize;
    TextPaint paint;

    public SimplePagerTitleView(Context context) {
        super(context, null);
        init(context);
    }

    private void init(Context context) {
        setGravity(Gravity.CENTER);
//        int padding = UIUtil.dip2px(context, 5);
//        setPadding(padding, 0, padding, 0);
        setSingleLine();
        setEllipsize(TextUtils.TruncateAt.END);
        paint = getPaint();
    }

    @Override
    public void onSelected(int index, int totalCount) {
        setTextColor(mSelectedColor);
        paint.setFakeBoldText(true);
        setTypeface(Typeface.DEFAULT_BOLD);
    }

    @Override
    public void onDeselect(int index, int totalCount) {
        setTextColor(mNormalColor);
        paint.setFakeBoldText(false);
        setTypeface(Typeface.DEFAULT);
    }

    @Override
    public void inLeave(int index, int totalCount, float leavePercent, boolean leftToRight) {

    }

    @Override
    public void onEnter(int index, int totalCount, float enterPercent, boolean leftToRight) {
    }

    @Override
    public int getContentLeft() {
        Rect bound = new Rect();
        getPaint().getTextBounds(getText().toString(), 0, getText().length(), bound);
        int contentWidth = bound.width();
        return getLeft() + getWidth() / 2 - contentWidth / 2;
    }

    @Override
    public int getContentTop() {
        Paint.FontMetrics metrics = getPaint().getFontMetrics();
        float contentHeight = metrics.bottom - metrics.top;
        return (int) (getHeight() / 2 - contentHeight / 2);
    }

    @Override
    public int getContentRight() {
        Rect bound = new Rect();
        getPaint().getTextBounds(getText().toString(), 0, getText().length(), bound);
        int contentWidth = bound.width();
        return getLeft() + getWidth() / 2 + contentWidth / 2;
    }

    @Override
    public int getContentBottom() {
        Paint.FontMetrics metrics = getPaint().getFontMetrics();
        float contentHeight = metrics.bottom - metrics.top;
        return (int) (getHeight() / 2 + contentHeight / 2);
    }

    @Override
    public void setTextSize(float size) {
        textSize = size;
        super.setTextSize(size);
    }

    public void setSelectTextSize(float size){
        selectTextSize = size;
    }

    public int getSelectedColor() {
        return mSelectedColor;
    }

    public void setSelectedColor(int selectedColor) {
        mSelectedColor = selectedColor;
    }

    public int getNormalColor() {
        return mNormalColor;
    }

    public void setNormalColor(int normalColor) {
        mNormalColor = normalColor;
    }
}
