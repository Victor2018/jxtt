package cn.tfb.msshop.ttlibrary.presenter;

import android.content.Context;

import com.mvp.base.presenter.BasePresenter;

public interface ITTInviteFriendsPresenter extends BasePresenter {

    void getData();

    void readMailFriendsList(Context context);

    void getRegisterUser();

    void checkPhoneState(String phoneJson);

    void wechatShare(String agentNo, int shareType,String giftIDKey, String clientType);

    void getUserInviteInfo();

    void getUserSmsInviteData(String phone, String giftIdKey, boolean isShow, boolean doNext);
}
