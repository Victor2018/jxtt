package cn.tfb.msshop.ttlibrary.ui.addressbook;

import android.app.Activity;
import android.content.Intent;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.TTMailFriendsListAdapter;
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
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.CNPinyinFactory;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ThreadManagerUtil;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.BaseRecyclerAdapter;
import cn.tfb.msshop.ttlibrary.view.ITTInviteFriendsView;
import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.CNPinyin;
import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.CharIndexView;
import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.StickyHeaderDecoration;

/**
 * @author XiangBill
 * @date 2019-3-1
 * @description 通讯录好友
 * @params
 */

public class TTMailFriendsListActivity extends BaseActivity<ITTInviteFriendsPresenter> implements ITTInviteFriendsView {

    private CharIndexView charIndexView;
    private RecyclerView recyclerVieMailList;
    private TTMailFriendsListAdapter mailFriendsListAdapter;
    private List<CNPinyin<TTContactsInfo>> contactsInfos = new ArrayList<>();
    private List<TTContactsInfo> ttContactsInfoList = new ArrayList<>();
    private TextView tvIndex;
    private LinearLayoutManager manager;
    private int peopleNumber;
    private String giftIdKey;
    private TTContactsInfo contactsInfo;
    private SmsInviteInfo info;

    public static void start(Activity context, int peopleNumber, String giftIdKey) {
        Intent starter = new Intent(context, TTMailFriendsListActivity.class);
        starter.putExtra(TTInviteFriendsActivity.PEOPLE_NUBMER, peopleNumber);
        starter.putExtra(TTInviteFriendsActivity.GIFT_ID_KEY, giftIdKey);
        context.startActivityForResult(starter, MapVideoActivity.MAP_RESLUT_CODE);
    }

    @Override
    protected ITTInviteFriendsPresenter createPresenter() {
        return new TTInviteFriendsPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_mail_friends_list;
    }

    @Override
    protected void initView() {
        peopleNumber = getIntent().getIntExtra(TTInviteFriendsActivity.PEOPLE_NUBMER, 0);
        giftIdKey = getIntent().getStringExtra(TTInviteFriendsActivity.GIFT_ID_KEY);
        PromptHelper.showLoadingDialog(this, "玩命加载中...", true);
        recyclerVieMailList = findViewById(R.id.recyclerView_mailList);
        charIndexView = findViewById(R.id.charIndexView_mailFriends);
        tvIndex = findViewById(R.id.tv_mailFriends_index);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mailFriendsListAdapter = new TTMailFriendsListAdapter(this, contactsInfos);
        manager = new LinearLayoutManager(this);
        recyclerVieMailList.setLayoutManager(manager);
        recyclerVieMailList.setAdapter(mailFriendsListAdapter);
        recyclerVieMailList.addItemDecoration(new StickyHeaderDecoration(mailFriendsListAdapter));
        ThreadManagerUtil.start(new Runnable() {
            @Override
            public void run() {
                mBasePresenter.readMailFriendsList(TTMailFriendsListActivity.this);
//                mBasePresenter.getUserSmsInviteData(false, false);
            }
        });
    }

    @Override
    protected void registerListener() {
        mailFriendsListAdapter.setOnItemClickListener(new BaseRecyclerAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                contactsInfo = contactsInfos.get(position).data;
                if (contactsInfo.getIsRegister() == 1) {
//                    ToastUtils.showShort(TTMailFriendsListActivity.this,"该用户已经注册过了！");
                } else {
//                    if (info == null) {
                    mBasePresenter.getUserSmsInviteData(contactsInfo.getPhone(), giftIdKey, true, true);
//                    } else {
//                        PhoneUtils.gotoSendSMS(TTMailFriendsListActivity.this, contactsInfo.getPhone(), info.inviteMsg);
//                    }
                }
            }
        });
        charIndexView.setOnCharIndexChangedListener(new CharIndexView.OnCharIndexChangedListener() {
            @Override
            public void onCharIndexChanged(char currentIndex) {
                for (int i = 0; i < contactsInfos.size(); i++) {
                    if (contactsInfos.get(i).getFirstChar() == currentIndex) {
                        manager.scrollToPositionWithOffset(i, 0);
                        return;
                    }
                }
            }

            @Override
            public void onCharIndexSelected(String currentIndex) {
                if (currentIndex == null) {
                    tvIndex.setVisibility(View.INVISIBLE);
                } else {
                    tvIndex.setVisibility(View.VISIBLE);
                    tvIndex.setText(currentIndex);
                }
            }
        });
    }

    @Override
    public void setMailFriendsList(final List<TTContactsInfo> ttContactsInfoList) {
        this.ttContactsInfoList = ttContactsInfoList;
        mBasePresenter.checkPhoneState(JSON.toJSONString(ttContactsInfoList));
    }

    @Override
    public void setCheckPhoneState(List<TTContactsInfo> registerUserList) {
        PromptHelper.dismissLoadingDialog();
        try {
            final List<TTContactsInfo> finalRegisterUserList;
            if (registerUserList == null) {
                finalRegisterUserList = this.ttContactsInfoList;
            } else {
                finalRegisterUserList = registerUserList;
            }
            recyclerVieMailList.post(new Runnable() {
                @Override
                public void run() {
                    ArrayList<CNPinyin<TTContactsInfo>> cnPinyinList = CNPinyinFactory.createCNPinyinList(finalRegisterUserList);
                    if (cnPinyinList != null && cnPinyinList.size() > 0) {
                        Collections.sort(cnPinyinList);
                        contactsInfos.addAll(cnPinyinList);
                        mailFriendsListAdapter.notifyDataSetChanged();
                    }
                    PromptHelper.dismissLoadingDialog();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setUserSmsInviteData(SmsInviteInfo info, boolean doNext) {
        this.info = info;
        if (doNext && this.info != null) {
            PhoneUtils.gotoSendSMS(TTMailFriendsListActivity.this, contactsInfo == null ? "" : contactsInfo.getPhone(), info.inviteMsg);
        }
    }

    @Override
    public void setShareWechat(VideoShareInfoEntity videoShareInfoEntity, int shareType) {

    }

    @Override
    public void setUserInviteInfo(InvitationInfo data) {

    }

    @Override
    public void setPinTuanGiftList(List<GiftInfo> giftInfos) {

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
    public void setRegisterUser(List<RegisterUserInfo> registerUserList) {

    }
}
