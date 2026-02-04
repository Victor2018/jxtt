package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.widget.refresh.IRefresher;

/**
 * Created by Administrator on 2017/3/26.
 */

public class MyHorizontalLoadMoreRefresher implements IRefresher {

    private View mContentView;
    private TextView imageView;
    private int width;
    private int containerWidth;

    @Override
    public View getView(Context context, ViewGroup viewGroup) {
        mContentView = LayoutInflater.from(context).inflate(R.layout.view_topic_loadmore, viewGroup, false);
        imageView = mContentView.findViewById(R.id.dragtoloadmore_text);
        width = ScreenUtil.dp2px(context,40);
        return mContentView;
    }

//    private int getWidth() {
//        if (0 == width && null != imageView) {
//            width = imageView.getMeasuredWidth();
//        }
//        return width;
//    }

    private int getContainerWidth() {
        if (0 == containerWidth && null != mContentView) {
            containerWidth = mContentView.getMeasuredWidth();
        }
        return containerWidth;
    }

    @Override
    public void onDrag(float offset) {
//        getWidth();
//        if (width == 0) {
//            return;
//        }
//        if (offset >= width) {
//            imageView.setRotation(180);
//        } else {
//            imageView.setRotation(0);
//        }
    }

    @Override
    public boolean canRefresh(float offset) {
        return offset >= width;
    }


    @Override
    public float getOverlayOffset() {
        return -getContainerWidth();
    }

    @Override
    public boolean onStartRefresh() {
        return true;
    }

    @Override
    public void onStopRefresh() {

    }

    @Override
    public long onRefreshComplete() {
        return 0;
    }
}
