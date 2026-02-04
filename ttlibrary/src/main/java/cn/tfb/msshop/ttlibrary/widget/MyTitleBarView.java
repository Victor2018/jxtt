package cn.tfb.msshop.ttlibrary.widget;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;


/**
 * 自定义bar
 * <p>  author：ajy on 2017/7/28  </p>
 */

public class MyTitleBarView extends RelativeLayout {

    private View view;       //自定内容标题

    private int barHeight;   //bar高度
    private int barWidth;       //bar宽度
    private int titleSize;      //标题文字大小
    private int titleColor;     //标题文字颜色
    private String titleText;   //标题文字

    private boolean isBold; //是否加粗

    private int leftImgPadding;
    private int rightImgPadding;
    private int rightTvSize;      //右侧文字大小
    private ColorStateList rightTvColor;     //右侧文字颜色
    private String rightTvString;     //右侧文字
    private int rightTvPadding;

    private Drawable leftImgDraw;      //左侧图片
    private Drawable rightImgDraw;      //右侧图片

    private OnClickListener leftClick;      //左侧图片点击事件
    private OnClickListener rightImgClick;  //右侧图片点击事件
    private OnClickListener rightTvClick;   //右侧文字点击事件

    private ImageView leftImg;
    private TextView title;
    private TextView rightTv;
    private ImageView rightImg;

    private Drawable foregroundDraw;


    public MyTitleBarView(Context context) {
        this(context,null);
    }

    public MyTitleBarView(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public MyTitleBarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedArray ta = getContext().obtainStyledAttributes(attrs, R.styleable.MyTitleBarView);
        initData(ta);
        setView();
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public MyTitleBarView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        TypedArray ta = getContext().obtainStyledAttributes(attrs,R.styleable.MyTitleBarView,defStyleAttr,defStyleRes);
        initData(ta);
        setView();
    }


    /**
     * 初始化数据
     */
    private void initData(TypedArray ta) {
        barHeight = ta.getDimensionPixelSize(R.styleable.MyTitleBarView_bar_height,dip2ps(44));
        barHeight = barHeight<dip2ps(44)?dip2ps(44):barHeight;
//        titleSize = ta.getDimensionPixelSize(R.styleable.Bar_title_size,sp2px(16));
        titleSize =  ta.getDimensionPixelSize(R.styleable.MyTitleBarView_title_size,sp2px(16));
        titleColor = ta.getColor(R.styleable.MyTitleBarView_title_color,0x000000);
        titleText = ta.getString(R.styleable.MyTitleBarView_title_text);
        isBold = ta.getBoolean(R.styleable.MyTitleBarView_title_bold,false);
        rightTvSize = ta.getDimensionPixelSize(R.styleable.MyTitleBarView_righttv_size,sp2px(14));
        rightTvColor = ta.getColorStateList(R.styleable.MyTitleBarView_righttv_color);
        rightTvString = ta.getString(R.styleable.MyTitleBarView_righttv_text);
        rightImgDraw = ta.getDrawable(R.styleable.MyTitleBarView_right_img);
        leftImgDraw = ta.getDrawable(R.styleable.MyTitleBarView_left_img);
        rightImgPadding = ta.getDimensionPixelSize(R.styleable.MyTitleBarView_rightimg_padding,dip2ps(10));
        leftImgPadding = ta.getDimensionPixelSize(R.styleable.MyTitleBarView_leftimg_padding,dip2ps(10));
        rightTvPadding = ta.getDimensionPixelSize(R.styleable.MyTitleBarView_righttv_padding,dip2ps(5));
        foregroundDraw = ta.getDrawable(R.styleable.MyTitleBarView_img_foreground);
        ta.recycle();
    }
    //设置View
    private void setView() {
        title = new TextView(getContext());
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, barHeight);
        lp.addRule(CENTER_HORIZONTAL);
        title.setLayoutParams(lp);
        title.setTextSize(px2sp(titleSize));
        title.setTextColor(titleColor);
        title.setText(titleText == null?"":titleText+"");
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setMaxLines(1);
        title.setMaxWidth(dip2ps(240));
        title .setTypeface(Typeface.defaultFromStyle(isBold?Typeface.BOLD:Typeface.NORMAL));
        addView(title);

        leftImg = new ImageView(getContext());
        lp = new LayoutParams(barHeight,barHeight);
        lp.addRule(ALIGN_PARENT_LEFT);
        leftImg.setPadding(leftImgPadding,leftImgPadding,leftImgPadding,leftImgPadding);
        leftImg.setLayoutParams(lp);
        leftImg.setVisibility(leftImgDraw == null?GONE:VISIBLE);
        if (leftImgDraw != null) leftImg.setImageDrawable(leftImgDraw);
        leftImg.setOnClickListener(leftClick);

        addView(leftImg);

        rightImg = new ImageView(getContext());
        lp = new LayoutParams(barHeight,barHeight);
        lp.addRule(ALIGN_PARENT_RIGHT);
        rightImg.setLayoutParams(lp);
        rightImg.setPadding(rightImgPadding,rightImgPadding,rightImgPadding,rightImgPadding);
        rightImg.setVisibility(rightImgDraw == null?GONE:VISIBLE);
        if (rightImgDraw !=null) rightImg.setImageDrawable(rightImgDraw);
        rightImg.setOnClickListener(rightImgClick);
        addView(rightImg);

        rightTv = new TextView(getContext());
        lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.addRule(CENTER_VERTICAL);
        lp.addRule(ALIGN_PARENT_RIGHT);
        rightTv.setLayoutParams(lp);
        rightTv.setPadding(rightTvPadding,rightTvPadding,rightTvPadding,rightTvPadding);
        rightTv.setVisibility(!TextUtils.isEmpty(rightTvString) && rightImgDraw==null?VISIBLE:GONE);
        rightTv.setText(rightTvString+"");
        rightTv.setGravity(Gravity.CENTER);
        rightTv.setTextSize(px2sp(rightTvSize));
        if (rightTvColor!=null)
        rightTv.setTextColor(rightTvColor);
        rightTv.setMaxLines(1);
        addView(rightTv);

        setForeground();
    }


    private void setForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            leftImg.setForeground(foregroundDraw);
            rightImg.setForeground(foregroundDraw);
            rightTv.setForeground(foregroundDraw);
        }
    }


    /**
     * 设置默认文字标题  带返回按钮
     * @param activity
     */
    public void init(final Activity activity){
        setLeftImgVisibility(true);
        setLeftClick(new OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.finish();
                inputMethodService();
            }
        });
    }



    /**
     * 设置默认标题  带返回按钮
     * @param title
     * @param activity
     */
    public void init(String title, final Activity activity){
        setTitleText(title);
        setLeftImgVisibility(true);
        setLeftClick(new OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.finish();
                inputMethodService();
            }
        });
    }

    /**
     * 设置标题  仅显示标题
     * @param title
     */
    public void init(String title){
        setTitleText(title);
        setLeftImgVisibility(false);
        setRightImgVisibility(false);
        setRightTvVisiblity(false);
    }

    /**
     * 设置标题   显示标题和左侧按钮
     * @param title
     * @param leftImgRes
     * @param leftClick
     */
    public void init(String title, int leftImgRes, OnClickListener leftClick){
        setTitleText(title);
        setLeftImgDrawRes(leftImgRes);
        setLeftImgVisibility(true);
        setLeftClick(leftClick);
    }


    /**
     * 设置标题  带左侧按钮 定义左侧按钮样式
     * @param title
     * @param leftClick
     */
    public void init(String title, OnClickListener leftClick){
        setTitleText(title);
        setLeftImgVisibility(true);
        setLeftClick(leftClick);
    }




    /**
     * 设置标题  显示标题和右侧按钮
     * @param title
     * @param rightImgRes
     * @param rightClick
     * @param isShowLeft  是否显示左侧按钮
     * @param activity
     */
    public void init(String title, int rightImgRes, OnClickListener rightClick, boolean isShowLeft, final Activity activity){
        setTitleText(title);
        if (isShowLeft){
            setLeftImgVisibility(true);
            setLeftClick(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.finish();
                    inputMethodService();
                }
            });
        }
        setRightImgDrawRes(rightImgRes);
        setRightImgVisibility(true);
        setRightImgClick(rightClick);
    }


    /**
     * 设置仅显示标题和右侧按钮
     * @param title
     * @param rightImgRes
     * @param rightClick
     * @param isShowLeft
     */
    public void init(String title, int rightImgRes, OnClickListener rightClick, boolean isShowLeft){
        setTitleText(title);
        setLeftImgVisibility(false);
        setRightImgDrawRes(rightImgRes);
        setRightImgVisibility(true);
        setRightImgClick(rightClick);
    }


    /**
     * 设置标题   显示标题和右侧文字按钮
     * @param title
     * @param rightTvClick
     * @param isShowLeft   是否显示左侧按钮
     * @param activity
     */
    public void init(String title, String rightTvString, OnClickListener rightTvClick, boolean isShowLeft, final Activity activity){
        setTitleText(title);
        if (isShowLeft){
            setLeftImgVisibility(true);
            setLeftClick(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.finish();
                    inputMethodService();
                }
            });
        }
        setRightTvString(rightTvString);
        setRightTvVisiblity(true);
        setRightTvClick(rightTvClick);
    }

    /**
     * 设置Bar 填充透明状态栏
     * @param activity
     */
    public void setStateBarTran(Activity activity){
        setWidgetSize(this, getContext().getResources().getDisplayMetrics().widthPixels, barHeight + getStatusBarHeight(activity));
        this.setPadding(0, getStatusBarHeight(activity), 0, 0);
    }

    /**
     * 设置内部空间
     * @param view
     */
    public void setView(View view) {
        this.view = view;
        if (this.view!=null){
            removeAllViews();
            title = null;
            leftImg = null;
            rightImg = null;
            rightTv = null;
            addView(this.view);
        }
    }

    /**
     * 设置Bar高度
     * @param barHeight
     */
    public void setBarHeight(int barHeight) {
        this.barHeight = barHeight;
        postInvalidate();
    }

    /**
     * 设置Bar宽度
     * @param barWidth
     */
    public void setBarWidth(int barWidth) {
        this.barWidth = barWidth;
        postInvalidate();
    }

    public void setBarHeightDp(int barHeightDp) {
        setBarHeight(dip2ps(barHeightDp));
    }

    public void setBarWidthDp(int barWidthDp) {
        setBarWidth(dip2ps(barWidthDp));
    }

    public void setTitleSize(int titleSize) {
        this.titleSize = titleSize;
        if (title!=null)
        title.setTextSize(this.titleSize);
    }

    public void setTitleColor(int titleColor) {
        this.titleColor = titleColor;
        if (title!=null)
        title.setTextColor(this.titleColor);
    }

    public void settitleColorRes(int colorRes){
        setTitleColor(ContextCompat.getColor(getContext(),colorRes));
    }

    public void setTitleText(String titleText) {
        this.titleText = titleText;
        if (title!=null){
            title.setText(this.titleText);
            title.setVisibility(VISIBLE);
        }
    }

    public void setLeftImgPadding(int leftImgPadding) {
        this.leftImgPadding = leftImgPadding;
        if (leftImg!=null) leftImg.setPadding(this.leftImgPadding,this.leftImgPadding,this.leftImgPadding,this.leftImgPadding);
    }

    public void setLeftImgPaddingDp(int dp){
        setLeftImgPadding(dip2ps(dp));
    }

    public void setRightImgPadding(int rightImgPadding) {
        this.rightImgPadding = rightImgPadding;
        if (rightImg!=null) rightImg.setPadding(this.rightImgPadding,this.rightImgPadding,this.rightImgPadding,this.rightImgPadding);
    }


    public void setRightImgPaddingDp(int dp) {
        setRightImgPadding(dip2ps(dp));
    }

    public void setRightTvSize(int rightTvSize) {
        this.rightTvSize = rightTvSize;
        if (rightTv !=null) rightTv.setTextSize(this.rightTvSize);
    }

    public void setRightTvColor(ColorStateList rightTvColor) {
        this.rightTvColor = rightTvColor;
        if (rightTv!=null && rightTvColor!=null) rightTv.setTextColor(this.rightTvColor);
    }

    public void setRightTvColorRes(int colorRes){
        setRightTvColor(ContextCompat.getColorStateList(getContext(),colorRes));
    }

    public void setRightTvString(String rightTvString) {
        this.rightTvString = rightTvString;
        if (rightTv!=null){
            rightTv.setVisibility(rightImgDraw == null?VISIBLE:GONE);
            rightTv.setText(this.rightTvString);
        }
    }

    public void setRightTvPadding(int rightTvPadding) {
        this.rightTvPadding = rightTvPadding;
        if (rightTv!=null) rightImg.setPadding(this.rightTvPadding,this.rightTvPadding,this.rightTvPadding,this.rightTvPadding);
    }

    public void setrightTvPaddingDp(int dp){
        setRightTvPadding(dip2ps(dp));
    }

    public void setLeftImgDraw(Drawable leftImgDraw) {
        this.leftImgDraw = leftImgDraw;
        if (leftImg!=null){
            leftImg.setVisibility(this.leftImgDraw ==null?GONE:VISIBLE);
            if (this.leftImgDraw!=null) leftImg.setImageDrawable(this.leftImgDraw);
        }
    }

    public void setLeftImgDrawRes(int resId){
        setLeftImgDraw(ContextCompat.getDrawable(getContext(),resId));
    }


    public void setRightImgDraw(Drawable rightImgDraw) {
        this.rightImgDraw = rightImgDraw;
        if (rightImg!=null){
            rightImg.setVisibility(this.rightImgDraw ==null?GONE:VISIBLE);
            if (this.rightImgDraw!=null) rightImg.setImageDrawable(this.rightImgDraw);
        }
    }


    public void setRightImgDrawRes(int  resId) {
        setRightImgDraw(ContextCompat.getDrawable(getContext(),resId));
    }

    public void setLeftClick(OnClickListener leftClick) {
        this.leftClick = leftClick;
        if (leftImg!=null) leftImg.setOnClickListener(this.leftClick);
    }

    public void setRightImgClick(OnClickListener rightImgClick) {
        this.rightImgClick = rightImgClick;
        if (rightImg!=null) rightImg.setOnClickListener(this.rightImgClick);
    }

    public void setRightTvClick(OnClickListener rightTvClick) {
        this.rightTvClick = rightTvClick;
        if (rightTv!=null) rightTv.setOnClickListener(this.rightTvClick);
    }

    public void setRightTvEnabed(boolean enaled){
        if (rightTv!=null)
            rightTv.setEnabled(enaled);
    }

    public void setTitleVisibility(boolean visibility){
        if (title!=null)
        title.setVisibility(visibility?VISIBLE:GONE);
    }

    public void setLeftImgVisibility(boolean visibility){
        if (leftImg!=null) leftImg.setVisibility(visibility?VISIBLE:GONE);
    }

    public void setRightImgVisibility(boolean visibility){
        if (rightImg!=null) rightImg.setVisibility(visibility?VISIBLE:GONE);
    }

    public void setRightTvVisiblity(boolean visiblity){
        if (rightTv!=null) rightTv.setVisibility(visiblity?VISIBLE:GONE);
    }

    public TextView getRightTv() {
        return rightTv;
    }

    public TextView getTitle() {
        return title;
    }

    public ImageView getLeftImg() {
        return leftImg;
    }

    public ImageView getRightImg() {
        return rightImg;
    }

    private int dip2ps(int dp){
        float scale = getContext().getResources().getDisplayMetrics().density;
        return (int) (dp * scale + 0.5f);
    }

    private int px2sp(int px){
        float fontScale = getContext().getResources().getDisplayMetrics().scaledDensity;
        return (int) (px / fontScale + 0.5f);
    }

    private int sp2px(int sp){
        float fontScale = getContext().getResources().getDisplayMetrics().scaledDensity;
        return (int) (sp * fontScale +0.5f);
    }



    private void inputMethodService(){
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) return;
        if (false) {
            requestFocus();
            imm.showSoftInput(this, InputMethodManager.SHOW_FORCED);   //显示键盘
        } else {
            clearFocus();
            imm.hideSoftInputFromWindow(this.getWindowToken(), 0); //强制隐藏键盘
        }
    }

    /**
     * 设置控件的宽高
     * <P>View TextView RelativeLayout ScrollView均可使用
     *
     * @param width  不需设置width填0
     * @param height 不需设置height填0
     */
    private void setWidgetSize(@Nullable View view, int width, int height) {
        if (view == null) return;
        if (width > 0) view.getLayoutParams().width = width;
        if (height > 0) view.getLayoutParams().height = height;
        if (width > 0 || height > 0) view.setLayoutParams(view.getLayoutParams());
    }


    private int getStatusBarHeight(Activity activity) {
        int statusBarHeight = getStatusBarHeight2(activity);
        if (0 == statusBarHeight) {
            Class<?> localClass;
            try {
                localClass = Class.forName("com.android.internal.R$dimen");
                Object localObject = localClass.newInstance();
                int id = Integer.parseInt(localClass.getField("status_bar_height").get(localObject).toString());
                statusBarHeight = activity.getResources().getDimensionPixelSize(id);
            } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | IllegalArgumentException | SecurityException | NoSuchFieldException e) {
                e.printStackTrace();
            }
        }
        return statusBarHeight;
    }

    private int getStatusBarHeight2(Activity activity) {
        Rect rect = new Rect();
        activity.getWindow().getDecorView().getWindowVisibleDisplayFrame(rect);
        return rect.top;
    }
}
