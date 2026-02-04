package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Message;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.GridLayoutManager;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;
import com.mvp.base.util.DataConversionUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.OtherPageVideoAdapter;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.FollowParm;
import cn.tfb.msshop.ttlibrary.entity.FollowReq;
import cn.tfb.msshop.ttlibrary.entity.MyVideoParm;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.UserInfo;
import cn.tfb.msshop.ttlibrary.entity.UserInfoParm;
import cn.tfb.msshop.ttlibrary.entity.UserInfoReq;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareInfo;
import cn.tfb.msshop.ttlibrary.fragment.OtherImageFragment;
import cn.tfb.msshop.ttlibrary.fragment.OtherVideoFragment;
import cn.tfb.msshop.ttlibrary.fragment.SquareOtherImageFragment;
import cn.tfb.msshop.ttlibrary.fragment.SquareOtherVideoFragment;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.impl.FollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UnFollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UserInfoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.TTOtherShopWindowActivity;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserPageInteractiveDataBean;
import cn.tfb.msshop.ttlibrary.view.FollowView;
import cn.tfb.msshop.ttlibrary.view.MyVideoView;
import cn.tfb.msshop.ttlibrary.view.UnFollowView;
import cn.tfb.msshop.ttlibrary.view.UserInfoView;
import cn.tfb.msshop.ttlibrary.widget.AnimatorImageView;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUserCardInfoDialog;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.CommonNavigator;
import io.reactivex.annotations.Nullable;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareUserInfoDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 设置家乡音dialog
 * -----------------------------------------------------------------
 */

@SuppressLint("ValidFragment")
public class SquareUserInfoDialog extends AbsBottomDialogFragment implements View.OnClickListener,
        UserInfoView<UserInfoReq>, MyVideoView<MyVideoReq>,MainHandler.OnMainHandlerImpl,
        FollowView<FollowReq>, UnFollowView<BaseReq>, Observer {
    private String TAG = "SquareUserInfoDialog";
    private CircleBorderImageView mCivAvatar;
    private ImageView mIvRole;
    private AnimatorImageView mAivPrimaryAgent;
    private LinearLayout mLlHomeToneLable,mLlVideoCount;
    private TextView mTvHomeToneLable;
    private TextView mTvNickName,mTvHometownNum,mTvHometown,mTvOtherVideoCount;
//    private LMRecyclerView mRvVideo;
    private TextView mTvMore;
    private RelativeLayout mRlIndicator;
    private ImageView mIvHomeToneStatus,mIvPrivateLetter,mIvWindow;
//    private TextView mTvSpecialtyStore;
    private TabIndicator tabIndicator;
    private ViewPager viewPager;
    private ImageView mIvSmartBusinessCard,mIvInStore;

    private UserInfoPresenterImpl userInfoPresenter;
    private MyVideoPresenterImpl myVideoPresenter;
    private FollowPresenterImpl followPresenter;
    private UnFollowPresenterImpl unFollowPresenter;

    private String homeToneVoiceUrl;
    private int currentPage = 1;
    private Player mPlayer;
    private int followUserId;
    private UserInfo mUserInfo;
    private FragmentManager mFragmentManager;

    private PUserPageInteractiveDataBean.InterestedManInfo pDataBeanInfo;

    private VideoSquareInfo mSquareInfo;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_user_info;
    }

    @Override
    protected void handleLayoutParams(WindowManager.LayoutParams wl) {
        super.handleLayoutParams(wl);
        wl.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);
        MainHandler.get().register(this);
        DataObservable.getInstance().addObserver(this);
        mPlayer = new Player(MainHandler.get());//初始化播放器
        userInfoPresenter = new UserInfoPresenterImpl(this);
        myVideoPresenter = new MyVideoPresenterImpl(this);
        followPresenter = new FollowPresenterImpl(this);
        unFollowPresenter = new UnFollowPresenterImpl(this);

        mCivAvatar = rootView.findViewById(R.id.civ_avatar);
        mIvRole = rootView.findViewById(R.id.iv_role);
        mAivPrimaryAgent = rootView.findViewById(R.id.iv_primary_agent);
        mLlHomeToneLable = rootView.findViewById(R.id.ll_home_tone_lable);
        mTvHomeToneLable = rootView.findViewById(R.id.tv_home_tone_lable);
        mLlVideoCount = rootView.findViewById(R.id.ll_video_count);
        mTvNickName = rootView.findViewById(R.id.tv_nickname);
        mIvPrivateLetter = rootView.findViewById(R.id.iv_private_letter);
//        mIvFollowStatus = rootView.findViewById(R.id.iv_follow_status);
        mTvHometownNum = rootView.findViewById(R.id.tv_grab_hometown_num);
        mTvHometown = rootView.findViewById(R.id.tv_hometown);
        mTvOtherVideoCount = rootView.findViewById(R.id.tv_other_video_count);
        mTvMore = rootView.findViewById(R.id.tv_more);
        mRlIndicator = rootView.findViewById(R.id.rl_indicator);
        mIvHomeToneStatus = rootView.findViewById(R.id.iv_home_tone_status);
//        mTvSpecialtyStore = rootView.findViewById(R.id.tv_specialty_store);
        mIvWindow = rootView.findViewById(R.id.iv_window);
        tabIndicator = rootView.findViewById(R.id.tab_indicator);
        viewPager = rootView.findViewById(R.id.view_pager);
        mIvSmartBusinessCard = rootView.findViewById(R.id.iv_smart_business_card);
        mIvInStore = rootView.findViewById(R.id.iv_in_store);

        mCivAvatar.setOnClickListener(this);
        mLlHomeToneLable.setOnClickListener(this);
        mIvPrivateLetter.setOnClickListener(this);
//        mIvFollowStatus.setOnClickListener(this);
//        mTvSpecialtyStore.setOnClickListener(this);
        mTvMore.setOnClickListener(this);
        mIvInStore.setOnClickListener(this);
        mIvSmartBusinessCard.setOnClickListener(this);
        mTvHometown.setOnClickListener(this);
        mIvWindow.setOnClickListener(this);

        mIvPrivateLetter.setVisibility(followUserId == TTConfig.getUserIdInt() ? View.GONE : View.VISIBLE);
//        mIvFollowStatus.setVisibility(followUserId == TTConfig.getUserIdInt() ? View.GONE : View.VISIBLE);
        mTvHomeToneLable.setText(followUserId == TTConfig.getUserIdInt() ? "我的家乡话" : "他的家乡话");

        initTabPager();

        initData();
    }

    private void initTabPager () {
        if (mFragmentManager == null) return;
        if (viewPager == null) return;
        if (tabIndicator == null) return;

        List<Fragment> fragmentList = new ArrayList<>();
        fragmentList.add(SquareOtherVideoFragment.newInstance(followUserId));
        fragmentList.add(SquareOtherImageFragment.newInstance(followUserId));
        List<CharSequence> titleList = new ArrayList<>();
        titleList.add("视频(0)");
        titleList.add("图文(0)");
        CustomPagerAdapter mPagerAdapter = new CustomPagerAdapter(getChildFragmentManager(), fragmentList, titleList);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(fragmentList.size());
        tabIndicator.setupWithViewPager(viewPager);
    }

    private void initData () {
        sendUserInfoRequest();
        sendMyVideoRequest();
    }

    private void sendUserInfoRequest () {
        if (userInfoPresenter == null) return;
        UserInfoParm parm = new UserInfoParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;
        parm.loginToken = TTConfig.getUserLoginToken();

        HashMap<String,Object> pointMap = new HashMap<>();
        pointMap.put("Log_type","Click_picture");
        pointMap.put("Action_time",System.currentTimeMillis());
        pointMap.put("Target_UserId",followUserId);
        parm.BuriedPointParamter = NetWorkRequest.getPoint(pointMap);

        userInfoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.USER_INFO_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
    }

    private void showUserInfo(UserInfoReq data,String msg) {
        if (data == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        mUserInfo = data.result;

        pDataBeanInfo = new PUserPageInteractiveDataBean.InterestedManInfo();
        pDataBeanInfo.Type = 5;
        pDataBeanInfo.Phone = mUserInfo.mbphn;
        pDataBeanInfo.InterestedMan_Id = followUserId+"";

        String userName = data.result.username;
        if (!TextUtils.isEmpty(userName)) {
            userName = userName.replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2");
            if (userName.length() > 13) {
                userName = userName.substring(0,12) + "...";
            }
        }
        mTvNickName.setText(userName);

        String addr = data.result.address;
        if (!TextUtils.isEmpty(addr)) {
            if (addr.length() > 17) {
                addr = addr.substring(0,17) + "...";
            }
        }
        mTvHometown.setText(addr);
            if (data.result.dfml) {
                Drawable drawable = mContext.getResources().getDrawable(R.mipmap.ic_mypage_addr);
                drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
                mTvHometown.setCompoundDrawables(null, null, drawable, null);
            } else {
                mTvHometown.setCompoundDrawables(null, null, null, null);
            }
        mTvHometownNum.setText(data.result.hometownNum);
        if (data.result.headlineHomeAddress != null) {
            mIvSmartBusinessCard.setVisibility(data.result.headlineHomeAddress.setCardSwith == 0 ? View.GONE : View.VISIBLE);
        }
        if (followUserId == TTConfig.getUserIdInt()) {
            mIvSmartBusinessCard.setVisibility(View.VISIBLE);
        }
        try {
            Glide.with(mContext).load(data.result.userLog).placeholder(R.mipmap.ic_avatar_place_holder).override(400,400).centerCrop().into(mCivAvatar);
        }catch (Exception e){
            e.printStackTrace();
        }
//        mTvSpecialtyStore.setVisibility(TextUtils.isEmpty(data.result.shopId) ? View.GONE : View.VISIBLE);
        mIvInStore.setVisibility(TextUtils.isEmpty(mUserInfo.shopId)? View.GONE : View.VISIBLE);

        refreshFollowStatus(data.result.isFollow);

        if (data.result.imType == 1) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_add_friend);
        } else if (data.result.imType == 2) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.result.imType == 3) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.result.imType == 4) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
        }
        mIvWindow.setVisibility(data.result.isWindow == 1?View.VISIBLE:View.GONE);


        if (data.result.headPicType == 1) {//普通用户
            mIvRole.setVisibility(View.GONE);
            mAivPrimaryAgent.setVisibility(View.GONE);
        } else if (data.result.headPicType == 2) {//村文建代表
            mIvRole.setVisibility(View.VISIBLE);
            mAivPrimaryAgent.setVisibility(View.GONE);
            mIvRole.setImageResource(R.mipmap.ic_square_user_marker_village_representative);
        } else if (data.result.headPicType == 3) {//站长
            mIvRole.setVisibility(View.VISIBLE);
            mAivPrimaryAgent.setVisibility(View.GONE);
            mIvRole.setImageResource(R.mipmap.ic_square_user_marker_webmaster);
        } else if (data.result.headPicType == 4) {//一级代理商
            mIvRole.setVisibility(View.GONE);
            mAivPrimaryAgent.setVisibility(View.VISIBLE);
        } else if (data.result.headPicType == 5) {//店长
            mIvRole.setVisibility(View.VISIBLE);
            mAivPrimaryAgent.setVisibility(View.GONE);
            mIvRole.setImageResource(R.mipmap.ic_square_user_marker_store_manager);
        }

    }

    private void refreshFollowStatus (int status) {
       /* if (status == 0) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_userinfo_follow);
        } else if (status == 1) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_other_page_followed);
        } else if (status == 2) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_other_page_utual_concern);
        }*/
    }

    private void sendMyVideoRequest () {
        if (myVideoPresenter == null) return;
        MyVideoParm parm = new MyVideoParm();
        parm.type = followUserId == TTConfig.getUserIdInt() ? 1 : 2;

        parm.pageNo = currentPage;
        parm.pageSize = 3;
        parm.userId = followUserId;
        parm.followUserId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        myVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_VIDEO_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
    }

    private void showMyVideoData (MyVideoReq data,String msg) {
        if (data == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        mTvOtherVideoCount.setText("(" + data.result.videoNum + ")");

        mLlHomeToneLable.setVisibility(TextUtils.isEmpty(data.result.voiceUrl) ? View.GONE : View.VISIBLE);
        homeToneVoiceUrl = data.result.voiceUrl;

        mLlHomeToneLable.setVisibility(TextUtils.isEmpty(homeToneVoiceUrl) ? View.INVISIBLE : View.VISIBLE);

    }

    private void sendFollowRequest () {
        if (followPresenter == null) return;
        FollowParm parm = new FollowParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;

        followPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.FOLLOW_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));

        PromptHelper.showLoadingDialog(mContext, mContext.getString(R.string.loading));
    }

    private void sendUnFollowRequest () {
        if (unFollowPresenter == null) return;
        FollowParm parm = new FollowParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;

        unFollowPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.UNFOLLOW_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));

        PromptHelper.showLoadingDialog(mContext, mContext.getString(R.string.loading));
    }

    private void unFollowAction () {
        if (mFragmentManager == null) return;
        final TTMsgDialog unFollowConfirmDialog = new TTMsgDialog()
                .setMsg(getString(R.string.unfollow_tip));
        unFollowConfirmDialog.setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendUnFollowRequest();
                unFollowConfirmDialog.dismiss();
            }
        });
        unFollowConfirmDialog.show(mFragmentManager,"UnFollowConfirmDialog");
    }

    @Override
    public void dismiss() {
        super.dismiss();
        MainHandler.get().unregister(this);
        DataObservable.getInstance().deleteObserver(this);
        if (userInfoPresenter != null) {
            userInfoPresenter.detachView();
            userInfoPresenter = null;
        }
        if (myVideoPresenter != null) {
            myVideoPresenter.detachView();
            myVideoPresenter = null;
        }
        if (followPresenter != null) {
            followPresenter.detachView();
            followPresenter = null;
        }
        if (unFollowPresenter != null) {
            unFollowPresenter.detachView();
            unFollowPresenter = null;
        }
        if (mPlayer != null) {
            mPlayer.close();
            mPlayer = null;
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.civ_avatar) {
            if (followUserId == TTConfig.getUserIdInt()) {
                MyPageActivity.intentStart(mContext);
            } else {
                if (mUserInfo != null) {
                    if (mUserInfo.setPrivacy == 1) {
                        ToastUtils.show(mContext,getString(R.string.user_turned_on_privacy_settings));
                        return;
                    }
                }
                PointPathListManage.setClickName(PointConstant.SquarePage.CLICK_DIALOG_USER_PIC);
                OtherPageActivity.intentStart(mContext,followUserId,OtherPageActivity.SOURCE_SQUARE);
            }
        } else if (id == R.id.ll_home_tone_lable) {
            playHometownVoice();
        } else if (id == R.id.iv_private_letter) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(mContext);
                dismiss();
                return;
            }
            if (mUserInfo != null) {
                if (mUserInfo.imType != 1 && mUserInfo.imType != 4) {
                    TTConfig.intentImAct(mContext, mUserInfo.mbphn, mUserInfo.truename, mUserInfo.userLog);
                    PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(3);
                    if (mSquareInfo!=null){
                        pDataBeanInfo.setLocation(mSquareInfo.latitude+"",mSquareInfo.longitude+"");
                    }
                    bean.setInterestedMan_Info(pDataBeanInfo);
                    SensorsUtils.track(bean);
                } else if (mUserInfo.imType == 1){
//                    showEndOfAddingFrendsTipDlg();
                    showLoading();
                    TTConfig.addFriends(followUserId, mUserInfo.mbphn, new TTIMListener() {
                        @Override
                        public void onImResult(boolean bool, int i, String msg) {
                            dismissLoading();
                            if (bool || i == 4) {
                                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                ToastUtils.show(mContext,"好友申请发送成功");
                                mUserInfo.imType = 4;
                                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(2);
                                bean.setInterestedMan_Info(pDataBeanInfo);
                                SensorsUtils.track(bean);
                            }else if (i == 2){
                                TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                                dialog.show(getChildFragmentManager(), "TTAddFriendFullDialog");
                            }else{
                                ToastUtils.show(mContext,msg);
                            }
                        }
                    });
                }
            }
        }
        /*else if (id == R.id.iv_follow_status) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(mContext);
                dismiss();
                return;
            }
            if (mUserInfo == null) {
                ToastUtils.show(mContext,R.string.data_error);
                return;
            }
            if (mUserInfo.isFollow == 0) {
                sendFollowRequest();
            } else if (mUserInfo.isFollow == 1) {
                unFollowAction();
            } else if (mUserInfo.isFollow == 2) {
                unFollowAction();
            }
        }*/
//        else if (id == R.id.tv_specialty_store) {
//            if (mUserInfo != null) {
//                TTConfig.goShop(mContext,mUserInfo.shopId);
//            }
//        }
        else if (id == R.id.tv_more) {
            if (followUserId == TTConfig.getUserIdInt()) {
                MyPageActivity.intentStart(mContext);
            } else {
                OtherPageActivity.intentStart(mContext,followUserId,OtherPageActivity.SOURCE_SQUARE);
            }
        } else if (id == R.id.iv_in_store) {
            if (mUserInfo != null) {
                TTConfig.goShop(mContext,mUserInfo.shopId);
            }
        } else if (id == R.id.iv_smart_business_card) {
            TTUserCardInfoDialog dialog = new TTUserCardInfoDialog();
            dialog.show(getChildFragmentManager(),followUserId);
        } else if (id == R.id.tv_hometown) {
            if (mUserInfo == null) {
                ToastUtils.show(mContext,R.string.data_error);
                return;
            }
            if (!mUserInfo.dfml) return;
            if (mUserInfo.headlineHomeAddress == null) {
                ToastUtils.show(mContext,R.string.data_error);
                return;
            }
            WebActivity2.newInstance(mContext,"地方名录",
                    TTConstant.getTtDirectory(mUserInfo.headlineHomeAddress.provinceId,mUserInfo.headlineHomeAddress.townId+""));
        } else if (id == R.id.iv_window) {
            TTOtherShopWindowActivity.start(mContext,followUserId);
        }
    }


    private LoadingDialog mLoadingDialog;

    private void showLoading() {
        if (mLoadingDialog == null)
            mLoadingDialog = new LoadingDialog(getContext());
        mLoadingDialog.show();
    }

    private void dismissLoading() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }



    /**
     * 显示添加好友次数用户dialog
     */
    private void  showEndOfAddingFrendsTipDlg () {
        EndOfAddingFriendsTipDialog endOfAddingFriendsTipDialog = new EndOfAddingFriendsTipDialog();
        endOfAddingFriendsTipDialog.show(mFragmentManager,"EndOfAddingFrendsTipDlg");
    }

    @Override
    public void OnMyVideo(MyVideoReq data, String msg) {
        if (mContext == null) return;
        PromptHelper.dismissLoadingDialog();
        showMyVideoData(data,msg);
    }

    @Override
    public void OnUserInfo(UserInfoReq data, String msg) {
        if (mContext == null) return;
        PromptHelper.dismissLoadingDialog();
        showUserInfo(data,msg);
    }


    private void playHometownVoice () {
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.pause();
                mRlIndicator.setVisibility(View.GONE);
                mIvHomeToneStatus.setVisibility(View.VISIBLE);
            } else {
                mRlIndicator.setVisibility(View.VISIBLE);
                mIvHomeToneStatus.setVisibility(View.GONE);
                if (!TextUtils.isEmpty(mPlayer.getLastPlayUrl())) {
                    if (mPlayer.getLastPlayUrl().equals(homeToneVoiceUrl)) {
                        //如果没有播放完则继续播放，播放完毕就重新播放
                        if (mPlayer.getCurrentPosition() < mPlayer.getDuration()) {
                            mPlayer.resume();
                            return;
                        }
                    }
                }
                mPlayer.playUrl(homeToneVoiceUrl,false);
            }
        }
    }

    @Override
    public void handleMainMessage(Message message) {
        if (mContext == null) return;
        switch (message.what) {
            case Player.PLAYER_PREPARING:
                break;
            case Player.PLAYER_BUFFERING_START:
                break;
            case Player.PLAYER_BUFFERING_END:
                break;
            case Player.PLAYER_PREPARED:
                break;
            case Player.PLAYER_PROGRESS_INFO:
                break;
            case Player.PLAYER_COMPLETE:
                mRlIndicator.setVisibility(View.GONE);
                mIvHomeToneStatus.setVisibility(View.VISIBLE);
                break;
            case Player.PLAYER_ERROR:
                break;
            case Player.PLAYER_SEEK_END:
                break;
        }
    }

    @Nullable
    public static Activity findActivity(Context context) {
        if (context instanceof Activity) {
            return (Activity) context;
        }
        if (context instanceof ContextWrapper) {
            ContextWrapper wrapper = (ContextWrapper) context;
            return findActivity(wrapper.getBaseContext());
        } else {
            return null;
        }
    }

    @Override
    public void OnFollow(FollowReq data, String msg) {
        if (mContext == null) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        if (mUserInfo != null) {
            mUserInfo.isFollow = data.result;
        }
        refreshFollowStatus(data.result);
        if (mSquareInfo!=null) {
            pDataBeanInfo.setLocation(mSquareInfo.latitude+"",mSquareInfo.longitude+"");
        }
        PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(4);
        bean.setInterestedMan_Info(pDataBeanInfo);
        SensorsUtils.track(bean);
    }

    @Override
    public void OnUnFollow(BaseReq data, String msg) {
        if (mContext == null) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        if (mUserInfo != null) {
            mUserInfo.isFollow = 0;
        }
        refreshFollowStatus(0);
        if (mSquareInfo!=null) {
            pDataBeanInfo.setLocation(mSquareInfo.latitude+"",mSquareInfo.longitude+"");
        }
        PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(6);
        bean.setInterestedMan_Info(pDataBeanInfo);
        SensorsUtils.track(bean);
    }

    @Override
    public void update(Observable observable, Object data) {
        Loger.e(TAG,"update()...");
        if (data instanceof Integer) {
            int action = (int) data;
            if (action == Constant.Action.REFRESH_FOLLOW_STATUS) {
                sendUserInfoRequest();
            } else if (action == Constant.Action.MODIFY_AVATAR_SUCCESS) {
                sendUserInfoRequest();
            } else if (action == Constant.Action.DISMISS_SQUARE_USER_DLG) {
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        dismiss();
                    }
                });
            } else if (action == Constant.Action.LOGIN_SUCCESS) {
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        dismiss();
                    }
                });
            } else if (action == Constant.Action.EXIT_LOGIN) {
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        dismiss();
                    }
                });
            }
        }
    }


    public void setFollowUserVideoSquareInfo(VideoSquareInfo info){
        mSquareInfo = info;
        followUserId = info.userId;
    }

    public void setFollowUserId (int userId) {
        followUserId = userId;
    }

    public void setFragmentManager (FragmentManager fragmentManager) {
        mFragmentManager = fragmentManager;
    }

    public void setViewPagerTitle (String title,int position) {
        if (tabIndicator == null) return;
        if (TextUtils.isEmpty(title)) return;
        if (tabIndicator.getChildCount() == 0) return;

        CommonNavigator commonNavigator = (CommonNavigator)tabIndicator.getChildAt(0);
        TextView mTvVideoTitle = (TextView) commonNavigator.getPagerTitleView(position);

        mTvVideoTitle.setText(title);
    }

    public void setHomeToneLableVisible (int visible) {
        if (mLlHomeToneLable == null) return;
        mLlHomeToneLable.setVisibility(visible);
    }

    public void setHomeToneVoiceUrl(String homeToneVoiceUrl) {
        this.homeToneVoiceUrl = homeToneVoiceUrl;
        if (mLlHomeToneLable == null) return;
        mLlHomeToneLable.setVisibility(TextUtils.isEmpty(homeToneVoiceUrl) ? View.INVISIBLE : View.VISIBLE);
    }

}
