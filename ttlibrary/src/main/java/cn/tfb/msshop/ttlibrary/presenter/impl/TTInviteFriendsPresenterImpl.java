package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.view.TextureView;

import com.amap.api.maps.model.LatLng;
import com.google.gson.Gson;
import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.util.DataConversionUtil;
import com.mvp.base.util.UmengEventUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.GrantGiftParm;
import cn.tfb.msshop.ttlibrary.entity.InvitationInfo;
import cn.tfb.msshop.ttlibrary.entity.RegisterUserInfo;
import cn.tfb.msshop.ttlibrary.entity.SendGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.SmsInviteInfo;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.entity.TTGiftCount;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTInviteFriendsPresenter;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTShareUtil;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTInviteFriendsView;
import okhttp3.MediaType;
import okhttp3.RequestBody;

/**
 * @author XiangBill
 * @date 2019-3-1
 * @description 邀请好友 通讯好友等目前公用的P层
 * @params
 */

public class TTInviteFriendsPresenterImpl extends BasePresenterImpl<ITTInviteFriendsView> implements ITTInviteFriendsPresenter {

    public TTInviteFriendsPresenterImpl(ITTInviteFriendsView view) {
        super(view);
    }

    @Override
    public void onResume() {
    }

    @Override
    public void getData() {
    }

    @Override
    public void readMailFriendsList(Context context) {
        if (getView() == null) return;
        TTContactsInfo bean;
        final List<TTContactsInfo> ttContactsInfoList = new ArrayList<>();
        Uri uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI;
        String[] projection = {ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.DATA1, ContactsContract.CommonDataKinds.Phone.CONTACT_ID};
        Cursor cursor = context.getContentResolver().query(uri, projection, null, null,
                ContactsContract.Contacts._ID);
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(0);//姓名
                String phoneNumber = cursor.getString(1);//号码
                long id = cursor.getLong(2);//id
//                getHighPhoto(id, context.getContentResolver())//头像
                bean = new TTContactsInfo(id, name, "", phoneNumber.replaceAll(" +", ""));
                bean.setUserId(TTConfig.getUserId());
                ttContactsInfoList.add(bean);
            }
            cursor.close();
        }
        getView().setMailFriendsList(ttContactsInfoList);
    }

    @Override
    public void getRegisterUser() {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.nearestRegister(getView().getContext(), params, new IMyResponseListener<List<RegisterUserInfo>>() {
            @Override
            public void onSuccess(List<RegisterUserInfo> registerUserInfoList, boolean isMore) {
                if (getView() == null) return;
                getView().setRegisterUser(registerUserInfoList);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setRegisterUser(null);
            }
        });
    }

    public void getSendOutGiftCount() {
        Map params = new HashMap();
        NetWorkRequest.getSendOutGiftCount(getView().getContext(), params, new IMyResponseListener<TTGiftCount>() {
            @Override
            public void onSuccess(TTGiftCount ttGiftCount, boolean isMore) {
                if (getView() == null) return;
                getView().setGiftCount(ttGiftCount);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setGiftCount(null);
            }
        });
    }

    @Override
    public void checkPhoneState(String phoneJson) {
        NetWorkRequest.checkPhoneState(getView().getContext(), RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), phoneJson), new IMyResponseListener<List<TTContactsInfo>>() {
            @Override
            public void onSuccess(List<TTContactsInfo> registerUserInfoList, boolean isMore) {
                if (getView() == null) return;
                getView().setCheckPhoneState(registerUserInfoList);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
//                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setCheckPhoneState(null);
            }
        });
    }

    @Override
    public void wechatShare(String agentNo, int shareType,String giftIdKey ,String clientType) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
//        params.put("agentNo", agentNo);
        if (!TextUtils.isEmpty(giftIdKey)) {
            params.put("giftIdKey", giftIdKey);
        }
        params.put("clientType", clientType);
        NetWorkRequest.shareWechatInvite(getView().getContext(), params, shareType, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity videoShareInfoEntity, int position) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().setShareWechat(videoShareInfoEntity, position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setShareWechat(null, position);
            }
        });
    }

    @Override
    public void getUserInviteInfo() {
        NetWorkRequest.getUserInviteInfo(getView().getContext(), new IResponseListener<InvitationInfo>() {
            @Override
            public void onSuccess(InvitationInfo invitationInfo) {
                if (getView() == null) return;
                getView().setUserInviteInfo(invitationInfo);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setUserInviteInfo(null);
            }
        });
    }

    @Override
    public void getUserSmsInviteData(String phone, String giftIdKey, boolean isShow, boolean doNext) {
        NetWorkRequest.getUserSmsInviteData(getView().getContext(), phone, giftIdKey, isShow, doNext, new IMyResponseListener<SmsInviteInfo>() {
            @Override
            public void onSuccess(SmsInviteInfo smsInviteInfo, boolean isMore) {
                if (getView() == null) return;
                getView().setUserSmsInviteData(smsInviteInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setUserSmsInviteData(null, isMore);
            }
        });
    }

    /**
     * 根据 id 获取头像获取uri
     *
     * @param people_id
     * @param cr
     * @return
     */
    private String getHighPhoto(long people_id, ContentResolver cr) {
        Uri uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, people_id);
        InputStream input = ContactsContract.Contacts.openContactPhotoInputStream(cr, uri, true);
        if (input == null) {
            return "";
        }
//        return BitmapFactory.decodeStream(input);
        return PhoneUtils.bitmapToBase64(BitmapFactory.decodeStream(input));
    }

    /**
     * 分享微信 todo：目前未确认未调用
     *
     * @param videoId
     * @param postion
     */
    public void getShareWX(int videoId, final int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.getShareInfoWx(getView().getContext(), params, postion, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareWx(entity, postion);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    private void shareWx(VideoShareInfoEntity entity, int postion) {
        if (postion == 1) {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(TTConfig.getApplication(), "share_wechat_friend_click");
            }
            TTShareUtil.shareToWeChat(TTConfig.getApplication(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), 0);
        } else {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(getView().getContext(), "share_wechat_click");
            }
            TTShareUtil.shareToWeChat(TTConfig.getApplication(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), 0);
        }
        pushShare(0, postion);
    }

    private void pushShare(int videoId, int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        NetWorkRequest.videoShare(getView().getContext(), params, postion, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
            }
        });
    }

    public void getPinTuanGiftList() {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.getPinTuanGiftList(getView().getContext(), params, new IMyResponseListener<List<GiftInfo>>() {
            @Override
            public void onSuccess(List<GiftInfo> registerUserInfoList, boolean isMore) {
                if (getView() == null) return;
                getView().setPinTuanGiftList(registerUserInfoList);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setPinTuanGiftList(null);
            }
        });
    }

    public void sendGift(String giftId, String giftUrl, double giftPackMoney, String reciveObject,
                         String giftPic, String giftTitle, int groupNum) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("gift_ids", giftId);
        params.put("latitude", 0);
        params.put("longitude", 0);
        params.put("radius", 0);
        params.put("video_id", 0);
        params.put("gift_type", 5);
        params.put("giftUrl", giftUrl);
        params.put("gift_total_amt", giftPackMoney);
        params.put("gift_address", "");
        params.put("gift_full_address", "");
        params.put("recipient_type", reciveObject);
        params.put("ad_logo_url", "");
        params.put("ad_slogan", "");
        params.put("fall_down_pic_url", "");
        params.put("gift_pic_url", giftPic);
        params.put("gift_name", giftTitle);
        params.put("effective_time", "");
        params.put("groupNum", groupNum);
        NetWorkRequest.sendGift(getView().getContext(), params, new IMyResponseListener<SendGiftInfo>() {
            @Override
            public void onSuccess(SendGiftInfo sendGiftInfo, boolean isMore) {
                if (getView() == null) return;
                getView().setSendGift(sendGiftInfo);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setSendGift(null);
            }
        });
    }
}
