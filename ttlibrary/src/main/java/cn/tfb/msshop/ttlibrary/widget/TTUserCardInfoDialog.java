package cn.tfb.msshop.ttlibrary.widget;

import android.support.v4.app.FragmentManager;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.TTUserSmartCardInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

/**
 * @author AJY
 * @date 2019/10/29
 * @description
 */
public class TTUserCardInfoDialog extends BaseDialog {
    private TextView mTvMessage;

    private int userId;

    @Override
    protected int bindDialogLayout() {
        return R.layout.widget_dialog_loading;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        setCancelable(false);
        setGravity(Gravity.CENTER);
        mTvMessage = (TextView) view.findViewById(R.id.tv_message);
        mTvMessage.setText("加载中...");
        getCardInfo();
    }



    private void getCardInfo(){
        final Map map = new HashMap();
        map.put("userId",userId);
        if (userId == TTConfig.getUserIdInt()){
            map.put("loginToken",TTConfig.getUserLoginToken());
        }
        NetWorkRequest.getUserCardInfo(getContext(), map, new IResponseListener<TTUserSmartCardInfo>() {

            @Override
            public void onSuccess(TTUserSmartCardInfo info) {
                if (info!=null && info.data!=null && info.data.id!=0){
                    Map<String,String> params = new HashMap<>();
                    params.put("userId",TTConfig.getUserId());
                    params.put("loginToken",TTConfig.getUserLoginToken());
                    params.put("id",info.data.id+"");
                    TTConfig.openWebView(getContext(),TTNetWork.getTongMengUrl(TTConstant.TT_CARD_URL,params));
                }else{
                    PromptHelper.showToast(TTConfig.getApplication(),"当前用户暂无智能名片信息");
                }
                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(TTConfig.getApplication(),retMsg);
                dismiss();
            }
        });
    }


    public void show(FragmentManager manager,int userId) {
        this.userId = userId;
        super.show(manager, "TTUserCardInfoDialog");
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();

    }
}
