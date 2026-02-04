package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTMypageView;

/**
 * @author AJY
 * @date 2019/11/19
 * @description
 */
public class TTMyPagePresenterImpl extends BasePresenterImpl<ITTMypageView> {

    public TTMyPagePresenterImpl(ITTMypageView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    public void updateChannelShopSetting(boolean light){
        Map map = new HashMap();
        map.put("shopId",TTConfig.userAccount.getOffLinePointshopId());
        map.put("squareLightFlg",light?1:0);

        NetWorkRequest.updateChannelShopSetting(getView().getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object object) {
                if (getView()==null)return;
//                getView().toast("设置成功");
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView()==null)return;
                getView().toast(retMsg);
                getView().updateChannelShopSettingFail();
            }
        });
    }

    public void SetPrivacy(int id,boolean open){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        if (id == 1) {
            map.put("isSet", open ? 1 : 0);//隐私设置
        }else if (id == 2) {
            map.put("setCardSwith", open ? 1 : 0);//名片
        }else if (id == 3) {
            map.put("setAircraftAnimation", open ? 1 : 0);//飞机动画
        } else if (id == 4) {
            map.put("setAircraftMusic",open?1:0);//飞机音效
        }else if (id == 5){
            map.put("setNewyearBlessing",open?1:0);//弹幕
        }

        NetWorkRequest.setPrivacy(getView().getContext(), map, id, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                if (getView() == null) return;
                getView().onSetPrivacySuccess(position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(),retMsg);
                getView().onSetPrivacySuccess(position);
            }
        });
    }


}
