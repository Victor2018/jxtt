package cn.tfb.msshop.ttlibrary.fragment;

import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.util.DataConversionUtil;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.OtherPageVideoAdapter;
import cn.tfb.msshop.ttlibrary.entity.MyVideoParm;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareUserInfoDialog;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.MyVideoView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: OtherVideoFragment.java
 * Author: Victor
 * Date: 2019/9/19 16:24
 * Description:
 * -----------------------------------------------------------------
 */
public class SquareOtherVideoFragment extends BaseFragment implements AdapterView.OnItemClickListener,
        MyVideoView<MyVideoReq>, View.OnClickListener {
    private String TAG = "OtherVideoFragment";
    protected static final String FOLLOW_USER_ID_KEY = "FOLLOW_USER_ID_KEY";
    private Activity mActivity;
    private LMRecyclerView mRvVideo;
    private LinearLayout mLlVideo;
    private TextView mTvNoData;
    private TextView mTvMore;

    private OtherPageVideoAdapter otherPageVideoAdapter;
    private GridLayoutManager gridLayoutManager;

    private MyVideoPresenterImpl myVideoPresenter;
    private int currentPage = 1;
    private int followUserId;

    public static SquareOtherVideoFragment newInstance (int followUserId) {
        SquareOtherVideoFragment fragment = new SquareOtherVideoFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(FOLLOW_USER_ID_KEY,followUserId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public boolean handleBackEvent() {
        return false;
    }


    @Override
    protected int getLayoutResource() {
        return R.layout.frag_square_other_video;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initialize();
        initData();
    }

    private void initialize() {
        mActivity = getActivity();
        mRvVideo = rootView.findViewById(R.id.rv_video);
        mTvNoData = rootView.findViewById(R.id.tv_no_data);
        mLlVideo = rootView.findViewById(R.id.ll_video);
        mTvMore = rootView.findViewById(R.id.tv_more);

        myVideoPresenter = new MyVideoPresenterImpl(this);

        gridLayoutManager = new GridLayoutManager(mActivity, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (otherPageVideoAdapter.isHeaderView(position) || otherPageVideoAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvVideo.setLayoutManager(gridLayoutManager);

        otherPageVideoAdapter = new OtherPageVideoAdapter(mActivity,this);
        otherPageVideoAdapter.setHeaderVisible(false);
        otherPageVideoAdapter.setFooterVisible(false);
        otherPageVideoAdapter.setEndTextColor(R.color.color_BDBDBD);
        mRvVideo.setAdapter(otherPageVideoAdapter);

        mTvMore.setOnClickListener(this);

    }

    private void initData(){
        followUserId = getArguments().getInt(FOLLOW_USER_ID_KEY);
        sendMyVideoRequest();
    }

    private void sendMyVideoRequest () {
        if (myVideoPresenter == null) return;
        MyVideoParm parm = new MyVideoParm();
        parm.type = followUserId == TTConfig.getUserIdInt() ? 1 : 2;
        parm.pageNo = currentPage;
        parm.pageSize = 3;
        parm.userId = followUserId;
        parm.loginToken = TTConfig.getUserLoginToken();

        parm.followUserId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        myVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_VIDEO_URL),
                WebConfig.getHttpHeaderParm(mActivity), JSON.toJSONString(parm));
    }

    private void showMyVideoData (MyVideoReq data,String msg) {
       if (data == null) {
            mTvNoData.setVisibility(View.VISIBLE);
            mLlVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity,msg);
            return;
        }
        if (data.result == null) {
            mTvNoData.setVisibility(View.VISIBLE);
            mLlVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity,msg);
            return;
        }
        Log.e(TAG,"showMyVideoData-data.result.videoNum = " + data.result.videoNum);
        mTvMore.setVisibility(data.result.videoNum >= 3 ? View.VISIBLE : View.GONE);

        SquareUserInfoDialog squareUserInfoDialog = (SquareUserInfoDialog) getParentFragment();
        squareUserInfoDialog.setHomeToneLableVisible(TextUtils.isEmpty(data.result.voiceUrl) ? View.GONE : View.VISIBLE);
        squareUserInfoDialog.setHomeToneVoiceUrl(data.result.voiceUrl);
        squareUserInfoDialog.setViewPagerTitle("视频(" + data.result.videoNum + ")",0);

        if (data.result.data == null) {
            if (currentPage == 1) {
                mTvNoData.setVisibility(View.VISIBLE);
                mLlVideo.setVisibility(View.INVISIBLE);
                otherPageVideoAdapter.clear();
                otherPageVideoAdapter.notifyDataSetChanged();
            } else {
                mRvVideo.setHasMore(false);
                otherPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
        if (currentPage == 1) {
            otherPageVideoAdapter.clear();
            mTvNoData.setVisibility(data.result.data.size() == 0? View.VISIBLE : View.GONE);
            mLlVideo.setVisibility(data.result.data.size() == 0? View.INVISIBLE : View.VISIBLE);
        } else {
            mLlVideo.setVisibility(View.VISIBLE);
        }

        otherPageVideoAdapter.add(data.result.data);

        mRvVideo.setHasMore(false);
        otherPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        otherPageVideoAdapter.notifyDataSetChanged();
    }

    @Override
    public void freshFragData() {

    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        PointPathListManage.setClickName(PointConstant.SquarePage.CLICK_DIALOG_VIDEO);
        TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_OTHER,
                currentPage, WebConfig.PERSONAL_VIDEO_PAGE_SIZE,otherPageVideoAdapter.getDatas(), position);
    }

    @Override
    public void OnMyVideo(MyVideoReq data, String msg) {
        if (mActivity == null) return;
        showMyVideoData(data,msg);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (myVideoPresenter != null) {
            myVideoPresenter.detachView();
            myVideoPresenter = null;
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_more) {
            if (followUserId == TTConfig.getUserIdInt()) {
                MyPageActivity.intentStart(mActivity);
            } else {
                OtherPageActivity.intentStart(mActivity,followUserId,OtherPageActivity.SOURCE_SQUARE);
            }
        }
    }
}
