package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

/**
 * @author AJY
 * @date 2019/11/19
 * @description
 */
public interface ITTMypageView extends BaseView {
    void updateChannelShopSettingFail();
    void updateChannelShopSettingSuccess();

    void onSetPrivacySuccess(int id);
    void onSetPrivacyFail(int id);
}
