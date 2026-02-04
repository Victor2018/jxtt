package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;


/**
 * @author AJY
 * @date 2019/6/14
 * @description
 */
public class SameSpacingLayout extends ViewGroup {
    private int spacingSize;
    private int lineSpacing = 20;
    private List<Integer> widthList = new ArrayList<>();
    private List<Integer> heightList = new ArrayList<>();

    private int goneViewCount = 0;

    public SameSpacingLayout(Context context) {
        this(context,null);
    }

    public SameSpacingLayout(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs,0);
    }

    public SameSpacingLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs,R.styleable.SameSpacingLayout,defStyleAttr,0));
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public SameSpacingLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView(context.obtainStyledAttributes(attrs,R.styleable.SameSpacingLayout,defStyleAttr,defStyleRes));
    }


    private void initView(TypedArray ta){
        spacingSize = ta.getInt(R.styleable.SameSpacingLayout_spacingSize,0);
        lineSpacing = ta.getDimensionPixelSize(R.styleable.SameSpacingLayout_same_lineSpacing,20);
        ta.recycle();
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        if (spacingSize >0 ){
            int goneViewCount = 0;
            double spacing = 0;
            int left = (int) spacing;
            int top = getPaddingTop();

            double bottomRowSpacing = 0;

            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);

                if (v.getVisibility() == GONE){
                    goneViewCount++;
                    continue;
                }

                int maxRow = (getChildCount()-this.goneViewCount)/spacingSize;
                int row  = (i-goneViewCount)/spacingSize;
                int column = (i-goneViewCount)%spacingSize;
                if (row == maxRow && column == 0){
                    int s = 0;
                    for (int i1 = i; i1 < getChildCount(); i1++) {
                        if (getChildAt(i1).getVisibility() !=GONE){
                            s++;
                        }
                    }
                    spacing = (getWidth()-widthList.get(row)/(double)s*spacingSize)  / (double) (spacingSize + 1);
                    bottomRowSpacing = spacing;
                }else if (row == maxRow){
                    spacing = bottomRowSpacing;
                }else {
                    spacing = (getWidth() - widthList.get(row)) / (double) (spacingSize + 1);
                }
                if (column == 0){
                    left = (int) spacing;
                    if (row>0){
                        top += heightList.get(row-1)+lineSpacing;
                    }
                }

                int width = v.getMeasuredWidth();
                int height = v.getMeasuredHeight();
                v.layout(left,top,left = left+width,top+height);
                left+=spacing;
            }
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        measureChildren(widthMeasureSpec,heightMeasureSpec);
        if (spacingSize == 0){
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int childCount =  getChildCount();

//        if ()
        int goneViewCount = 0;

        int maxWidth = 0;

        int rowWidth = 0;
        widthList.clear();
        heightList.clear();

        for (int i = 0; i < childCount; i++) {
            View view = getChildAt(i);
            if (view.getVisibility() == GONE){
                goneViewCount++;
                if (i == childCount-1) {
                    widthList.add(rowWidth);
                    maxWidth = Math.max(maxWidth,rowWidth);
                    rowWidth = 0;
                }
                continue;
            }

            int row = (i-goneViewCount)/spacingSize;    //第几行
            int column = (i-goneViewCount)%spacingSize; //第几列
            rowWidth += view.getMeasuredWidth();
            if (column == spacingSize-1 || i == childCount-1){
                widthList.add(rowWidth);
                maxWidth = Math.max(maxWidth,rowWidth);
                rowWidth = 0;
            }
        }


        if (widthMode == MeasureSpec.AT_MOST){
            maxWidth = maxWidth+getPaddingLeft()+getPaddingRight();
        }else if (widthMode == MeasureSpec.EXACTLY){
            maxWidth = width;
        }

        int totalHeight = 0;
        int columnHeight = 0;
        goneViewCount = 0;

        for (int i = 0; i < childCount; i++) {
            View view = getChildAt(i);
            if (view.getVisibility() == GONE){
                goneViewCount++;
                if (i == childCount-1){
                    heightList.add(columnHeight);
                    if (totalHeight>0 && columnHeight>0) {
                        totalHeight += (lineSpacing+columnHeight);
                    }else{
                        totalHeight += columnHeight;
                    }
                    columnHeight = 0;
                }
                continue;
            }

            int row = (i-goneViewCount)/spacingSize;    //第几行
            int column = (i-goneViewCount)%spacingSize; //第几列
            columnHeight = Math.max(columnHeight,view.getMeasuredHeight());
            if (column == spacingSize-1 || i == childCount-1){
                heightList.add(columnHeight);
                if (totalHeight>0) {
                    totalHeight += (lineSpacing+columnHeight);
                }else{
                    totalHeight += columnHeight;
                }
                columnHeight = 0;
            }
        }
        this.goneViewCount = goneViewCount;

        if (heightMode == MeasureSpec.AT_MOST){
            totalHeight = totalHeight+getPaddingTop()+getPaddingBottom();
        }else{
            totalHeight = height;
        }
        setMeasuredDimension(maxWidth,totalHeight);
    }
}
