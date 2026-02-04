package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.support.v4.app.FragmentManager;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.ui.TTAdvActivity;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.widget.BaseDialog;

/**
 * @author AJY
 * @date 2019/5/27
 * @description  用户等级提升dialog
 */
public class TTLevelUpDialog extends BaseDialog {
    private int level;//1站长，2村文建，3预备村文建，4预备站长
    private int id;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_level_up_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    public void show(FragmentManager manager, int level,int id) {
        this.level = level;
        this.id = id;
        super.show(manager, "ttLevelUpDialog");
    }

    @Override
    protected void initSet(View view) {
        setCancelable(false);
        ImageView iv = view.findViewById(R.id.level_bg);
        TextView tv = view.findViewById(R.id.level_detail_btn);

        switch (level){
            case 1:
                iv.setBackgroundResource(R.mipmap.tt_img_user_level4);
                tv.setBackgroundResource(R.mipmap.tt_img_user_level_btn4);
                break;
            case 2:
                iv.setBackgroundResource(R.mipmap.tt_img_user_level2);
                tv.setBackgroundResource(R.mipmap.tt_img_user_level_btn2);
                break;
            case 3:
                iv.setBackgroundResource(R.mipmap.tt_img_user_level1);
                tv.setBackgroundResource(R.mipmap.tt_img_user_level_btn1);
                break;
            case 4:
                iv.setBackgroundResource(R.mipmap.tt_img_user_level3);
                tv.setBackgroundResource(R.mipmap.tt_img_user_level_btn3);
                break;
        }

        view.findViewById(R.id.close_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendReadLevelUp();
                dismiss();
            }
        });
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendReadLevelUp();
                dismiss();
                Map<String,String> map =  new HashMap<>();
                map.put("userId",TTConfig.getUserId());
                map.put("teamStatus",level+"");
                map.put("doorType","app");
                map.put("userName",TTConfig.userAccount.getUsername());
                WebActivity2.newInstance(getActivity(),"晋升详情",TTNetWork.getWebUrl("uniheadline/pages/riseDetails/index",map));
            }
        });
    }

    private void sendReadLevelUp(){
        Map params = new HashMap();
        params.put("oprType","update");
        params.put("userId",TTConfig.getUserId());
        params.put("id",id);
        NetWorkRequest.getUserLevelUpdateInfo(getView().getContext(), params, new IResponseListener<TTUserLevelUpdateInfo>() {
            @Override
            public void onSuccess(TTUserLevelUpdateInfo ttUserLevelUpdateInfo) {
            }

            @Override
            public void onFail(String retMsg, String retCode) {
            }
        });
    }
}