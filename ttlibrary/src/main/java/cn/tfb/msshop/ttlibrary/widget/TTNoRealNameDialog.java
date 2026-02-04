package cn.tfb.msshop.ttlibrary.widget;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;

/**
 * @author AJY
 * @date 2019/4/3
 * @description
 */
public class TTNoRealNameDialog extends BaseDialog implements View.OnClickListener {

    private ImageView mDialogRealNameClose;
    private Button mDialogRealNameBtn;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_no_real_name_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        mDialogRealNameClose = view.findViewById(R.id.dialog_real_name_close);
        mDialogRealNameBtn = view.findViewById(R.id.dialog_real_name_btn);
        mDialogRealNameClose.setOnClickListener(this);
        mDialogRealNameBtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.dialog_real_name_close){
            dismiss();
        }
        if (id == R.id.dialog_real_name_btn){
//            if (onCLickRealName!=null)
//                onCLickRealName.clickRealName();
            TTConfig.goRealName(getContext());
            dismiss();
        }
    }

    private OnCLickRealName onCLickRealName;

    public TTNoRealNameDialog setOnCLickRealName(OnCLickRealName onCLickRealName) {
        this.onCLickRealName = onCLickRealName;
        return this;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        onCLickRealName = null;
    }

    public interface OnCLickRealName{
        void clickRealName();
    }
}
