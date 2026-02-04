package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.InvitationInfo;
import cn.tfb.msshop.ttlibrary.entity.RegisterUserInfo;
import cn.tfb.msshop.ttlibrary.entity.SendGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.SmsInviteInfo;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.entity.TTGiftCount;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;

public interface ITTInviteFriendsView extends BaseView {

    void setDataView();

    void setMailFriendsList(List<TTContactsInfo> ttContactsInfoList);

    void setRegisterUser(List<RegisterUserInfo> registerUserList);

    void setCheckPhoneState(List<TTContactsInfo> registerUserList);

    void setShareWechat(VideoShareInfoEntity videoShareInfoEntity, int shareType);

    void setUserInviteInfo(InvitationInfo data);

    void setUserSmsInviteData(SmsInviteInfo info, boolean doNext);

    void setPinTuanGiftList(List<GiftInfo> giftInfos);

    void setSendGift(SendGiftInfo sendGift);

    void setGiftCount(TTGiftCount ttGiftCount);
}
