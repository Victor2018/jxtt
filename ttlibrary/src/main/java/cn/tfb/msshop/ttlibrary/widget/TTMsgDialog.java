package cn.tfb.msshop.ttlibrary.widget;

import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

public class TTMsgDialog extends BaseDialog {


    private  TextView ttDialogTvMsg;
    private TextView ttDialogTvCancel;
    private TextView ttDialogTvConfirm;


    private String msg;
    private String leftString = "取消";
    private String rightString = "确定";
    private View.OnClickListener leftListener;
    private View.OnClickListener rightListener;

    @Override
    protected int bindDialogLayout() {
        return R.layout.dialog_tt_msg_dialog;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    public void setLayoutParams(WindowManager.LayoutParams lp) {
        lp.width = ScreenUtil.getScreenWidth() * 7 / 9;
    }

    @Override
    protected void initSet(View view) {
        ttDialogTvMsg = view.findViewById(R.id.tt_dialog_tv_msg);
        ttDialogTvCancel = view.findViewById(R.id.tt_dialog_tv_cancel);
        ttDialogTvConfirm = view.findViewById(R.id.tt_dialog_tv_confirm);
        ttDialogTvMsg.setText(msg);
        ttDialogTvCancel.setText(leftString);
        ttDialogTvConfirm.setText(rightString);
        ttDialogTvCancel.setOnClickListener(leftListener==null?closeListener:leftListener);
        ttDialogTvConfirm.setOnClickListener(rightListener);
    }

    public TTMsgDialog setMsg(String msg){
        this.msg = msg;
        if (ttDialogTvMsg!=null)
            ttDialogTvMsg.setText(msg);
        return this;
    }

    public TTMsgDialog setCancelClick(View.OnClickListener listener){
        return setCancelClick("取消",listener);
    }

    public TTMsgDialog setConfirmClick(View.OnClickListener listener){
        return setConfirmClick("确定",listener);
    }

    public TTMsgDialog setCancelClick(String leftString,View.OnClickListener listener){
        this.leftListener = listener;
        this.leftString = leftString;
        if (ttDialogTvCancel !=null) {
            ttDialogTvCancel.setText(leftString);
            ttDialogTvCancel.setOnClickListener(leftListener);
        }
        return this;
    }

    public TTMsgDialog setConfirmClick(String rightString,View.OnClickListener listener){
        this.rightString = rightString;
        this.rightListener = listener;
        if (ttDialogTvConfirm !=null) {
            ttDialogTvConfirm.setText(rightString);
            ttDialogTvConfirm.setOnClickListener(rightListener);
        }
        return this;
    }


    private View.OnClickListener closeListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            dismiss();
        }
    };
}
