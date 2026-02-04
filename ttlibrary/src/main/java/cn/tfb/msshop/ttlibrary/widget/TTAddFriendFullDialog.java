package cn.tfb.msshop.ttlibrary.widget;

import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * @author AJY
 * @date 2019/11/4
 * @description
 */
public class TTAddFriendFullDialog extends BaseDialog implements View.OnClickListener {
    private TextView mTvTitle;
    private TextView mTvMsg;
    private TextView mTvCancel;
    private TextView mTvConfirm;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_add_friend_full_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        mTvTitle = view.findViewById(R.id.tv_title);
        mTvMsg = view.findViewById(R.id.tv_msg);
        mTvCancel = view.findViewById(R.id.tv_cancel);
        mTvConfirm = view.findViewById(R.id.tv_confirm);
        mTvCancel.setOnClickListener(this);
        mTvConfirm.setOnClickListener(this);
    }


    @Override
    public void setLayoutParams(WindowManager.LayoutParams lp) {
        lp.width = ScreenUtil.getScreenWidth() * 8 / 10;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_cancel){
            dismiss();
        }else if (id == R.id.tv_confirm){
            //跳转购买
            Map<String,String> params = new HashMap<>();
            params.put("userId",TTConfig.getUserId());
            params.put("loginToken",TTConfig.getUserLoginToken());
            String url = TTNetWork.addParamsToUrl(TTConstant.BUY_VIP_URL,params);
            Log.e("buyVipUrl","url:"+url);
            TTConfig.openWebView(getContext(),url);
//            String url = TTConfig.encryptUserInfoIntoURL(getContext(),TTConstant.BUY_VIP_URL);
//            TTConfig.openWebView(getContext(),url);
            dismiss();
        }
    }
}
