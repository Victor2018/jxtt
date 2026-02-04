package cn.tfb.msshop.ttlibrary.fragment;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.mvp.base.presenter.BasePresenter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTHomeTownDynamicAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTHomeTownPeoplePresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.TTPublishImgActivity;
import cn.tfb.msshop.ttlibrary.ui.TTViewPhotoActivity;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserBean;
import cn.tfb.msshop.ttlibrary.view.ITTHomeTownPeopleView;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;
import cn.tfb.msshop.ttlibrary.widget.TTHomeTownCirclePublishDialog;
import cn.tfb.msshop.ttlibrary.widget.TTProgressBarDialog;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public class TTHomeTownDynamicFragment extends TTBaseFragment<TTHomeTownPeoplePresenterImpl> implements ITTHomeTownPeopleView,View.OnClickListener {
    private static final int PUBLISH_PHOTO_REQUEST_CODE = 0x054;
    private static final int PUBLISH_VIDEO_REQUEST_CODE = 0x055;

    private RecyclerView mRecyclerView;
    private Button mBtnSub;
    private StatusLayout mStatusLayout;
    private SmartRefreshLayout mRefreshLayout;
    private TTHomeTownDynamicAdapter mAdapter;
    private LoadMoreView mLoadMoreView;

    @Override
    protected void initView() {
        mRecyclerView = mView.findViewById(R.id.recycler_view);
        mBtnSub = mView.findViewById(R.id.btn_sub);
        mStatusLayout = mView.findViewById(R.id.status_layout);
        mRefreshLayout = mView.findViewById(R.id.refresh_layout);
        mBtnSub.setOnClickListener(this);
    }

    @Override
    protected int getLayoutId() {
        return  R.layout.tt_fragment_home_town_dynamic_layout;
    }

    @Override
    protected TTHomeTownPeoplePresenterImpl createPresenter() {
        return new TTHomeTownPeoplePresenterImpl(this);
    }

    @Override
    protected void initData() {

    }


    @Override
    protected void lazyInitData() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        mStatusLayout.setStatus(StatusLayout.LOADING);
        mAdapter = new TTHomeTownDynamicAdapter();
        mAdapter.bindToRecyclerView(mRecyclerView);
        mLoadMoreView = new LoadMoreView() {
            @Override
            public int getLayoutId() {
                return R.layout.tt_shop_window_product_load_more_layout;
            }

            @Override
            protected int getLoadingViewId() {
                return R.id.load_more_loading_view;
            }

            @Override
            protected int getLoadFailViewId() {
                return R.id.load_more_load_fail_view;
            }

            @Override
            protected int getLoadEndViewId() {
                return R.id.load_more_load_end_view;
            }
        };
        mAdapter.setLoadMoreView(mLoadMoreView);
        RvUtils.with(getActivity())
                .adapter(mAdapter)
                .into(mRecyclerView);
        mBasePresenter.getCircleDynamicList(false);

        mAdapter.setOnImageItemClickListener(new TTHomeTownDynamicAdapter.OnImageItemClickListener() {
            @Override
            public void onClickImage(TTTownDynamicInfo item, int imagePosition) {
                startViewPhoto(item,imagePosition);
            }
        });

        mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getCircleDynamicList(true);
            }
        },mRecyclerView);

        mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                int id = view.getId();
                TTTownDynamicInfo info = mAdapter.getData().get(position);
                if (id == R.id.tv_nike_name || id == R.id.iv_pic){
                    if (TTConfig.hasLogin() && String.valueOf(info.userId).equals(TTConfig.getUserId())) {
                        MyPageActivity.intentStart(getActivity());
                    } else {
                        if (info.setPrivacy == 0) {
                            OtherPageActivity.intentStart(getActivity(), info.userId, OtherPageActivity.SOURCE_VIDEO_PAGE);
                        } else {
                            toast(getString(R.string.user_turned_on_privacy_settings));
                        }
                    }
                }else if (id == R.id.tv_context || id == R.id.iv_thumb){
                    if (info.resourceType == 0){
                        startPlayVideo(info);
                    }else if (info.resourceType == 1){
                        startViewPhoto(info,0);
                    }
                }
            }
        });
        mRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getCircleDynamicList(false);
            }
        });
    }

    private void startPlayVideo(TTTownDynamicInfo info){
        List<TTVideoInfo> ttVideoInfoList = new ArrayList<>();
        TTVideoInfo videoInfo = new TTVideoInfo();
        videoInfo.setId(info.id);
        videoInfo.setUserId(info.userId);
        videoInfo.setUserName(info.userName);
        videoInfo.setVideoLogo(info.resourceLogo);
        videoInfo.setVideoUrl(info.resourceUrl);
        videoInfo.setSetPrivacy(info.setPrivacy);
        videoInfo.setUserLogo(info.headportrait);
        videoInfo.setVideoExplain(info.explain);
        ttVideoInfoList.add(videoInfo);
        if (!ttVideoInfoList.isEmpty()) {
            TTPlayVideoActivity.start(getActivity(), TTPlayVideoActivity.TYPE_HOME_TOWM_CIRCLE, ttVideoInfoList);
        }
    }

    private void startViewPhoto(TTTownDynamicInfo info,int position){
        TTPhotoInfo photoInfo = new TTPhotoInfo();
        photoInfo.id = info.id;
        photoInfo.userId = info.userId;
        photoInfo.userName = info.userName;
        photoInfo.userLogo = info.headportrait;
        photoInfo.setPrivacy = info.setPrivacy;
        photoInfo.imagesExplain = info.explain;
        photoInfo.imagesUrl = info.resourceUrl;
        TTViewPhotoActivity.start(getContext(),photoInfo,position);
    }


    private TTHomeTownCirclePublishDialog subDialog;
    private void showSubDialog(){
        subDialog = new TTHomeTownCirclePublishDialog();
        subDialog.setVideoClickListener(this);
        subDialog.setPhotoClickListener(this);
        subDialog.show(getChildFragmentManager(),"TTHomeTownCirclePublishDialog");
    }


    private void showEmptyLayout(){
        if (mStatusLayout == null) return;
        if (mStatusLayout.getEmptyView() == null) {
            View view = LayoutInflater.from(getContext()).inflate(R.layout.tt_home_town_circle_dynamic_empty_layout,null);
            view.findViewById(R.id.btn_sub).setOnClickListener(this);
            mStatusLayout.setEmptyView(view);
        }
        mBtnSub.setVisibility(View.GONE);
        mStatusLayout.setStatus(StatusLayout.EMPTY);
    }

    @Override
    public void onPeopleList(HometownCircleData data) {

    }

    @Override
    public void onPeopleFail() {

    }

    @Override
    public void onDynamicList(List<TTTownDynamicInfo> list, boolean isMore) {
        if (isMore){
            if (list == null || list.size()<20){
                mAdapter.loadMoreEnd();
                if (list!=null && list.size()>0)
                    mAdapter.addData(list);
            }else{
                mAdapter.loadMoreComplete();
                mAdapter.addData(list);
            }
        }else{
            mRefreshLayout.finishRefresh();
            if (list == null || list.size()<1){
                showEmptyLayout();
            }else{
                mAdapter.setNewData(list);
                mBtnSub.setVisibility(View.VISIBLE);
                mStatusLayout.setStatus(StatusLayout.CONTENT);
                if (list.size()<20){
                    mAdapter.loadMoreEnd();
                }else{
                    mAdapter.disableLoadMoreIfNotFullPage();
                }
            }
        }
    }

    @Override
    public void onDynamicFail(boolean isMore) {
        if (isMore){
            mAdapter.loadMoreFail();
        }else{
            mRefreshLayout.finishRefresh(false);
            mStatusLayout.setStatus(StatusLayout.NET_ERROR);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_video){
            TTVideoRecodeManage.getInstance().startRecordVideoPage(getContext(),getChildFragmentManager(),this);
            if (subDialog !=null) {
                subDialog.dismiss();
            }
        }else if (id == R.id.btn_photo){
            TTVideoRecodeManage.getInstance().startPublishPhoto(getContext());
            if (subDialog !=null) {
                subDialog.dismiss();
            }
        }else if (id == R.id.btn_sub){
            showSubDialog();
        }
    }




    private TTVideoInfo videoInfo;
    @Subscribe
    public void onEvent(TXUGCPublishTypeDef.TXPublishParam event) {
        if (event.startClassName.equals(getClass().getName())
                && event.startClassHashcode == hashCode()) {
            TTProgressBarDialog dialog = new TTProgressBarDialog();
            dialog.show(getChildFragmentManager(), getContext(), new TTProgressBarDialog.OnPublishCompleteInterface() {
                @Override
                public void onStartPublish(TTVideoInfo info) {
                    videoInfo = info;
                }

                @Override
                public void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param) {

                }

                @Override
                public void onPublishServerComplete(int publishId, String videoUrl, String coverUrl, int videoId) {
                    if (videoInfo != null && videoInfo.getId() == publishId) {
                        videoInfo.setVideoUrl(videoUrl);
                        videoInfo.setVideoLogo(coverUrl);
                        videoInfo.setId(videoId);
                        addVideoInfo(videoInfo);
                        videoInfo = null;
                    }
                }

                @Override
                public void onPublishFail(int publishId, String msg) {
                    videoInfo = null;
                }
            });
            dialog.uploadVideo2(event);
        }
    }

    @Subscribe
    public void onEvent(TTPhotoInfo info) {
        if (info.isDel == 1){
            delPhoto(info);
            return;
        }
        addPhotoInfo(info);
    }

    private void delPhoto(TTPhotoInfo info){
        if (mAdapter!=null){
            for (int i = 0; i < mAdapter.getData().size(); i++) {
                if (mAdapter.getData().get(i).id == info.id){
                    mAdapter.remove(i);
                    break;
                }
            }
        }
        if (mAdapter == null || mAdapter.getData().size() == 0){
            showEmptyLayout();
        }
    }

    private void addPhotoInfo(TTPhotoInfo photoInfo){
        TTTownDynamicInfo info = new TTTownDynamicInfo();
        info.id = photoInfo.id;
        info.userId = photoInfo.userId;
        info.resourceType = 1;
        info.userName = photoInfo.userName;
        info.resourceUrl = photoInfo.imagesUrl;
//        info.agentLevel = TTConfig.getAgentLevel() //代理商等级
        info.explain = photoInfo.imagesExplain;
        info.headportrait = photoInfo.userLogo;
        info.issueTime = System.currentTimeMillis();
        info.setPrivacy = photoInfo.setPrivacy;
        if (mAdapter!=null) {
            mAdapter.addData(0,info);
            mRecyclerView.scrollToPosition(0);
            mBtnSub.setVisibility(View.VISIBLE);
            mStatusLayout.setStatus(StatusLayout.CONTENT);
        }
    }

    public void addVideoInfo(TTVideoInfo videoInfo){
        TTTownDynamicInfo info = new TTTownDynamicInfo();
        info.userId = videoInfo.getUserId();
        info.resourceType = 0;
        info.userName = videoInfo.getUserName();
        info.resourceUrl = videoInfo.getVideoUrl();
        info.id = videoInfo.getId();
        info.resourceLogo = videoInfo.getVideoLogo();
        info.explain = videoInfo.getVideoExplain();
        info.headportrait = videoInfo.getUserLogo();
        info.issueTime = System.currentTimeMillis();
        info.setPrivacy = videoInfo.getSetPrivacy();

        if (mAdapter!=null) {
            mAdapter.addData(0,info);
            mRecyclerView.scrollToPosition(0);
            mBtnSub.setVisibility(View.VISIBLE);
            mStatusLayout.setStatus(StatusLayout.CONTENT);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
    }
}
