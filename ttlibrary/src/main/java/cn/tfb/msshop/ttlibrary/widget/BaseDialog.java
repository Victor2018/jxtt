package cn.tfb.msshop.ttlibrary.widget;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import cn.tfb.msshop.ttlibrary.R;


/**
 * Created by dell on 2017/12/20.
 *  封装的弹窗基类
 */

public abstract class BaseDialog extends DialogFragment implements DialogInterface.OnKeyListener{


    public static final int MATCH_WIDTH = 1;
    public static final int MATCH_ALL = 3;
    public static final int NONE = 5;

    public int style;

    public BaseDialog(){
        super();
    }

    public BaseDialog(int style){
        super();
        this.style = style;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(bindDialogLayout(),null);
        setKeyListener();
        initSet(view);
        return view;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
//        getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        super.onActivityCreated(savedInstanceState);
        int type = dialogType();
        Window wd = getWindow();
        if (wd != null) {
            wd.setBackgroundDrawable(new ColorDrawable(0x00000000));
            setFullScreen(wd,type);
        }
    }

    private Window getWindow(){
        return getDialog().getWindow();
    }

    protected abstract int bindDialogLayout();

    protected abstract int dialogType();

    protected abstract void initSet(View view);

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        return dialog;
    }

    @Override
    public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
        if(keyCode == KeyEvent.KEYCODE_BACK){
            return onBackPressed();
        }
        return false;
    }

    public boolean onBackPressed(){
        dismiss();
        return true;
    }

    private void setKeyListener(){
        getDialog().setOnKeyListener(this);
    }

    protected void setStyle(){
        setStyle(STYLE_NORMAL, style == 0?R.style.tt_base_dialog_fragment_style: style);
    }


    public void setFullScreen(Window wd,int type){
        if (wd == null) return;
        wd.getDecorView().setPadding(0, 0, 0, 0);
        WindowManager.LayoutParams lp = wd.getAttributes();
        lp.width = ((type == MATCH_WIDTH) || (type == MATCH_ALL))?WindowManager.LayoutParams.MATCH_PARENT:WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = type == MATCH_ALL? WindowManager.LayoutParams.MATCH_PARENT: WindowManager.LayoutParams.WRAP_CONTENT;
        if (type == NONE){
            setLayoutParams(lp);
        }
        setLayoutParams(lp);
        wd.setAttributes(lp);
    }

    public void setLayoutParams(WindowManager.LayoutParams lp){
    }

    public void setAnimations(int animStyleRes){
        Window wd = getWindow();
        if (wd == null) return;
        wd.setWindowAnimations(animStyleRes);//设置动画
    }

    public void setTranslucentStatus() {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {//5.0 全透明实现
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        } else {//4.4 全透明状态栏
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
    }


    public void setTranslucentStatus(boolean isDarkStatusBar) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {//5.0 全透明实现
            Window window = getWindow();
            View decorView = window.getDecorView();
            int option = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;

            if (isDarkStatusBar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
                option = option | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            decorView.setSystemUiVisibility(option);
            window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(Color.TRANSPARENT);
        } else {//4.4 全透明状态栏
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
    }


    public void setGravity(int gravity){
        Window wd = getWindow();
        if (wd == null) return;
        wd.setGravity(gravity);
    }


    public int getCol(int colorRes){
        if (getContext() == null) return 0;
        Resources resources = getContext().getResources();
        if (resources == null) return 0;
        return resources.getColor(colorRes);
    }


    public String getStr(int stringRes){
        if (getContext() == null) return null;
        return getContext().getString(stringRes);
    }

    @Override
    public void show(FragmentManager manager, String tag) {
        callListener = true;
            //避免,重复加载报错
            manager.executePendingTransactions();
            //提交
            if (manager.findFragmentByTag(tag) == null) {
                FragmentTransaction ft = manager.beginTransaction();
                ft.add(this, tag);
                ft.commitAllowingStateLoss();
            }
    }

    @Override
    public void dismiss() {
        super.dismissAllowingStateLoss();
    }

    private boolean callListener = true;

    public void dismiss(boolean callListener) {
        this.callListener = callListener;
        dismiss();
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        if (onDismissListener!=null && callListener){
            onDismissListener.onDismiss(dialog);
        }
    }

    private Dialog.OnDismissListener onDismissListener;

    public void setOnDismissListener(Dialog.OnDismissListener onDismissListener) {
        this.onDismissListener = onDismissListener;
    }
}

