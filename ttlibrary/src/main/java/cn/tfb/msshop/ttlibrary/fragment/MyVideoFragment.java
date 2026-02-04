package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.util.DataConversionUtil;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyPageVideoAdapter;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.MyPageConfigureReq;
import cn.tfb.msshop.ttlibrary.entity.MyVideoParm;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.VideoDeleteParm;
import cn.tfb.msshop.ttlibrary.holder.MyPageVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyPageConfigruePresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.VideoDeletePresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageSelectVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.CommonTipDialog;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.MyPageConfigureView;
import cn.tfb.msshop.ttlibrary.view.MyVideoView;
import cn.tfb.msshop.ttlibrary.view.VideoDeleteView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: DownloadAppFragment.java
 * Author: Victor
 * Date: 2019/5/23 17:07
 * Description: 个人主页视频 Fragment
 * -----------------------------------------------------------------
 */
public class MyVideoFragment extends BaseFragment implements AdapterView.OnItemClickListener,
        View.OnClickListener,MyVideoView<MyVideoReq>, MyPageConfigureView<MyPageConfigureReq>,
        VideoDeleteView<BaseReq> {
    private String TAG = "MyVideoFragment";
    private static final String ID_KEY = "ID_KEY";
    private MyPageActivity mActivity;
    private LinearLayout mLlNoVideoTip;
    private LMRecyclerView mRvVideo;
    private ImageView mIvGiftGivingNotify;
    private ImageView mTvPublicImg;
    private MyPageVideoAdapter myPageVideoAdapter;
    private GridLayoutManager gridLayoutManager;
    private MyVideoPresenterImpl myVideoPresenter;
    private MyPageConfigruePresenterImpl myPageConfigruePresenter;
    private VideoDeletePresenterImpl videoDeletePresenter;

    private int currentPage = 1;
    private int deletePosition = -1;
    private int videoNum;

    @Override
    public boolean handleBackEvent() {
        return false;
    }

    public static MyVideoFragment newInstance () {
        MyVideoFragment fragment = new MyVideoFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ID_KEY,0);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static MyVideoFragment newInstance (int id) {
        MyVideoFragment fragment = new MyVideoFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ID_KEY,id);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initialize();
        initData();
    }

    @Override
    public void freshFragData() {
    }

    @Override
    protected int getLayoutResource() {
        return R.layout.frag_mypage_video;
    }

    private void initialize () {
        mActivity = (MyPageActivity) getActivity();
        myVideoPresenter = new MyVideoPresenterImpl(this);
        myPageConfigruePresenter = new MyPageConfigruePresenterImpl(this);
        videoDeletePresenter = new VideoDeletePresenterImpl(this);

        mLlNoVideoTip = rootView.findViewById(R.id.ll_no_vodeo_tip);
        mRvVideo = rootView.findViewById(R.id.rv_my_page_video);
        mTvPublicImg = rootView.findViewById(R.id.tv_public_img);

        gridLayoutManager = new GridLayoutManager(mActivity, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (myPageVideoAdapter.isHeaderView(position) || myPageVideoAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvVideo.setLayoutManager(gridLayoutManager);

        myPageVideoAdapter = new MyPageVideoAdapter(mActivity, this);
        myPageVideoAdapter.setHeaderVisible(false);
        myPageVideoAdapter.setFooterVisible(false);
        myPageVideoAdapter.setEndTextColor(R.color.color_BDBDBD);

        mRvVideo.setAdapter(myPageVideoAdapter);

        mRvVideo.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendMyVideoRequest();
            }
        });
        mTvPublicImg.setOnClickListener(this);


    }

    private void initData () {
        Bundle bundle = getArguments();
        if (bundle != null) {
            if (bundle.containsKey(ID_KEY)) {
                fragmentId = bundle.getInt(ID_KEY);
            }
        }
        sendMyPageConfigrueRequest();
    }

    private void sendMyVideoRequest() {
        if (myVideoPresenter == null) return;
        MyVideoParm parm = new MyVideoParm();
        parm.type = 1;
        parm.pageNo = currentPage;
        parm.pageSize = WebConfig.PERSONAL_VIDEO_PAGE_SIZE;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        myVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_VIDEO_URL),
                WebConfig.getHttpHeaderParm(mActivity), JSON.toJSONString(parm));
    }

    private void showMyVideoData(MyVideoReq data, String msg) {
        Log.e(TAG, "showMyVideoData().....");
        if (data == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity, msg);
            return;
        }
        if (data.result == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity, msg);
            return;
        }
        videoNum = data.result.videoNum;
        mActivity.setViewPagerTitle("视频(" + videoNum + ")",0);
        mActivity.setVideoCount(videoNum);

        myPageVideoAdapter.setFooterVisible(true);

        if (data.result.data == null) {
            if (currentPage == 1) {
                mLlNoVideoTip.setVisibility(View.VISIBLE);
                mRvVideo.setVisibility(View.INVISIBLE);
                myPageVideoAdapter.clear();
                myPageVideoAdapter.notifyDataSetChanged();
            } else {
                mRvVideo.setHasMore(false);
                myPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
        if (currentPage == 1) {
            myPageVideoAdapter.clear();
            mLlNoVideoTip.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
            mRvVideo.setVisibility(data.result.data.size() == 0 ? View.INVISIBLE : View.VISIBLE);
        } else {
            mRvVideo.setVisibility(View.VISIBLE);
        }

        myPageVideoAdapter.setFooterVisible(true);
        myPageVideoAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PERSONAL_VIDEO_PAGE_SIZE) {
            mRvVideo.setHasMore(false);
            myPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvVideo.setHasMore(true);
            myPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        myPageVideoAdapter.notifyDataSetChanged();

    }

    private void sendMyPageConfigrueRequest() {
        if (myPageConfigruePresenter == null) return;
        myPageConfigruePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MYPAGE_CONFIGURE_INFO_URL),
                WebConfig.getHttpHeaderParm(mActivity), null);

    }

    private void sendVideoDeleteRequest (int id) {
        if (videoDeletePresenter == null) return;
        VideoDeleteParm parm = new VideoDeleteParm();
        parm.videoId = id;
        videoDeletePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.VIDEO_DELETE_URL),
                WebConfig.getHttpHeaderParm(mActivity), JSON.toJSONString(parm));
    }
    TTMsgDialog videoDeleteTipDialog;
    private void deleteVideoAction(final int id) {
        videoDeleteTipDialog = new TTMsgDialog();
        videoDeleteTipDialog.setMsg("确定删除本条视频吗？");
        videoDeleteTipDialog.setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendVideoDeleteRequest(id);
                videoDeleteTipDialog.dismiss();
            }
        });
        videoDeleteTipDialog.show(getChildFragmentManager(),"VideoDeleteTipDlg");
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        currentPage = 1;
        sendMyVideoRequest();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (myVideoPresenter != null) {
            myVideoPresenter.detachView();
            myVideoPresenter = null;
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (id == MyPageVideoContentViewHolder.ONITEM_DELETE_CLICK) {
            deletePosition = position;
            deleteVideoAction(myPageVideoAdapter.getItem(position).getId());
        } else if (id == MyPageVideoContentViewHolder.ONITEM_CLICK) {
            PointPathListManage.setClickName(PointConstant.MeInfoPage.CLICK_VIDEO);
            TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_MY_VIDEO,
                    currentPage, WebConfig.PERSONAL_VIDEO_PAGE_SIZE, myPageVideoAdapter.getDatas(), position);
        }
    }

    @Override
    public void OnMyVideo(MyVideoReq data, String msg) {
        if (mActivity == null) return;
        showMyVideoData(data, msg);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_gift_giving) {
            TTUserAccount userAccount = TTConfig.userAccount;
            if (userAccount == null) {
                ToastUtils.show(mActivity, R.string.log_first);
                return;
            }
            if (myPageVideoAdapter != null) {
                if (myPageVideoAdapter.getItemCount() == 0) {
                    ToastUtils.show(mActivity, R.string.gift_giving_no_video);
                    return;
                }
            }
            MyPageSelectVideoActivity.intentStart(mActivity);
        }else if (id == R.id.tv_public_img || id == R.id.tv_public){
            TTVideoRecodeManage.getInstance().startRecordVideoPage(mActivity,getChildFragmentManager());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (myPageConfigruePresenter != null) {
            myPageConfigruePresenter.detachView();
            myPageConfigruePresenter = null;
        }
    }

    @Override
    public void OnMyPageConfigure(MyPageConfigureReq data, String msg) {
        if (data != null) {
            if (data.result != null) {
//                mActivity.setBottomIconVisible(data.result.configure2 == 0 ? View.GONE : View.VISIBLE);
            }
        }
    }

    @Override
    public void OnVideoDelete(BaseReq data, String msg) {
        if (mActivity == null) return;
        if (myPageVideoAdapter == null) return;
        if (data == null) {
            ToastUtils.show(mActivity,msg);
            return;
        }
        if (myPageVideoAdapter.getDatas() != null && myPageVideoAdapter.getDatas().size() > 0) {
            if (deletePosition >= 0 && deletePosition < myPageVideoAdapter.getDatas().size()) {
                myPageVideoAdapter.removeItem(deletePosition);
                myPageVideoAdapter.notifyDataSetChanged();
                videoNum--;
            }
        }
        int count = videoNum > 0 ? videoNum : 0;
        mActivity.setViewPagerTitle("视频(" + count  + ")",0);
        mActivity.setVideoCount(count);
        ToastUtils.show(mActivity,"删除成功!");

        if (count == 0) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
        }

    }
}
