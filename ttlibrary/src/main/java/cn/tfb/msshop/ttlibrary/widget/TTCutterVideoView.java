package cn.tfb.msshop.ttlibrary.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.widget.Scroller;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.common.utils.ScreenUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * 视频时间剪辑轴
 */
public class TTCutterVideoView extends View {

    private static final int STATUS_NONE = 0;
    private static final int STATUS_LEFT = 1;
    private static final int STATUS_RIGHT = 2;

    private static final int SEEK_TOLERANCE = 10;

    private VelocityTracker mVelocityTracker;   //速度计算器

    private int itemWidth;                      //时间轴上缩略图宽度
    private int itemHeight;                     //时间轴上缩略图高度
    private int itemSize;                       //时间轴上缩略图数量
    private int seekWidth;                      //剪辑拖动框宽度
    private int seekHeight;                     //剪辑拖动框高度
    private int lineColor;                      //剪辑框上下两条横线颜色
    private int lineHeight;                     //剪辑框上下两条横线高度
    private boolean showBottomValue;            //是否显示底部文字
    private int bottomValueSize;                //底部文字大小
    private int bottomValueColor;               //底部文字颜色
    private int bottomValuePadding;             //底部文字与时间轴间距

    private long maxCutterTime = 30*1000+499;       //最长剪辑时间
    private long minCutterTime = 3*1000+100;        //最小剪辑时间

    private int maxCutterWidth;                 //两个剪辑拖动按钮之间最大宽度
    private int minCutterWidth;                 //最小宽度

    private Drawable leftSeek;                  //左侧剪辑拖动框Drawable

    private Drawable rightSeek;                 //右侧剪辑拖动框Drawable

    private List<Bitmap> list;                  //时间轴上缩略图列表

    private Paint paint;

    private int maxScrollX;                     //最大可滑动宽度

    private long videoDuration = 10 * 1000;     //视频时长

    private double ratio;

    private long startCutterTime;               //剪辑开始时间

    private long endCutterTime;                 //剪辑结束时间

    private int startCutter;                    //剪辑框开始的位置

    private int endCuutter;                     //剪辑框结束的位置

    private int touchStatus = STATUS_NONE;

    private Scroller scroller;

    private boolean isFinish;

    private TextPaint mTextPaint;

    public TTCutterVideoView(Context context) {
        this(context, null);
    }

    public TTCutterVideoView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TTCutterVideoView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context.obtainStyledAttributes(attrs, R.styleable.TTCutterVideoView, defStyleAttr, 0));
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public TTCutterVideoView(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView(context.obtainStyledAttributes(attrs, R.styleable.TTCutterVideoView, defStyleAttr, defStyleRes));
    }

    private void initView(TypedArray ta) {
        itemWidth = ta.getDimensionPixelSize(R.styleable.TTCutterVideoView_itemWidth, 90);
        itemHeight = ta.getDimensionPixelSize(R.styleable.TTCutterVideoView_itemHeight, 160);
        itemSize = ta.getInt(R.styleable.TTCutterVideoView_itemSize, 0);
        seekWidth = ta.getDimensionPixelSize(R.styleable.TTCutterVideoView_seekWidth, 20);
        seekHeight = ta.getDimensionPixelSize(R.styleable.TTCutterVideoView_seekHeight, 90);
        lineColor = ta.getColor(R.styleable.TTCutterVideoView_seekLineColor, 0xffffff);
        lineHeight = ta.getDimensionPixelSize(R.styleable.TTCutterVideoView_seekLineHeight, 5);
        leftSeek = ta.getDrawable(R.styleable.TTCutterVideoView_leftSeek);
        rightSeek = ta.getDrawable(R.styleable.TTCutterVideoView_rightSeek);
        showBottomValue = ta.getBoolean(R.styleable.TTCutterVideoView_showBottomValue,false);
        bottomValueSize = ta.getDimensionPixelSize(R.styleable.TTCutterVideoView_bottomValueSize, (int) ScreenUtils.sp2px(getContext(),12));
        bottomValueColor = ta.getColor(R.styleable.TTCutterVideoView_bottomValueColor,Color.WHITE);
        bottomValuePadding = ta.getDimensionPixelOffset(R.styleable.TTCutterVideoView_bottomValuePadding, (int) ScreenUtils.dp2px(getContext(),2));
        ta.recycle();
        scroller = new Scroller(getContext());
        maxScrollX = itemSize * itemWidth;
        startCutter = 0;
        endCuutter = maxScrollX;

        mTextPaint = new TextPaint();
        mTextPaint.setTextSize(bottomValueSize);
        mTextPaint.setAntiAlias(true);//设置抗锯齿
        mTextPaint.setColor(bottomValueColor);
        mTextPaint.setTextAlign(Paint.Align.CENTER);

        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(lineColor);
    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        //测量宽高

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);

        if (widthMode == MeasureSpec.AT_MOST) {
            width = getPaddingLeft() + getPaddingRight() + itemWidth * itemSize + seekWidth * 2;
        }

        if (heightMode == MeasureSpec.AT_MOST) {
            height = getPaddingTop() + getPaddingBottom() + Math.max(seekHeight,itemHeight);
            if (showBottomValue){
                height = (int) (height +(Math.abs(mTextPaint.descent()) + Math.abs(mTextPaint.ascent())+bottomValuePadding)*2);
            }
        }
        setMeasuredDimension(width, height);
    }

    @SuppressLint("DrawAllocation")
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (list != null)
            for (int i = 0; i < list.size(); i++) {
                int w = list.get(i).getWidth();
                int h = list.get(i).getHeight();

                double zoom;
                if (w > h) {
                    zoom = (double) h / (double) itemHeight;
                } else {
                    zoom = (double) w / (double) itemWidth;
                }
                double minH = (int) (zoom * itemHeight);
                double minW = (int) (zoom * itemWidth);

                double startW = (w - minW) / 2;
                double startH = (h - minH) / 2;
                if (isFinish) {
                    return;
                }
                //绘制缩量图
                try {
                    canvas.drawBitmap(list.get(i), new Rect((int) startW, (int) startH, (int) (startW + minW), (int) (startH + minH)), new Rect(getWidth() / 2 + itemWidth * i, (getHeight()-itemHeight)/2, getWidth() / 2 + itemWidth * (i + 1), (getHeight()+itemHeight)/2), paint);
                }catch (Exception e){
                    return;
                }
            }

        if (leftSeek != null) {
            //绘制左侧拖动按钮
            leftSeek.setBounds(getWidth() / 2 - seekWidth+startCutter, (getHeight() - seekHeight)/2, getWidth() / 2+startCutter, (getHeight() + seekHeight)/2);
            leftSeek.draw(canvas);
        }
        if (rightSeek != null) {
            //绘制右侧拖动按钮
            rightSeek.setBounds(getWidth() / 2 + endCuutter, (getHeight() - seekHeight)/2, getWidth() / 2 + endCuutter + seekWidth, (getHeight() + seekHeight)/2);
            rightSeek.draw(canvas);
        }
        //绘制剪辑框上下两条横线
        canvas.drawRect(getWidth() / 2+startCutter, (getHeight() - seekHeight)/2, getWidth() / 2 + endCuutter, (getHeight() - seekHeight)/2 + lineHeight, paint);
        canvas.drawRect(getWidth() / 2+startCutter, (getHeight() + seekHeight)/2 - lineHeight, getWidth() / 2 + endCuutter, (getHeight() + seekHeight)/2, paint);

        if (showBottomValue){
            int textY = (int) ((getHeight() + seekHeight)/2 + bottomValuePadding+ Math.abs(mTextPaint.descent()) + Math.abs(mTextPaint.ascent()));
            if (leftSeek!=null){
                int textX = (leftSeek.getBounds().left+ leftSeek.getBounds().right)/2;
                canvas.drawText(getFormatCutterTime(getStartCutterTime()),textX,textY,mTextPaint);
            }
            if (rightSeek !=null){
                int textX = (rightSeek.getBounds().left+ rightSeek.getBounds().right)/2;
                canvas.drawText(getFormatCutterTime(getEndCutterTime()),textX,textY,mTextPaint);
            }
        }
    }

    int downX;          //按下时X坐标

    int oldScrollX;     //已滑动的X距离

    int pointId;        //按下点的ID；

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        try {
            //初始化速度监听器
            if (mVelocityTracker == null) {
                mVelocityTracker = VelocityTracker.obtain();
            }
            mVelocityTracker.addMovement(event);

            int index = event.getActionIndex();

            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (scroller.computeScrollOffset()) {
                        scroller.abortAnimation();
                    }
                    //判断按下的点是否在剪辑拖动按钮上
                    inSeekBar(event.getX(index),event.getY(index));

                    //初始化按下的第一个点的信息
                    pointId = event.getPointerId(index);
                    downX = (int) event.getX(index);
                    oldScrollX = getScrollX();

                    if (onTimeSeek != null) onTimeSeek.onDownSeek();
//                Log.e("手指按下", "pointId:" + pointId + " pointIndex:" + index + " " + event.toString());
                    break;
                case MotionEvent.ACTION_MOVE:       //滑动，滑动不会返回触发事件的点的ID
                    if (touchStatus == STATUS_NONE) {
                        //滑动时间轴
                        int thisMoveX = (int) (downX - event.getX(event.findPointerIndex(pointId)));
                        if (thisMoveX + oldScrollX < 0) {
                            thisMoveX = -oldScrollX;
                        }
                        if (thisMoveX + oldScrollX > maxScrollX) {
                            thisMoveX = maxScrollX - oldScrollX;
                        }
                        scrollTo(thisMoveX + oldScrollX, 0);
                        seekTime(thisMoveX + oldScrollX);
                    }else if (touchStatus == STATUS_LEFT){
                        //滑动左侧剪辑按钮
                        startCutter -= (downX - (int) event.getX(event.findPointerIndex(pointId)));
                        downX = (int) event.getX(event.findPointerIndex(pointId));
                        if (startCutter <0) startCutter = 0;
                        if (endCuutter-startCutter>maxCutterWidth) startCutter = endCuutter-maxCutterWidth;
                        else if (endCuutter-startCutter<minCutterWidth) startCutter = endCuutter-minCutterWidth;
                        cutterStartTime(startCutter);
                        postInvalidate();
                    }else{
                        //滑动右侧剪辑按钮
                        endCuutter -= (downX - (int) event.getX(event.findPointerIndex(pointId)));
                        downX = (int) event.getX(event.findPointerIndex(pointId));
                        if (endCuutter > maxScrollX) endCuutter = maxScrollX;
                        if (endCuutter-startCutter>maxCutterWidth) endCuutter = startCutter+maxCutterWidth;
                        else if (endCuutter-startCutter<minCutterWidth) endCuutter = startCutter+minCutterWidth;
                        cutterEndTime(endCuutter);
                        postInvalidate();
                    }
                    break;
                case MotionEvent.ACTION_UP:     //最后一个手指松开
                    if (touchStatus == STATUS_NONE) {
                        mVelocityTracker.computeCurrentVelocity(1000, 8000.0f);
                        int xVelocity = (int) mVelocityTracker.getXVelocity();
                        if (Math.abs(xVelocity) > 500) {
                            scroller.fling(getScrollX(), getScrollY(),
                                    -xVelocity, 0, -500, maxScrollX + 500, 0, 0);
                            postInvalidate();
                        }
                    }else if (touchStatus == STATUS_LEFT){
                        touchStatus = STATUS_NONE;
                        scrollTo(startCutter,0);
                        if (onTimeSeek!=null) {
                            onTimeSeek.onSeekComplete(startCutterTime);
                        }
                    }else {
                        touchStatus = STATUS_NONE;
                        scrollTo(endCuutter,0);
                        if (onTimeSeek!=null) {
                            onTimeSeek.onSeekComplete(endCutterTime);
                        }
                    }
//                Log.e("手指松开", "pointId:" + pointId + " pointIndex:" + index + " " + event.toString());
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:   //其他手指按下
                    if (touchStatus == STATUS_NONE) {
                        oldScrollX = getScrollX();
                        pointId = event.getPointerId(index);
                        downX = (int) event.getX(index);
                    }else if (touchStatus == STATUS_LEFT){

                    }else{

                    }
                    break;
                case MotionEvent.ACTION_POINTER_UP:     //其他手指松开
                    if (touchStatus == STATUS_NONE) {
                        if (index > 0) {
                            oldScrollX = getScrollX();
                            pointId = event.getPointerId(0);
                            downX = (int) event.getX(0);
                        } else {
                            oldScrollX = getScrollX();
                            pointId = event.getPointerId(1);
                            downX = (int) event.getX(1);
                        }
                    }
//                Log.e("其他手指松开", "pointId:" + pointId + " pointIndex:" + index + " " + event.toString());
                    break;

            }
        }catch (Exception e){
            e.printStackTrace();
        }



        return true;
    }

    public boolean containPointer(float x, float y) {
        if (x > getRight() || x < getLeft() || y > getBottom() || y < getTop()) return false;
        return true;
    }

    /**
     * 根据按下点坐标判断滑动状态
     * @param x
     * @param y
     */
    public void inSeekBar(float x,float y){
        if (x>getWidth() / 2 +startCutter - getScrollX()- SEEK_TOLERANCE && x<getWidth()/2+startCutter+seekWidth+SEEK_TOLERANCE-getScrollX()
                && y<getBottom()-getPaddingBottom() && x>getTop()-getPaddingTop()){
            touchStatus = STATUS_LEFT;//滑动左侧剪辑按钮状态
        }else if (x<getWidth()/2+endCuutter+seekWidth+SEEK_TOLERANCE-getScrollX() && x>getWidth()/2+endCuutter-SEEK_TOLERANCE-getScrollX()
                && y<getBottom()-getPaddingBottom() && x>getTop()-getPaddingTop()){
            touchStatus = STATUS_RIGHT;//滑动右侧剪辑按钮状态
        }else {
            touchStatus = STATUS_NONE;//滑动时间轴状态
        }
    }


    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            int x = scroller.getCurrX();
            if (x < 0) {
                //如果滑动到边界，结束滑动
                x = 0;
                scroller.abortAnimation();
            }
            if (x > maxScrollX) {
                //如果滑动到边界，结束滑动
                x = maxScrollX;
                scroller.abortAnimation();
            }
            scrollTo(x, scroller.getCurrY());
            oldScrollX = x;
            seekTime(x);
        } else {

        }
    }

    /**
     * 加载视频信息，绑定时间轴
     * @param duration 视频时长
     * @param thumbnailCount 缩略图数量
     * @param startCutterTime   开始剪辑时间
     * @param endCutterTime     结束剪辑时间
     */
    public void loadViewoInfo(long duration,int thumbnailCount,long startCutterTime,long endCutterTime){
        this.videoDuration = duration;
        this.itemSize = thumbnailCount;
        this.maxScrollX = thumbnailCount*itemWidth;
        this.ratio = ((double) this.maxScrollX)/this.videoDuration;
        this.startCutterTime = startCutterTime;
        this.endCutterTime = endCutterTime;

        this.startCutter = (int) (this.startCutterTime*this.ratio);
        this.endCuutter = (int) (this.endCutterTime*this.ratio);

        this.minCutterWidth = (int) (minCutterTime*ratio);
        this.maxCutterWidth = (int) (maxCutterTime*ratio);

        requestLayout();
        invalidate();
    }

    /**
     * 设置剪辑限制时间
     * @param minTime
     * @param maxTime
     */
    public void setVideoTimeConfine(long minTime,long maxTime){
        minCutterTime = minTime;
        maxCutterTime = maxTime;
    }

    /**
     * 添加视频缩略图
     * @param bitmaps
     */
    public void setNewThumbnailList(List<Bitmap> bitmaps) {
        this.list = bitmaps;
        postInvalidate();
    }

    public int getThumbnailSize(){
        return list == null?0:list.size();
    }

    /**
     * 添加视频缩略图
     * @param bitmap
     */
    public void addThumbnail(Bitmap bitmap) {
        if (list == null) list = new ArrayList<>();
        list.add(bitmap);
        postInvalidate();
    }

    /**
     * 设置视频当前预览时间
     * @param time
     */
    public void setTime(long time) {
        int s = (int) (time * ratio);
        scrollTo(s, 0);
    }


    public void seekTime(int x) {
        if (onTimeSeek != null)
            onTimeSeek.onTimeSeek((long) (x / ratio));
    }

    /**
     * 根据开始的位置计算开始的时间
     * @param x
     */
    public void cutterStartTime(int x){
        startCutterTime = (long) (x/ratio);
        if (onTimeSeek!=null)
            onTimeSeek.onStartCutter((long) (x/ratio));
    }

    /**
     * 根据结束的位置计算结束时间
     * @param x
     */
    public void cutterEndTime(int x){
        endCutterTime = (long) (x/ratio);
        if (onTimeSeek!=null)
            onTimeSeek.onEndCutter((long) (x/ratio));
    }

    public void setCutterTime(long startCutterTime,long endCutterTime){
        this.startCutterTime = startCutterTime;
        this.endCutterTime = endCutterTime;
        startCutter = (int) (startCutterTime*ratio);
        endCuutter = (int) (endCutterTime*ratio);
        invalidate();
    }


    public long getStartCutterTime() {
        return startCutterTime;
    }

    private String getFormatCutterTime(long time){
        DecimalFormat df = new DecimalFormat("0.0");
        return  df.format(time/1000f)+"s";
    }

    public long getEndCutterTime() {
        return endCutterTime;
    }

    /**
     * 清除数据
     */
    public void clear(){
        if (list != null) {
            for (Bitmap bitmap : list) {
                if (!bitmap.isRecycled()) {
                    bitmap.recycle();
                }
            }
            list.clear();
        }
        list = null;
    }

    private onTimeSeek onTimeSeek;

    public void setOnTimeSeek(TTCutterVideoView.onTimeSeek onTimeSeek) {
        this.onTimeSeek = onTimeSeek;
    }


    @Override
    protected void onDetachedFromWindow() {
        isFinish = true;
        super.onDetachedFromWindow();
    }

    public interface onTimeSeek {
        /**
         * 按下剪辑拖动按钮
         */
        void onDownSeek();

        /**
         * 滑动预览视频时间
         * @param time
         */
        void onTimeSeek(long time);

        /**
         * 剪辑框左侧按钮时间
         * @param time
         */
        void onStartCutter(long time);

        /**
         * 剪辑框右侧按钮时间
         * @param time
         */
        void onEndCutter(long time);

        /**
         * 剪辑框滑动按钮滑动结束
         * @param time
         */
        void onSeekComplete(long time);
    }
}
