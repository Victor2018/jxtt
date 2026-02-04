package cn.tfb.msshop.ttlibrary.ui.addressbook;

import android.app.Activity;
import android.content.Intent;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenterImpl;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.InvitationInfo;
import cn.tfb.msshop.ttlibrary.entity.RegisterUserInfo;
import cn.tfb.msshop.ttlibrary.entity.SendGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.SmsInviteInfo;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.entity.TTGiftCount;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.presenter.ITTInviteFriendsPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTInviteFriendsPresenterImpl;
import cn.tfb.msshop.ttlibrary.view.ITTInviteFriendsView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author XiangBill
 * @date 2020-1-4
 * @description 邀请好友领取点购新人礼包
 * @params
 */

public class TTInviteFriendsNewGfitAct extends BaseActivity<TTInviteFriendsPresenterImpl> implements ITTInviteFriendsView {

    private TextView tvLast;
    private TextView tvPut;
    private ImageView ivBack;
    private ImageView ivShare;
    private TopicShareDialog topicShareDialog;

    public static void gotoInviteFriendsNewGiftAct(Activity context) {
        Intent intent = new Intent(context, TTInviteFriendsNewGfitAct.class);
//        Bundle bundle = new Bundle();
//        bundle.putInt(PEOPLE_NUBMER, peopleNumber);
//        intent.putExtras(bundle);
        context.startActivity(intent);
    }
    @Override
    protected TTInviteFriendsPresenterImpl createPresenter() {
        return new TTInviteFriendsPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_inivate_friends_gift;
    }

    @Override
    protected void initView() {
        setTranslucentForImageViewInFragment();
        tvLast = findViewById(R.id.tv_inviteFriendsGift_last);
        tvPut = findViewById(R.id.tv_inviteFriendsGift_put);
        ivBack = findViewById(R.id.iv_inviteBack);
        ivShare = findViewById(R.id.iv_inviteFriendsGift_share);
    }

    private void spanString(String content, String colorContent, TextView textView,int color){
        try {
            int index = content.indexOf(colorContent);
            //查找當前的主题和搜索的主题一样的地方并且进行变色
            SpannableString spannableString = new SpannableString(content);
            ForegroundColorSpan colorSpan = new ForegroundColorSpan(color);
            spannableString.setSpan(colorSpan, index, index + colorContent.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            textView.setText(spannableString);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if(id ==  R.id.iv_inviteBack){
            onBackPressed();
        }else if(id ==  R.id.iv_inviteFriendsGift_share){
            if (topicShareDialog == null) {
                topicShareDialog = new TopicShareDialog();
            }
            topicShareDialog.show(getSupportFragmentManager(), TopicShareDialog.INVITE_NEW_GIFI_SHARE, "", R.mipmap.tt_img_share_logo);
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.getSendOutGiftCount();
    }

    @Override
    protected void registerListener() {
        ivBack.setOnClickListener(this);
        ivShare.setOnClickListener(this);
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
    public void setShareWechat(VideoShareInfoEntity videoShareInfoEntity, int shareType) {

    }

    @Override
    public void setUserInviteInfo(InvitationInfo data) {

    }

    @Override
    public void setUserSmsInviteData(SmsInviteInfo info, boolean doNext) {

    }

    @Override
    public void setPinTuanGiftList(List<GiftInfo> giftInfos) {

    }

    @Override
    public void setSendGift(SendGiftInfo sendGift) {

    }

    @Override
    public void setGiftCount(TTGiftCount ttGiftCount) {
        if(ttGiftCount!=null){
            if(ttGiftCount.availableCount<=0){
                tvLast.setText("今日礼包已送完，请明日再来分享");
            }else{
                spanString("今日还剩"+ttGiftCount.availableCount+"份新人礼包可领取",ttGiftCount.availableCount+"",
                        tvLast,mContext.getResources().getColor(R.color.white));
            }
            spanString("今日已送出"+ttGiftCount.sendOutCount+"份新人礼包",ttGiftCount.sendOutCount+"",
                    tvPut,mContext.getResources().getColor(R.color.color_FFFC672E));
        }
    }
}
