package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.database.DataSetObserver;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Adapter;
import android.widget.BaseAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;

public class FlowView extends ViewGroup {


    private int columnsSpacing;
    private int lineSpacing;

    private int maxSize;

    private int maxLine;


    /**
     * 储存所有的view 按行记录
     */
    private List<List<View>> mAllViews = new ArrayList<List<View>>();
    /**
     * 记录每一行的高度
     */
    private List<Integer> mLineHeight = new ArrayList<Integer>();
    private String TAG = "TAG";

    public FlowView(Context context, AttributeSet attrs,
                    int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        init(context.obtainStyledAttributes(attrs,R.styleable.FlowView));
    }

    public FlowView(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public FlowView(Context context) {
        this(context,null);
    }


    private void init(TypedArray ta){
        lineSpacing = ta.getDimensionPixelSize(R.styleable.FlowView_lineSpacing,20);
        columnsSpacing = ta.getDimensionPixelSize(R.styleable.FlowView_columnSpacing,20);
        maxSize = ta.getInt(R.styleable.FlowView_maxSize,0);
        maxLine = ta.getInt(R.styleable.FlowView_maxLine,Integer.MAX_VALUE);
        ta.recycle();
    }



    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // 置空 view 容器 和 lineHeight 容器  重新赋值
        //因为OnMeasure方法会走两次，第一次是实例化这个对象的时候高度和宽度都是0
        //之后走了OnSizeChange()方法后 又走了一次OnMeasure，所以要把第一次加进去的数据清空。
        mAllViews.clear();
        mLineHeight.clear();
        //得到上级容器为其推荐的宽高和计算模式
        int specWidthMode = MeasureSpec.getMode(widthMeasureSpec);
        int specHeighMode = MeasureSpec.getMode(heightMeasureSpec);
        int specWidthSize = MeasureSpec.getSize(widthMeasureSpec);
        int specHeighSize = MeasureSpec.getSize(heightMeasureSpec);
        // 计算出所有的 child 的 宽和高
//      measureChildren(specWidthSize, specHeighSize);
        // 记录如果是 warp_content 是设置的宽和高

        int conWidth = specWidthSize-getPaddingLeft()-getPaddingRight();

        int width = 0;
        int height = 0;
        // 得到子view的个数
        int cCount = getChildCount();
        if (maxSize>0 && maxSize<cCount)
            cCount = maxSize;

        /**
         * 记录每一行的宽度，width不断取最大宽度
         */
        int lineWidth = 0;
        /**
         * 每一行的高度，累加至height
         */
        int lineHeight = 0;


        int cWidth = 0;
        int cheight = 0;

        // 存储每一行所有的childView
        List<View> lineViews = new ArrayList<View>();

        for (int i = 0; i < cCount; i++) {
            // 得到每个子View
            View child = getChildAt(i);
            // 测量每个子View的宽高
            measureChild(child, widthMeasureSpec, heightMeasureSpec);
            // 当前子view的lp
            LayoutParams lp =  child.getLayoutParams();
            // 子view的宽和高

            // 当前子 view 实际占的宽
            cWidth = child.getMeasuredWidth();
            // 当前子View 实际占的高
            cheight = child.getMeasuredHeight();
            lineHeight = cheight;
            // 需要换行
            if ((lineWidth>0?lineWidth+columnsSpacing:lineWidth) + cWidth > conWidth) {
                width = Math.max(lineWidth, cWidth);// 取最大值
                lineWidth = cWidth; // 开启新行的时候重新累加width
                // 开启新行时累加 height
//              lineHeight = cheight; // 记录下一行的高度
                if (mAllViews.size()>=maxLine) break;
                mAllViews.add(lineViews);
                mLineHeight.add(cheight);
                lineViews = new ArrayList<>();
                // 换行的时候把该 view 放进 集合里
                lineViews.add(child);// 这个  view(child) 是下一行的第一个view
                if (mAllViews.size() == maxLine){
                    height += cheight;
                }else {
                    height += cheight + lineSpacing; //每个View高度是一样的，直接累加
                }
//                Log.e("需要换行", "hight--" + height);
//                Log.e("onMeasure", "AllViews.size()  --  > " + mAllViews.size());
            } else {
                // 不需要换行
                lineWidth =(lineWidth>0?lineWidth+columnsSpacing:lineWidth)+ cWidth;//
//                Log.e("不需要换行", "hight--" + height);
                // 不需要换行时 把子View add 进集合
                lineViews.add(child);
            }

        }
        // 循环结束后 把最后一行内容add进集合中
        if (mAllViews.size()<maxLine) {
            width = Math.max(lineWidth, cWidth);
            height += cheight;
            mLineHeight.add(lineHeight); // 记录最后一行
            mAllViews.add(lineViews);
        }
        // MeasureSpec.EXACTLY 表示设置了精确的值
        // 如果 mode 是 MeasureSpec.EXACTLY 时候，则不是 warp_content 用计算来的值，否则则用上级布局分给它的值
        setMeasuredDimension(
                specWidthMode == MeasureSpec.EXACTLY ? specWidthSize : width+getPaddingLeft()+getPaddingRight(),
                specHeighMode == MeasureSpec.EXACTLY ? specHeighSize : height+getPaddingLeft()+getPaddingRight()
        );
//        Log.e("onMeasure", "mAllViews.size() -- > " + mAllViews.size() + "   mLineHeight.size() -- > " + mLineHeight.size() + "Height -- > " + height);
    }

    /**
     * 所有childView的位置的布局
     */
    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        // 当前行的最大高度
        int lineHeight = 0;
        // 存储每一行所有的childView
        List<View> lineViews = new ArrayList<View>();
        int left = getPaddingLeft();
        int top = getPaddingTop();
        // 得到总行数
        int lineNums = mAllViews.size();
        for (int i = 0; i < lineNums; i++) {
            // 每一行的所有的views
            lineViews = mAllViews.get(i);
            // 当前行的最大高度
            lineHeight = mLineHeight.get(i);

//            Log.e("onLayout", "第" + i + "行 ：" + lineViews.size() + "-------lineHeight" + lineHeight);

            // 遍历当前行所有的View
            for (int j = 0; j < lineViews.size(); j++) {
                View child = lineViews.get(j);
                if (child.getVisibility() == View.GONE) {
                    continue;
                }
                LayoutParams lp =  child.getLayoutParams();

                //计算childView的left,top,right,bottom
                int lc = left ;
                int tc = top;
                int rc = lc + child.getMeasuredWidth();
                int bc = tc + child.getMeasuredHeight();

                child.layout(lc, tc, rc, bc);

                left += child.getMeasuredWidth() +columnsSpacing;
            }
            left = getPaddingLeft();
            top += lineHeight+lineSpacing;
        }
//        Log.v("onLayout", "onLayout   mAllViews.size() -- > " + mAllViews.size() + "   mLineHeight.size() -- > " + mLineHeight.size());
    }


    /**
     * 这个一定要设置，否则会包强转错误
     * 设置它支持 marginLayoutParams
     */
    @Override
    public LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new MarginLayoutParams(getContext(), attrs);
    }

    private BaseAdapter mAdapter;

    public void setAdapter(BaseAdapter adapter) {
        this.mAdapter = adapter;
        this.mAdapter.registerDataSetObserver(observer);
        initAdapter();
    }

    public void clearAll(){
        this.mAdapter = null;
        removeAllViews();
        requestLayout();
    }

    private void initAdapter(){
        removeAllViews();
        for (int i = 0; i < mAdapter.getCount(); i++) {
            final View view = mAdapter.getDropDownView(i, FlowView.this, FlowView.this);
            final int finalI = i;
            view.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener!=null) listener.onItemClick(FlowView.this,view, finalI);
                }
            });
            addView(view);
        }
        requestLayout();
    }

    private DataSetObserver observer = new DataSetObserver() {
        @Override
        public void onChanged() {
            super.onChanged();
            initAdapter();
        }

        @Override
        public void onInvalidated() {
            super.onInvalidated();
            invalidate();
        }
    };

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener){
        this.listener = listener;
    }

    public interface OnItemClickListener{
        void onItemClick(FlowView flowView, View view, int position);
    }
}
