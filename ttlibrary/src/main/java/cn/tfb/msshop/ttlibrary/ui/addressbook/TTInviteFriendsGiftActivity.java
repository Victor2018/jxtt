package cn.tfb.msshop.ttlibrary.ui.addressbook;

import android.app.Activity;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;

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
import cn.tfb.msshop.ttlibrary.presenter.impl.TTInviteFriendsPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.view.ITTInviteFriendsView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author XiangBill
 * @date 2019-11-19
 * @description 邀请好友 瓜分礼包页面
 * @params
 */
public class TTInviteFriendsGiftActivity extends BaseActivity<TTInviteFriendsPresenterImpl> implements View.OnClickListener, ITTInviteFriendsView {

    private TextView tvChange;
    private TextView tvNoGift;
    private TextView tvInviteFriends;
    private ImageView ivBack;
    private RecyclerView recyclerView;
    private GiftShareAdapter giftShareAdapter;
    private TopicShareDialog topicShareDialog;
    private int selectedPosition = 0;//选中的礼包下标
    private int peopleNumber;//到场人数

    public static void gotoInviteFriendsGiftAct(Activity context) {
        Intent intent = new Intent(context, TTInviteFriendsGiftActivity.class);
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
        return R.layout.activity_tt_invite_friends_gift;
    }

    @Override
    protected void initView() {
        setTranslucentForImageViewInFragment();
        ivBack = findViewById(R.id.iv_inviteFriendsGift_back);
        tvChange = findViewById(R.id.tv_inviteFriendsGift_change);
        tvInviteFriends = findViewById(R.id.tv_inviteFriendsGift);
        tvNoGift = findViewById(R.id.tv_inviteFriendsGift_noGift);
        recyclerView = findViewById(R.id.recyclerView_inviteFriendsGift_share);
        giftShareAdapter = new GiftShareAdapter();
        RvUtils.with(this).gridLayout(3).adapter(giftShareAdapter).into(recyclerView);
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        peopleNumber = getIntent().getIntExtra(TTInviteFriendsActivity.PEOPLE_NUBMER, -1);
        mBasePresenter.getPinTuanGiftList();
    }

    @Override
    protected void registerListener() {
        tvChange.setOnClickListener(this);
        tvInviteFriends.setOnClickListener(this);
        ivBack.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.tv_inviteFriendsGift_change) {
            mBasePresenter.getPinTuanGiftList();
        } else if (viewId == R.id.tv_inviteFriendsGift) {
            if (topicShareDialog == null) {
                topicShareDialog = new TopicShareDialog();
            }
            topicShareDialog.setGiftInfo(giftShareAdapter.getItem(selectedPosition));
            topicShareDialog.show(getSupportFragmentManager(), TopicShareDialog.INVITE_GIFI_SHARE, "", R.mipmap.tt_img_share_logo);
        } else if (viewId == R.id.iv_inviteFriendsGift_back) {
            onBackPressed();
        }
    }

    @Override
    public void setPinTuanGiftList(List<GiftInfo> giftInfos) {
        if (giftInfos != null && !giftInfos.isEmpty()) {
            tvInviteFriends.setEnabled(true);
            tvNoGift.setVisibility(View.GONE);
            giftShareAdapter.setNewData(giftInfos);
        }else{
            tvNoGift.setVisibility(View.VISIBLE);
            tvInviteFriends.setEnabled(false);
        }
    }

    private class GiftShareAdapter extends BaseQuickAdapter<GiftInfo, BaseViewHolder> {
        GiftShareAdapter() {
            super(R.layout.activity_tt_invite_friends_gift_share_item);
            setOnItemClickListener(new OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    selectedPosition = position;
                    notifyDataSetChanged();
//                    notifyItemChanged(position);
                }
            });
        }

        @Override
        protected void convert(BaseViewHolder helper, GiftInfo item) {
            ImageView ivImg = helper.getView(R.id.iv_inviteFriendsGift_shareItemImg);
            TextView tvSelected = helper.getView(R.id.tv_inviteFriendsGift_shareItemSelected);
            RelativeLayout rlBg = helper.getView(R.id.rl_inviteFriendsGift_shareItemImg);
//            icHead.setBackgroundResource(R.drawable.shape_search_user_item);
            GlideUtils.load(mContext, item.giftPicUrl, ivImg);
            helper.setText(R.id.tv_inviteFriendsGift_shareItemName, item.giftName);
            if (helper.getAdapterPosition() == selectedPosition) {
                tvSelected.setVisibility(View.VISIBLE);
                rlBg.setBackgroundResource(R.drawable.shape_orange_line_bg);
            } else {
                tvSelected.setVisibility(View.GONE);
                rlBg.setBackgroundResource(R.drawable.shape_gray_line_bg);
            }
        }
    }

    @Override
    public void setSendGift(SendGiftInfo sendGift) {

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
    public void setShareWechat(VideoShareInfoEntity videoShareInfoEntity, int shareType) {

    }

    @Override
    public void setUserInviteInfo(InvitationInfo data) {

    }

    @Override
    public void setUserSmsInviteData(SmsInviteInfo info, boolean doNext) {

    }
}
