package cn.tfb.msshop.ttlibrary.util;

import android.graphics.Rect;
import android.support.v7.widget.RecyclerView;
import android.util.DisplayMetrics;
import android.view.View;

import cn.tfb.msshop.ttlibrary.TTConfig;

/**
 * 设置RecyclerView GridLayoutManager or StaggeredGridLayoutManager spacing
 * Created by john on 17-1-5.
 */
public class GridSameItemDecoration extends RecyclerView.ItemDecoration {

    private int spanCount;
    private float spacing;
    private int spacingTop;
    private boolean includeEdge;
    private int headCount;

    public GridSameItemDecoration(int spanCount) {
        this.spanCount = spanCount;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view); // item position

        if (position < headCount) return;
        position = position - headCount;
        int column = position % spanCount; // item column

        int width = view.getMeasuredWidth();

        DisplayMetrics dm = view.getContext().getResources().getDisplayMetrics();

        spacing = (dm.widthPixels - width*spanCount)/(float)(spanCount+1);

        outRect.left = (int) (spacing/(column>0?2:1));
        outRect.right = (int) (spacing / ((column+1)<spanCount?2:1));
    }
}
