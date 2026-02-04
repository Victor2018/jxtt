package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.support.v4.content.ContextCompat;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;


import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * @author AJY
 * @date 2019/3/6
 * @description 图片堆叠View
 */
public class FoldImageView extends ViewGroup {

    private int orientation = 0;

    private int foldSize;

    private int imageSize = 50;

    private int itemSize = 0;


    public FoldImageView(Context context) {
        this(context,null);
    }

    public FoldImageView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs,0);
    }

    public FoldImageView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs,R.styleable.FoldImageView,defStyleAttr,0));
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public FoldImageView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView(context.obtainStyledAttributes(attrs,R.styleable.FoldImageView,defStyleAttr,defStyleRes));
    }

    private void initView(TypedArray ta){
        foldSize = ta.getDimensionPixelSize(R.styleable.FoldImageView_foldSize,ScreenUtil.dip2px(5));
        imageSize = ta.getDimensionPixelSize(R.styleable.FoldImageView_imageSize,ScreenUtil.dip2px(20));
        orientation = ta.getInt(R.styleable.FoldImageView_android_orientation,0);
        ta.recycle();
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        // 循环所有子View
        for (int i=0; i<getChildCount(); i++) {
            View child = getChildAt(i);
            // 取出当前子View长宽
            int width = imageSize;
            int height = imageSize;

            int mLeft = 0;
            int mTop = 0;

            if (orientation == 1) { //垂直
                mLeft = getPaddingLeft();
                mTop = getPaddingTop()+(imageSize - foldSize) * i;
            }else{      //水平
                // 计算当前的mLeft和mTop值（r,b为传递进来的父View的mRight和mBottom值）
                mLeft = getPaddingLeft() + (imageSize - foldSize) * i;
                mTop = getPaddingTop();
            }
            // 调用layout并传递计算过的参数为子view布局
            child.layout(mLeft, mTop, mLeft + width, mTop + height);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = 0;
        int height = 0;
        for (int i = 0; i < getChildCount(); i++) {
            // 得到每个子View
            View child = getChildAt(i);
            // 测量每个子View的宽高
            measureChild(child, widthMeasureSpec, heightMeasureSpec);
            // 子view的宽和高

            // 当前子 view 实际占的宽
            int w = child.getMeasuredWidth();
            // 当前子View 实际占的高
            int h = child.getMeasuredHeight();
            if (orientation == 1){//垂直
                width = Math.max(width,w)+getPaddingLeft()+getPaddingRight();
                height = height+h-(i==0?0:foldSize)+getPaddingTop()+getPaddingBottom();
            }else{//水平
                width = width+w-(i==0?0:foldSize)+getPaddingLeft()+getPaddingRight();
                height = Math.max(height,h)+getPaddingTop()+getPaddingBottom();
            }
        }
        setMeasuredDimension(width,height);
    }

    public void setImages(List<String> imagePath,OnImgLoader imgLoader){
        removeAllViews();
        this.imgLoader = imgLoader;
        if (imagePath != null) {
            itemSize = imagePath.size();
            for (String s : imagePath) {
                ImageView view = new ImageView(getContext());
                view.setPadding(ScreenUtil.dip2px(1), ScreenUtil.dip2px(1), ScreenUtil.dip2px(1), ScreenUtil.dip2px(1));
                GradientDrawable drawable = new GradientDrawable();
                drawable.setCornerRadius(imageSize);
                drawable.setColor(ContextCompat.getColor(getContext(), R.color.color_ff6619));
                view.setBackground(drawable);
//            view.setImageResource(R.mipmap.tt_icon_base_user_pic);
                this.imgLoader.imgLoader(s, view);
                addView(view, imageSize, imageSize);
            }
        }
        requestLayout();
    }

    public void uploadImages(List<String> imagePath){
        setImages(imagePath,imgLoader);
    }

    private OnImgLoader imgLoader;

    public interface OnImgLoader{
        void imgLoader(String imagePath,ImageView view);
    }

}
