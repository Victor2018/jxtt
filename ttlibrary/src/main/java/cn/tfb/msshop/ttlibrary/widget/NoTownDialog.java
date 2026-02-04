package cn.tfb.msshop.ttlibrary.widget;

import android.view.View;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

public class NoTownDialog extends BaseDialog {

    private TextView set;
    private View.OnClickListener listener;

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
        set.setOnClickListener(listener);
        view.findViewById(R.id.dialog_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }

    public NoTownDialog setOnClickListener(View.OnClickListener listener){
        this.listener = listener;
        if (set!=null) set.setOnClickListener(listener);
        return this;
    }
}
