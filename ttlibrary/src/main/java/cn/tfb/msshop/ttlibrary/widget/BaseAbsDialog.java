package cn.tfb.msshop.ttlibrary.widget;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.view.Window;
import android.view.WindowManager;

import cn.tfb.msshop.ttlibrary.R;

public abstract class BaseAbsDialog extends Dialog {
    public BaseAbsDialog(@NonNull Context context) {
        super(context,R.style.Alert_Dialog_Style);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,               WindowManager.LayoutParams.FLAG_FULLSCREEN);
        } else {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION, WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        }
        setContentView(bindLayout());
        Window window = getWindow();
        //设置window背景，默认的背景会有inset值，不能全屏。
        if (window!=null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            //一定要在setContentView之后调用，否则无效
            WindowManager.LayoutParams lp = window.getAttributes();
            setLayoutParams(lp);
            window.setLayout(lp.width, lp.height);
//        WindowManager.LayoutParams wlp = window.getAttributes();
//        handleLayoutParams(wlp);
//        window.setAttributes(wlp);
            //设置dialog沉浸式效果

        }
        initView();
    }

    protected abstract int bindLayout();

    public void setLayoutParams(WindowManager.LayoutParams lp){

    }

    public abstract void initView();
}
