package cn.tfb.msshop.ttlibrary.ui.addressbook;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.UmengEventUtils;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.InvitationInfo;
import cn.tfb.msshop.ttlibrary.entity.RegisterUserInfo;
import cn.tfb.msshop.ttlibrary.entity.SendGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.SmsInviteInfo;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.entity.TTGiftCount;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTInviteFriendsPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTShareUtil;
import cn.tfb.msshop.ttlibrary.view.ITTInviteFriendsView;

/**
 * @author XiangBill
 * @date 2019-11-19
 * @description 邀請好友 家鄉圈
 * @params
 */
public class TTInviteFriendsJxqAct extends BaseActivity<TTInviteFriendsPresenterImpl> implements ITTInviteFriendsView,
        View.OnClickListener {

    private TextView tvUserPeople;
    private TextView tvUserAddress;
    private TextView tvUserName;
    private TextView tvMail;
    private TextView tvAddGift;
    private ImageView ivUserHead;
    private ImageView ivGiftImg;
    private TextView tvGiftName;
    private LinearLayout llGiftContent;
    private LinearLayout llWechat;
    private LinearLayout llWechatMoment;
    private LinearLayout llQQ;
    private String type;//邀请类型 1 = 微信 2 = QQ
    private InvitationInfo info;
    private SendGiftInfo sendGift;
    private String giftPic;
    private String giftTitle;
    private String giftUrl;
    private String giftIds;
    private String reciveObject;
    private double giftPackMoney;
    private int groupNum;
    private int shareType;

    public static void gotoInviteFriendsAct(Activity context, int peopleNumber) {
        Intent intent = new Intent(context, TTInviteFriendsJxqAct.class);
        Bundle bundle = new Bundle();
        bundle.putInt(TTInviteFriendsActivity.PEOPLE_NUBMER, peopleNumber);
        intent.putExtras(bundle);
        context.startActivity(intent);
    }

    @Override
    protected TTInviteFriendsPresenterImpl createPresenter() {
        return new TTInviteFriendsPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_invite_friends_jxq;
    }

    @Override
    protected void initView() {
        ivUserHead = findViewById(R.id.iv_inviteFriends_userHead);
        tvUserName = findViewById(R.id.tv_inviteFriends_userName);
        ivGiftImg = findViewById(R.id.iv_inviteFriends_giftImg);
        tvGiftName = findViewById(R.id.tv_inviteFriends_giftName);
        tvUserAddress = findViewById(R.id.tv_inviteFriends_userAddress);
        tvUserPeople = findViewById(R.id.tv_inviteFriends_userPeople);
        tvMail = findViewById(R.id.tv_inviteFriends_mail);
        tvAddGift = findViewById(R.id.tv_inviteFriends_addGift);
        llGiftContent = findViewById(R.id.ll_inviteFriends_giftContent);
        llWechat = findViewById(R.id.ll_wx);
        llWechatMoment = findViewById(R.id.ll_wx_moment);
        llQQ = findViewById(R.id.ll_qq);
//        Bundle extras = getIntent().getExtras();
//        if (null != extras) {
//            type = extras.getInt(TTAddInviteFriendsActivity.InviteShareType, -1);
//        }
    }

    private void initUserData() {
        if (info == null) return;
        GlideUtils.loadCircle(mContext, info.userPic, R.mipmap.tt_icon_base_user_pic, ivUserHead);
        tvUserName.setText(info.userName);
        tvUserPeople.setText("已有" + info.headcount + "人到场，来和大家聊聊呗！");
        tvUserAddress.setText("【" + info.address + "】");
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.getUserInviteInfo();
    }

    @Override
    protected void registerListener() {
        llWechat.setOnClickListener(this);
        llWechatMoment.setOnClickListener(this);
        llQQ.setOnClickListener(this);
        tvMail.setOnClickListener(this);
        tvAddGift.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.ll_wx) {
            type = "1";
            shareType = 0;
            sendGift();
        } else if (viewId == R.id.ll_wx_moment) {
            type = "1";
            shareType = 1;
            sendGift();
        } else if (viewId == R.id.ll_qq) {
            type = "2";
            sendGift();
        } else if (viewId == R.id.tv_inviteFriends_mail) {
            type = "0";
            sendGift();
        } else if (viewId == R.id.tv_inviteFriends_addGift) {
            TTConfig.goGiftLibrary(this, 3, 0, "", 10);
        }
    }

    /**
     * 發送禮包入庫請求
     */
    private void sendGift() {
        LogUtils.e("INFO", giftIds + ":giftIds");
        if (TextUtils.isEmpty(giftIds)) {
//            ToastUtils.show(this,"请选择一个礼包");
            shareOrStart("");
        } else {
            if (sendGift != null && !TextUtils.isEmpty(sendGift.giftIdKey)) {
                shareOrStart(sendGift.giftIdKey);
            } else {
                mBasePresenter.sendGift(giftIds, giftUrl, giftPackMoney, reciveObject, giftPic, giftTitle, groupNum);
            }
        }
    }

    private void clearGiftInfo() {
        ivGiftImg.setImageResource(0);
        tvGiftName.setText("");
        giftPic = "";
        giftTitle = "";
        giftUrl = "";
        giftIds = "";
        giftPackMoney = 0.0;
        groupNum = 0;
        reciveObject = "";
    }

    /**
     * @param entity
     * @param isWx   是否是分享好友 否則就是朋友圈
     */
    private void shareWx(VideoShareInfoEntity entity, boolean isWx) {
        if (entity == null) return;
        if (isWx) {
            if (PermissionUtils.isGranted(PermissionConstants.PHONE)) {
                UmengEventUtils.onClick(TTConfig.getApplication(), "share_wechat_friend_click");
            }
            TTShareUtil.shareToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.icon_share_invite);
        } else {
            if (PermissionUtils.isGranted(PermissionConstants.PHONE)) {
                UmengEventUtils.onClick(getContext(), "share_wechat_click");
            }
            TTShareUtil.shareToWeChat(getContext(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.icon_share_invite);
        }
//        clearGiftInfo();
    }

    private void shareQQ(final VideoShareInfoEntity entity) {
        if (entity == null) return;
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTShareUtil.shareToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.icon_share_invite);
//                        clearGiftInfo();
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(), "分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
    }

    /**
     * 判断是分享还是跳转通讯录
     *
     * @param giftIdKey
     */
    private void shareOrStart(final String giftIdKey) {
        if (type.equals("0")) {
            PermissionUtils.permission(PermissionConstants.CONTACTS)
                    .rationale(new PermissionUtils.OnRationaleListener() {
                        @Override
                        public void rationale(ShouldRequest shouldRequest) {
                            shouldRequest.again(true);
                        }
                    })
                    .callback(new PermissionUtils.SimpleCallback() {
                        @SuppressLint("MissingPermission")
                        @Override
                        public void onGranted() {
                            Log.e("permission", "授予了权限:");
                            TTMailFriendsListActivity.start(TTInviteFriendsJxqAct.this, info == null ? 0 : info.headcount, giftIdKey);
                        }

                        @Override
                        public void onDenied() {
                            toast("查看相册需要读取权限，请给予权限");
                        }
                    }).request();
        } else {
            mBasePresenter.wechatShare("", shareType, giftIdKey, type);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (resultCode == RESULT_OK && requestCode == 10 && intent != null) {
            tvAddGift.setVisibility(View.GONE);
            llGiftContent.setVisibility(View.VISIBLE);
            giftPic = intent.getStringExtra("giftPic");
            giftTitle = intent.getStringExtra("giftTitle");
            giftUrl = intent.getStringExtra("returnData");
            giftIds = intent.getStringExtra("returnGiftIds");
            giftPackMoney = intent.getDoubleExtra("giftPackMoney", 0.0);
            groupNum = intent.getIntExtra("groupNum", 0);
            reciveObject = intent.getStringExtra("reciveObject");
            intent.getIntExtra("sendUserId", 0);
            intent.getStringExtra("type");
            GlideUtils.load(this, giftPic, R.mipmap.ic_default_img, ivGiftImg);
            tvGiftName.setText(giftTitle);
        }
    }

    @Override
    public void setShareWechat(VideoShareInfoEntity videoShareInfoEntity, int shareType) {
        if (videoShareInfoEntity != null) {
            //分享微信
            if (type.equals("1")) {
                //微信好友
                if (shareType == 0) {
                    shareWx(videoShareInfoEntity, true);
                } else {///朋友圈
                    shareWx(videoShareInfoEntity, false);
                }
            } else { //qq
                shareQQ(videoShareInfoEntity);
            }
        }
    }

    @Override
    public void setUserInviteInfo(InvitationInfo data) {
        info = data;
        initUserData();
    }

    @Override
    public void setSendGift(SendGiftInfo sendGift) {
        this.sendGift = sendGift;
        if (sendGift != null) {
            LogUtils.e("INFO", sendGift.giftIdKey + ":sendGift");
            shareOrStart(sendGift.giftIdKey);
        }
    }

    @Override
    public void setGiftCount(TTGiftCount ttGiftCount) {

    }

    @Override
    public void setDataView() {

    }

    @Override
    public void setMailFriendsList(List<TTContactsInfo> ttContactsInfoList) {

    }

    @Override
    public void setRegisterUser(List<RegisterUserInfo> registerUserList) {

    }

    @Override
    public void setCheckPhoneState(List<TTContactsInfo> registerUserList) {

    }

    @Override
    public void setUserSmsInviteData(SmsInviteInfo info, boolean doNext) {

    }

    @Override
    public void setPinTuanGiftList(List<GiftInfo> giftInfos) {

    }


    /**
     * 跳转系统相册更换背景
     */
//    private void updateBg() {
////        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//        PermissionUtils.permission(PermissionConstants.STORAGE)
//                .rationale(new PermissionUtils.OnRationaleListener() {
//                    @Override
//                    public void rationale(ShouldRequest shouldRequest) {
//                        shouldRequest.again(true);
//                    }
//                })
//                .callback(new PermissionUtils.SimpleCallback() {
//                    @SuppressLint("MissingPermission")
//                    @Override
//                    public void onGranted() {
//                        PhoneUtils.gotoPicFromAlbm(TTInviteFriendsJxqAct.this);
//                        Log.e("permission", "授予了权限:");
//                    }
//
//                    @Override
//                    public void onDenied() {
//                        toast("查看相册需要读取权限，请给予权限");
//                    }
//
//                })
//                .request();
//    }
//    private File fileCropUri;//需要生成一个临时文件
//        private Uri cropImageUri;//剪裁后的图片uri地址
//        try {
//            switch (requestCode) {
//                case PhoneUtils.ALBUM_REQUEST_CODE:    //调用相册后返回
//                    fileCropUri = new File(Environment.getExternalStorageDirectory().getPath() + "/" + System.currentTimeMillis() + ".jpg");
//                    if (resultCode == RESULT_OK && intent != null) {
//                        if (PhoneUtils.hasSdcard()) {
//                            cropImageUri = Uri.fromFile(fileCropUri);
//                            Uri newUri = Uri.parse(PhoneUtils.getPath(this, intent.getData()));
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                                newUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider",
//                                        new File(Objects.requireNonNull(newUri.getPath())));
//                            } else {
//                                newUri = intent.getData();
//                            }
//                            PhoneUtils.cropImageUri(this, newUri, cropImageUri, PhoneUtils.CROP_REQUEST_CODE);
//                        } else {
//                            toast("设备没有SD卡");
//                        }
//                    }
//                    break;
//                case PhoneUtils.CROP_REQUEST_CODE:     //调用剪裁后返回
//                    if (intent != null) {
//                        Bitmap image = PhoneUtils.getBitmapFromUri(cropImageUri, this);
//                        if (image != null) {
////                            BitmapDrawable drawable = new BitmapDrawable(getResources(), image);
////                            ivBg.setImageBitmap(image);
//                        }
//                    }
//                    break;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
}
