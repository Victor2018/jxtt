package cn.tfb.msshop.ttlibrary.widget;

import android.support.annotation.Nullable;
import android.support.v7.widget.PagerSnapHelper;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;

import com.chad.library.adapter.base.BaseViewHolder;

import cn.jzvd.Jzvd;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;

/**
 * @author AJY
 * @date 2019/10/11
 * @description 修复PagerSnapHelper 双指滑动BUG
 */
public class MyPagerSnapHelper extends PagerSnapHelper {

    int runSize = 0;

    @Nullable
    @Override
    public View findSnapView(RecyclerView.LayoutManager layoutManager) {
        View view = super.findSnapView(layoutManager);
        if (view!=null)
        if (runSize == 1){
            findTargetSnapPosition(layoutManager,0,0);
            runSize = 0;
        }else if (runSize == 0){
            runSize++;
        }else{
            runSize = 0;
        }

        return view;
    }

    @Override
    public int findTargetSnapPosition(RecyclerView.LayoutManager layoutManager, int velocityX, int velocityY) {
        runSize = 2;
        int position = super.findTargetSnapPosition(layoutManager, velocityX, velocityY);
        return position;
    }
}
