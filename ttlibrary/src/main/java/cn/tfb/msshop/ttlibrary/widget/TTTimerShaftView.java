package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.util.AttributeSet;
import android.widget.RelativeLayout;

/**
 * Created by ajy on 2018/12/24.
 * Email 512542209@qq.com
 */
public class TTTimerShaftView extends RelativeLayout {
    public TTTimerShaftView(Context context) {
        this(context,null);
    }

    public TTTimerShaftView(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public TTTimerShaftView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public TTTimerShaftView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }


    private void initView(TypedArray ta){

        ta.recycle();
    }




}
