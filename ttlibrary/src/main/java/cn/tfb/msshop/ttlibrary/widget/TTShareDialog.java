package cn.tfb.msshop.ttlibrary.widget;

import android.view.Gravity;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/3/20
 * @description
 */
public class TTShareDialog extends BaseDialog implements View.OnClickListener {
    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_base_shared_dialog_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        view.findViewById(R.id.ll_wx).setOnClickListener(this);
        view.findViewById(R.id.ll_wx_moment).setOnClickListener(this);
        view.findViewById(R.id.ll_qq).setOnClickListener(this);
        setAnimations(R.style.BottomDialog_Animation);
        setGravity(Gravity.BOTTOM);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ll_wx){
//            getShareWX(info.getId(),1);
            dismiss();
        }else if (id == R.id.ll_wx_moment){
//            getShareWX(info.getId(),2);
            dismiss();
        }else if (id == R.id.ll_qq){
//            getShare(info.getId(),0);
            dismiss();
        }
    }
}
