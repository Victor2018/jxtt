package cn.tfb.msshop.ttlibrary.widget;

import android.annotation.SuppressLint;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/3/7
 * @description 默认加载等待弹窗
 */
public class TTLoadDialog extends BaseDialog {
    private TextView mDialogTvMsg;

    private String msg;

    private boolean isCanCancel = true;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_loading_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        mDialogTvMsg = view.findViewById(R.id.dialog_tv_msg);
        if (!TextUtils.isEmpty(msg))
            mDialogTvMsg.setText(msg);
        setCancelable(this.isCanCancel);
    }

    public void setMsg(String msg){
        this.msg = msg;
        if (mDialogTvMsg!=null)
            mDialogTvMsg.setText(this.msg);
    }

    public void setCanCancel(boolean isCanCancel){
        this.isCanCancel = isCanCancel;
        setCancelable(this.isCanCancel);
    }
}
