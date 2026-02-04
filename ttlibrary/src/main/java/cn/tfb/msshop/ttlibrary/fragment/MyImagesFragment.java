package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.alibaba.fastjson.JSON;
import com.mvp.base.util.DataConversionUtil;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyPageImagesAdapter;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.ImageDeleteParm;
import cn.tfb.msshop.ttlibrary.entity.MyImagesParm;
import cn.tfb.msshop.ttlibrary.entity.MyImagesReq;
import cn.tfb.msshop.ttlibrary.holder.MyPageImagesContentViewHolder;
import cn.tfb.msshop.ttlibrary.presenter.impl.ImageDeletePresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyImagesPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.TTViewPhotoActivity;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.ImageDeleteView;
import cn.tfb.msshop.ttlibrary.view.MyImagesView;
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
public class MyImagesFragment extends BaseFragment implements AdapterView.OnItemClickListener,
        View.OnClickListener,MyImagesView<MyImagesReq>, ImageDeleteView<BaseReq> {
    private String TAG = "MyImagesFragment";
    private static final String ID_KEY = "ID_KEY";
    private MyPageActivity mActivity;
    private LinearLayout mLlNoVideoTip;
    private LMRecyclerView mRvImages;
    private ImageView mIvPublicImg;
    private MyPageImagesAdapter myPageImagesAdapter;
    private GridLayoutManager gridLayoutManager;
    private MyImagesPresenterImpl myImagesPresenter;
    private ImageDeletePresenterImpl imageDeletePresenter;

    private int currentPage = 1;
    private int deletePosition = -1;
    private int imagesCount;

    private boolean isShowRightBtn = true;

    @Override
    public boolean handleBackEvent() {
        return false;
    }

    public static MyImagesFragment newInstance () {
        MyImagesFragment fragment = new MyImagesFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ID_KEY,0);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static MyImagesFragment newInstance (int id) {
        MyImagesFragment fragment = new MyImagesFragment();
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
        return R.layout.frag_mypage_images;
    }

    private void initialize () {
        mActivity = (MyPageActivity) getActivity();
        myImagesPresenter = new MyImagesPresenterImpl(this);
        imageDeletePresenter = new ImageDeletePresenterImpl(this);

        mLlNoVideoTip = rootView.findViewById(R.id.ll_no_vodeo_tip);
        mRvImages = rootView.findViewById(R.id.rv_my_page_images);
        mIvPublicImg = rootView.findViewById(R.id.tv_public_img);

        gridLayoutManager = new GridLayoutManager(mActivity, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (myPageImagesAdapter.isHeaderView(position) || myPageImagesAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvImages.setLayoutManager(gridLayoutManager);

        myPageImagesAdapter = new MyPageImagesAdapter(mActivity, 0,this);
        myPageImagesAdapter.setHeaderVisible(false);
        myPageImagesAdapter.setFooterVisible(false);
        myPageImagesAdapter.setEndTextColor(R.color.color_BDBDBD);

        mRvImages.setAdapter(myPageImagesAdapter);

        mRvImages.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendMyImagesRequest();
            }
        });

        mIvPublicImg.setOnClickListener(this);
    }

    private void initData () {
        Bundle bundle = getArguments();
        if (bundle != null) {
            if (bundle.containsKey(ID_KEY)) {
                fragmentId = bundle.getInt(ID_KEY);
            }
        }
    }

    private void sendMyImagesRequest() {
        if (myImagesPresenter == null) return;
        MyImagesParm parm = new MyImagesParm();
        parm.loginToken = TTConfig.getUserLoginToken();
        parm.type = 1;
        parm.pageNo = currentPage;
        parm.pageSize = WebConfig.PERSONAL_VIDEO_PAGE_SIZE;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        myImagesPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_IMAGES_URL),
                WebConfig.getHttpHeaderParm(mActivity), JSON.toJSONString(parm));
    }

    private void showMyImagesData(MyImagesReq data, String msg) {
        Log.e(TAG, "showMyImagesData().....");
        if (data == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvImages.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity, msg);
            isShowRightBtn =false;
            mActivity.setBottomIconVisible();
            return;
        }
        if (data.result == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvImages.setVisibility(View.INVISIBLE);
            ToastUtils.show(mActivity, msg);
            isShowRightBtn = false;
            mActivity.setBottomIconVisible();
            return;
        }
        imagesCount = data.result.imagesCount;
        mActivity.setViewPagerTitle("图文(" + imagesCount + ")",1);
        mActivity.setImageCount(imagesCount);
        if (imagesCount == 0) {
            isShowRightBtn = false;
        }else{
            isShowRightBtn = true;
        }
        mActivity.setBottomIconVisible();
        if (data.result.data == null) {
            if (currentPage == 1) {
                mLlNoVideoTip.setVisibility(View.VISIBLE);
                mRvImages.setVisibility(View.INVISIBLE);
                myPageImagesAdapter.clear();
                myPageImagesAdapter.notifyDataSetChanged();
            } else {
                mRvImages.setHasMore(false);
                myPageImagesAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
        if (currentPage == 1) {
            myPageImagesAdapter.clear();
            mLlNoVideoTip.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
            mRvImages.setVisibility(data.result.data.size() == 0 ? View.INVISIBLE : View.VISIBLE);
        } else {
            mRvImages.setVisibility(View.VISIBLE);
        }

        myPageImagesAdapter.setFooterVisible(true);
        myPageImagesAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PERSONAL_VIDEO_PAGE_SIZE) {
            mRvImages.setHasMore(false);
            myPageImagesAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvImages.setHasMore(true);
            myPageImagesAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        myPageImagesAdapter.notifyDataSetChanged();
    }

    private void sendImageDeleteRequest(int id) {
        if (imageDeletePresenter == null) return;
        ImageDeleteParm parm = new ImageDeleteParm();
        parm.imagesId = id;
        imageDeletePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.IMAGE_DELETE_URL),
                WebConfig.getHttpHeaderParm(mActivity), JSON.toJSONString(parm));
    }

    TTMsgDialog videoDeleteTipDialog;
    private void deleteImgAction(final int id) {
        videoDeleteTipDialog = new TTMsgDialog();
        videoDeleteTipDialog.setMsg("确定删除本条图文吗？");
        videoDeleteTipDialog.setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                videoDeleteTipDialog.dismiss();
                sendImageDeleteRequest(id);
            }
        });
        videoDeleteTipDialog.show(getChildFragmentManager(),"VideoDeleteTipDlg");
    }

    @Override
    public void onResume() {
        super.onResume();
        currentPage = 1;
        sendMyImagesRequest();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (myImagesPresenter != null) {
            myImagesPresenter.detachView();
            myImagesPresenter = null;
        }
        if (imageDeletePresenter != null) {
            imageDeletePresenter.detachView();
            imageDeletePresenter = null;
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (id == MyPageImagesContentViewHolder.ONITEM_DELETE_CLICK) {
            deletePosition = position;
            deleteImgAction(myPageImagesAdapter.getItem(position).id);
        } else if (id == MyPageImagesContentViewHolder.ONITEM_CLICK) {
            TTViewPhotoActivity.start(mActivity, myPageImagesAdapter.datas.get(position),true);
        }
    }

    @Override
    public void OnMyImages(MyImagesReq data, String msg) {
        if (mActivity == null) return;
        showMyImagesData(data, msg);
    }

    @Override
    public void OnImageDelete(BaseReq data, String msg) {
        if (mActivity == null) return;
        if (myPageImagesAdapter == null) return;
        if (data == null) {
            ToastUtils.show(mActivity,msg);
            return;
        }
        if (myPageImagesAdapter.getDatas() != null && myPageImagesAdapter.getDatas().size() > 0) {
            if (deletePosition >= 0 && deletePosition < myPageImagesAdapter.getDatas().size()) {
                myPageImagesAdapter.removeItem(deletePosition);
                myPageImagesAdapter.notifyDataSetChanged();
                imagesCount--;
            }
        }
        int count = imagesCount > 0 ? imagesCount : 0;
        mActivity.setViewPagerTitle("图文(" + count + ")",1);
        mActivity.setImageCount(count);
        ToastUtils.show(mActivity,"删除成功!");
        if (count == 0) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvImages.setVisibility(View.INVISIBLE);
            isShowRightBtn = false;
        }
        mActivity.setBottomIconVisible();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_public_img) {
            TTVideoRecodeManage.getInstance().startPublishPhoto(mActivity);
        }
    }

    public boolean isShowRightBtn() {
        return isShowRightBtn;
    }
}
