package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyFavVideoAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyPageVideoAdapter;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.CollectionCancelParm;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.VideoCollectionParm;
import cn.tfb.msshop.ttlibrary.entity.VideoCollectionReq;
import cn.tfb.msshop.ttlibrary.holder.MyFavVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.MyPageVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.presenter.impl.CollectionCancelPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.VideoCollectionPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageSelectVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.CommonTipDialog;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.CollectionCancelView;
import cn.tfb.msshop.ttlibrary.view.VideoCollectionView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MyFavFragment.java
 * Author: Victor
 * Date: 2019/5/23 17:07
 * Description: 个人主页收藏视频 Fragment
 * -----------------------------------------------------------------
 */
public class MyFavFragment extends BaseFragment implements AdapterView.OnItemClickListener,
        View.OnClickListener, VideoCollectionView<VideoCollectionReq>, CollectionCancelView<BaseReq> {
    private String TAG = "MyFavFragment";
    private static final String ID_KEY = "ID_KEY";
    private MyPageActivity mActivity;
    private LinearLayout mLlNoVideoTip;
    private LMRecyclerView mRvVideo;
    private MyFavVideoAdapter myFavVideoAdapter;
    private GridLayoutManager gridLayoutManager;
    private VideoCollectionPresenterImpl videoCollectionPresenter;
    private CollectionCancelPresenterImpl collectionCancelPresenter;

    private int currentPage = 1;
    private int deletePosition = -1;
    private int countNum;

    @Override
    public boolean handleBackEvent() {
        return false;
    }

    public static MyFavFragment newInstance () {
        MyFavFragment fragment = new MyFavFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ID_KEY,0);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static MyFavFragment newInstance (int id) {
        MyFavFragment fragment = new MyFavFragment();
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
        return R.layout.frag_mypage_collection_video;
    }

    private void initialize () {
        mActivity = (MyPageActivity) getActivity();
        videoCollectionPresenter = new VideoCollectionPresenterImpl(this);
        collectionCancelPresenter = new CollectionCancelPresenterImpl(this);

        mLlNoVideoTip = rootView.findViewById(R.id.ll_no_vodeo_tip);
        mRvVideo = rootView.findViewById(R.id.rv_my_page_video);

        gridLayoutManager = new GridLayoutManager(mActivity, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (myFavVideoAdapter.isHeaderView(position) || myFavVideoAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvVideo.setLayoutManager(gridLayoutManager);

        myFavVideoAdapter = new MyFavVideoAdapter(mActivity, this);
        myFavVideoAdapter.setHeaderVisible(false);
        myFavVideoAdapter.setFooterVisible(false);
        myFavVideoAdapter.setEndTextColor(R.color.color_BDBDBD);

        mRvVideo.setAdapter(myFavVideoAdapter);

        mRvVideo.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendVideoCollectionRequest();
            }
        });
    }

    private void initData () {
        Bundle bundle = getArguments();
        if (bundle != null) {
            if (bundle.containsKey(ID_KEY)) {
                fragmentId = bundle.getInt(ID_KEY);
            }
        }
    }

    private void showMyVideoCollectionData(VideoCollectionReq data, String msg) {
        Log.e(TAG, "showMyVideoCollectionData().....");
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
        countNum = data.result.countNum;
        mActivity.setViewPagerTitle("收藏(" + data.result.countNum + ")",2);
        if (data.result.data == null) {
            if (currentPage == 1) {
                mLlNoVideoTip.setVisibility(View.VISIBLE);
                mRvVideo.setVisibility(View.INVISIBLE);
                myFavVideoAdapter.clear();
                myFavVideoAdapter.notifyDataSetChanged();
            } else {
                mRvVideo.setHasMore(false);
                myFavVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
//        mActivity.setViewPagerTitle("视频(" + data.result.data.size()+ ")",0);
        if (currentPage == 1) {
            myFavVideoAdapter.clear();
            mLlNoVideoTip.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
            mRvVideo.setVisibility(data.result.data.size() == 0 ? View.INVISIBLE : View.VISIBLE);
        } else {
            mRvVideo.setVisibility(View.VISIBLE);
        }

        myFavVideoAdapter.setFooterVisible(true);
        myFavVideoAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PERSONAL_VIDEO_PAGE_SIZE) {
            mRvVideo.setHasMore(false);
            myFavVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvVideo.setHasMore(true);
            myFavVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        myFavVideoAdapter.notifyDataSetChanged();

    }

    private void sendVideoCollectionRequest () {
        if (videoCollectionPresenter == null) return;
        VideoCollectionParm parm = new VideoCollectionParm();
        parm.type = 1;
        parm.userId = TTConfig.getUserIdInt();
        parm.pageNo = currentPage;
        videoCollectionPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.VIDEO_COLLECTION_URL),
                WebConfig.getHttpHeaderParm(mActivity),  JSON.toJSONString(parm));
    }

    private void sendCollectionCancelRequest (int id) {
        if (collectionCancelPresenter == null) return;
        CollectionCancelParm parm = new CollectionCancelParm();
        parm.userId = TTConfig.getUserIdInt();
        parm.videoId = id;
        collectionCancelPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.CONNECTION_CANCEL_URL),
                WebConfig.getHttpHeaderParm(mActivity), JSON.toJSONString(parm));
    }

    TTMsgDialog videoDeleteTipDialog;
    private void collectionCancelAction(final int id) {
        videoDeleteTipDialog = new TTMsgDialog();
        videoDeleteTipDialog.setMsg("确定取消收藏本条视频吗？");
        videoDeleteTipDialog.setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCollectionCancelRequest(id);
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
        sendVideoCollectionRequest();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (videoCollectionPresenter != null) {
            videoCollectionPresenter.detachView();
            videoCollectionPresenter = null;
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (id == MyFavVideoContentViewHolder.ONITEM_DELETE_CLICK) {
            deletePosition = position;
            collectionCancelAction(myFavVideoAdapter.getItem(position).getId());
        } else if (id == MyFavVideoContentViewHolder.ONITEM_CLICK) {
            if (myFavVideoAdapter.getItem(position).getIsCheck() == 2) {
                ToastUtils.show(mActivity,"视频审核不通过！");
                return;
            }
            if (myFavVideoAdapter.getItem(position).getIsShelf() == 0) {
                ToastUtils.show(mActivity,"视频已下架！");
                return;
            }
            PointPathListManage.setClickName(PointConstant.MeInfoPage.CLICK_VIDEO);
            TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_MY_COLLECT_LIST,
//                    currentPage, WebConfig.PERSONAL_VIDEO_PAGE_SIZE,
                    myFavVideoAdapter.getDatas(), position);
        }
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
            if (myFavVideoAdapter != null) {
                if (myFavVideoAdapter.getItemCount() == 0) {
                    ToastUtils.show(mActivity, R.string.gift_giving_no_video);
                    return;
                }
            }
            MyPageSelectVideoActivity.intentStart(mActivity);

        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (videoCollectionPresenter != null) {
            videoCollectionPresenter.detachView();
            videoCollectionPresenter = null;
        }
    }

    @Override
    public void OnVideoCollection(VideoCollectionReq data, String msg) {
        showMyVideoCollectionData(data, msg);
    }

    @Override
    public void OnCollectionCancel(BaseReq data, String msg) {
        if (mActivity == null) return;
        if (myFavVideoAdapter == null) return;
        if (data == null) {
            ToastUtils.show(mActivity,msg);
            return;
        }
        if (myFavVideoAdapter.getDatas() != null && myFavVideoAdapter.getDatas().size() > 0) {
            if (deletePosition >= 0 && deletePosition < myFavVideoAdapter.getDatas().size()) {
                myFavVideoAdapter.removeItem(deletePosition);
                myFavVideoAdapter.notifyDataSetChanged();
                countNum--;
            }
        }
        int count = countNum > 0 ? countNum : 0;
        mActivity.setViewPagerTitle("收藏(" + count + ")",2);
        ToastUtils.show(mActivity,"取消收藏成功!");

        if (count == 0) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
        }
    }
}
