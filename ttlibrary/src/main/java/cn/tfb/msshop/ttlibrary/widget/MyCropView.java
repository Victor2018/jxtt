package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;


import com.github.chrisbanes.photoview.PhotoView;

import static android.graphics.Canvas.ALL_SAVE_FLAG;


/**
 * @author AJY
 * @date 2019/9/23
 * @description
 */
public class MyCropView extends PhotoView {

    private Paint paint;

    private boolean circle = true;

    public MyCropView(Context context) {
        this(context,null);
    }

    public MyCropView(Context context, AttributeSet attr) {
        this(context, attr,0);
    }

    public MyCropView(Context context, AttributeSet attr, int defStyle) {
        super(context, attr, defStyle);
        initView();
    }

    protected void initView() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
    }


    public void setCircle(boolean circle){
        this.circle = circle;
        postInvalidate();
    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        paint.setColor(Color.WHITE);
        if (!circle) return;
        int saveId = canvas.saveLayer(0,0,getWidth(),getHeight(),paint,ALL_SAVE_FLAG);
        canvas.drawRect(0,0,getWidth(),getHeight(),paint);
        paint.setXfermode( new PorterDuffXfermode(PorterDuff.Mode.SRC_OUT));
        paint.setColor(Color.TRANSPARENT);
        canvas.drawCircle(getWidth()/2,getHeight()/2,getWidth()/2,paint);
        paint.setXfermode(null);
        canvas.restoreToCount(saveId);
    }
}
