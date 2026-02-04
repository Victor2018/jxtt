package cn.tfb.msshop.ttlibrary.widget;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.TTHomeTownSettingActivity;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

public class TTApplyDialog  extends BaseDialog implements View.OnClickListener {

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_apply_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setGravity(Gravity.BOTTOM);
        view.findViewById(R.id.iv_close).setOnClickListener(this);
        view.findViewById(R.id.btn_agree).setOnClickListener(this);
        setAnimations(R.style.BottomDialog_Animation);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close){
            dismiss();
        }else if (id == R.id.btn_agree){
           AddressInfo info =  TTConfig.getUserHomeTown();
           if (info!=null && !TextUtils.isEmpty(info.latitude) &&  !TextUtils.isEmpty(info.longitude) && !"0".equals(info.latitude)&&"0".equals(info.longitude)){
               PromptHelper.showToast(getContext(),"请先设置家乡地址");
               TTHomeTownSettingActivity.start(getContext());
           }else {
               apply();
           }
        }
    }

    private void apply(){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("mbphn",TTConfig.getUserName());
        map.put("parentUserId",0);
        NetWorkRequest.setStation(getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                PromptHelper.showToast(getContext(),"提交申请成功");
                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }
}