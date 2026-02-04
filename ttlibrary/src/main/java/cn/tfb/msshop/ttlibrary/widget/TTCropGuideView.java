package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.support.annotation.Nullable;
import android.support.v7.widget.AppCompatImageView;
import android.util.AttributeSet;

import static android.graphics.Canvas.ALL_SAVE_FLAG;

/**
 * @author AJY
 * @date 2019/9/28
 * @description
 */
public class TTCropGuideView extends AppCompatImageView {
    public TTCropGuideView(Context context) {
        this(context,null);
    }

    public TTCropGuideView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs,0);
    }

    public TTCropGuideView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    private Paint paint;
    private void initView(){
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.parseColor("#99000000"));
    }


    @Override
    protected void onDraw(Canvas canvas) {
        paint.setColor(Color.parseColor("#99000000"));
        int saveId = canvas.saveLayer(0,0,getWidth(),getHeight(),paint,ALL_SAVE_FLAG);
        canvas.drawRect(0,0,getWidth(),getHeight(),paint);
        paint.setXfermode( new PorterDuffXfermode(PorterDuff.Mode.SRC_OUT));
        paint.setColor(Color.parseColor("#00000000"));
        canvas.drawCircle(getWidth()/2,getHeight()/2,(getWidth()*0.854F)/2,paint);
        paint.setXfermode(null);
        canvas.restoreToCount(saveId);
        super.onDraw(canvas);
    }
}
