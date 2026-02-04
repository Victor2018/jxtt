package cn.tfb.msshop.ttlibrary.fragment;

import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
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
import cn.tfb.msshop.ttlibrary.adapter.MyPageImagesAdapter;
import cn.tfb.msshop.ttlibrary.adapter.OtherPageImagesAdapter;
import cn.tfb.msshop.ttlibrary.entity.MyImagesParm;
import cn.tfb.msshop.ttlibrary.entity.MyImagesReq;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyImagesPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.TTViewPhotoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareUserInfoDialog;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.MyImagesView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: OtherImageFragment.java
 * Author: Victor
 * Date: 2019/9/19 17:05
 * Description:
 * -----------------------------------------------------------------
 */
public class SquareOtherImageFragment extends BaseFragment implements AdapterView.OnItemClickListener,
        MyImagesView<MyImagesReq>, View.OnClickListener {
    protected static final String FOLLOW_USER_ID_KEY = "FOLLOW_USER_ID_KEY";

    private String TAG = "SquareOtherImageFragment";
    private static final String ID_KEY = "ID_KEY";
    private Activity mActivity;
    private TextView mTvNoData;
    private LMRecyclerView mRvImages;
    private TextView mTvMore;

    private OtherPageImagesAdapter otherPageImagesAdapter;
    private GridLayoutManager gridLayoutManager;
    private MyImagesPresenterImpl myImagesPresenter;

    private int currentPage = 1;
    private int followUserId;

    public static SquareOtherImageFragment newInstance (int followUserId) {
        SquareOtherImageFragment fragment = new SquareOtherImageFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(FOLLOW_USER_ID_KEY,followUserId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutResource() {
        return R.layout.frag_square_other_image;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initialize();
        initData();
    }

    @Override
    public boolean handleBackEvent() {
        return false;
    }

    @Override
    public void freshFragData() {

    }

    private void initialize () {
        mActivity = getActivity();
        myImagesPresenter = new MyImagesPresenterImpl(this);

        mTvNoData = rootView.findViewById(R.id.tv_no_data);
        mRvImages = rootView.findViewById(R.id.rv_my_page_images);
        mTvMore = rootView.findViewById(R.id.tv_more);

        gridLayoutManager = new GridLayoutManager(mActivity, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (otherPageImagesAdapter.isHeaderView(position) || otherPageImagesAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvImages.setLayoutManager(gridLayoutManager);

        otherPageImagesAdapter = new OtherPageImagesAdapter(mActivity, this);
        otherPageImagesAdapter.setHeaderVisible(false);
        otherPageImagesAdapter.setFooterVisible(false);
        otherPageImagesAdapter.setEndTextColor(R.color.color_BDBDBD);

        mRvImages.setAdapter(otherPageImagesAdapter);

        mTvMore.setOnClickListener(this);

    }

    private void initData () {
        followUserId = getArguments().getInt(FOLLOW_USER_ID_KEY);
        sendMyImagesRequest();
    }

    private void sendMyImagesRequest() {
        if (myImagesPresenter == null) return;
        MyImagesParm parm = new MyImagesParm();
        parm.loginToken = TTConfig.getUserLoginToken();
        parm.type = followUserId == TTConfig.getUserIdInt() ? 1 : 2;
        parm.pageNo = currentPage;
        parm.pageSize = 3;
        parm.userId = followUserId;
        myImagesPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_IMAGES_URL),
                WebConfig.getHttpHeaderParm(mActivity), JSON.toJSONString(parm));
    }

    private void showMyImagesData(MyImagesReq data, String msg) {
        Log.e(TAG, "showMyImagesData().....");
        if (data == null) {
            mTvNoData.setVisibility(View.VISIBLE);
            mRvImages.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity, msg);
            return;
        }
        if (data.result == null) {
            mTvNoData.setVisibility(View.VISIBLE);
            mRvImages.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity, msg);
            return;
        }
        SquareUserInfoDialog squareUserInfoDialog = (SquareUserInfoDialog) getParentFragment();
        squareUserInfoDialog.setViewPagerTitle("图文(" + data.result.imagesCount + ")",1);

        mTvMore.setVisibility(data.result.imagesCount >= 3 ? View.VISIBLE : View.GONE);

        if (data.result.data == null) {
            if (currentPage == 1) {
                mTvNoData.setVisibility(View.VISIBLE);
                mRvImages.setVisibility(View.INVISIBLE);
                otherPageImagesAdapter.clear();
                otherPageImagesAdapter.notifyDataSetChanged();
            } else {
                mRvImages.setHasMore(false);
                otherPageImagesAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
        if (currentPage == 1) {
            otherPageImagesAdapter.clear();
            mTvNoData.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
            mRvImages.setVisibility(data.result.data.size() == 0 ? View.INVISIBLE : View.VISIBLE);
        } else {
            mRvImages.setVisibility(View.VISIBLE);
        }

        otherPageImagesAdapter.setFooterVisible(true);
        otherPageImagesAdapter.add(data.result.data);

        mRvImages.setHasMore(false);
        otherPageImagesAdapter.setLoadState(LeaderBoardAdapter.LOADING_COMPLETE);
        otherPageImagesAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (myImagesPresenter != null) {
            myImagesPresenter.detachView();
            myImagesPresenter = null;
        }
    }

    @Override
    public void OnMyImages(MyImagesReq data, String msg) {
        if (mActivity == null) return;
        showMyImagesData(data, msg);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        TTViewPhotoActivity.start(mActivity, otherPageImagesAdapter.datas.get(position));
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
