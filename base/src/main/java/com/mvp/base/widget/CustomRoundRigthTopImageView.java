package com.mvp.base.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.widget.ImageView;

import com.mvp.base.R;

public class CustomRoundRigthTopImageView extends ImageView {

    //圆角弧度
    private float[] rids;

    public CustomRoundRigthTopImageView(Context context) {
        super(context);
    }

    public CustomRoundRigthTopImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        rids = new float[]{0, 0, getResources().getDimensionPixelSize(R.dimen.px14dp), getResources().getDimensionPixelSize(R.dimen.px14dp), 0.0f, 0.0f, 0.0f, 0.0f,};
    }

    public CustomRoundRigthTopImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    protected void onDraw(Canvas canvas) {
        Path path = new Path();
        int w = this.getWidth();
        int h = this.getHeight();
        //绘制圆角imageview
        path.addRoundRect(new RectF(0,0,w,h), rids,Path.Direction.CW);
        canvas.clipPath(path);
        super.onDraw(canvas);
    }
}