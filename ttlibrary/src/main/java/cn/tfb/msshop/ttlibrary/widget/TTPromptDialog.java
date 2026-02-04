package cn.tfb.msshop.ttlibrary.widget;

import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

public class TTPromptDialog extends BaseDialog {
    private TextView set;
    private TextView tvMsg;
    private View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            dismiss();
        }
    };

    private String msg;

    private String btnText;


    @Override
    protected int bindDialogLayout() {
        return R.layout.dialog_tt__no_town_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setCancelable(false);
        set = view.findViewById(R.id.dialog_set);
        tvMsg = view.findViewById(R.id.dialog_msg);

        if (!TextUtils.isEmpty(msg))
            tvMsg.setText(msg);
        if (!TextUtils.isEmpty(btnText))
            set.setText(btnText);

        set.setOnClickListener(listener);
        view.findViewById(R.id.dialog_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }

    public TTPromptDialog setMsg(String msg){
        this.msg = msg;
        if (tvMsg != null){
            tvMsg.setText(this.msg);
        }
        return this;
    }

    public TTPromptDialog setBtnText(String s){
        this.btnText = s;
        if (set!=null){
            set.setText(this.btnText);
        }
        return this;
    }

    public TTPromptDialog setOnClickListener(View.OnClickListener listener){
        this.listener = listener;
        if (set!=null) set.setOnClickListener(listener);
        return this;
    }
}
