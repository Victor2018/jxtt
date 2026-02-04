package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.MapImgAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.entity.MyImagesData;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMapVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity2;
import cn.tfb.msshop.ttlibrary.ui.TTViewPhotoActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.view.ITTMapVideoView;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;

/**
 * @author XiangBill
 * @date 2019-8-12
 * @description 地域視頻
 * @params
 */

public class MapImgFragment extends TTBaseFragment<TTMapVideoPresenterImpl> implements ITTMapVideoView {

    private StatusLayout statusLayout;
    private RecyclerView recyclerView;
    private MapImgAdapter mapImgAdapter;
    private MapVideoActivity2 mapVideoActivity;
    private TTVideoInfo ttVideoInfo;
    private MyImagesData myImagesData;

    public static Fragment newInstance(TTVideoInfo ttVideoInfo) {
        MapImgFragment libFragment = new MapImgFragment();
        Bundle args = new Bundle();
        args.putSerializable(MapVideoActivity.VIDEO_INFO, ttVideoInfo);
        libFragment.setArguments(args);
        return libFragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventBus.getDefault().register(this);
        ttVideoInfo = (TTVideoInfo) getArguments().getSerializable(MapVideoActivity.VIDEO_INFO);
    }

    @Override
    protected void initView() {
        mapVideoActivity = (MapVideoActivity2) mActivity;
        statusLayout = mView.findViewById(R.id.status_layout);
        recyclerView = mView.findViewById(R.id.recycler_mapVideoImg);
        mapImgAdapter = new MapImgAdapter();
        mapImgAdapter.setEnableLoadMore(false);
        mapImgAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
//                mapImgAdapter.loadMoreEnd();
                if (ttVideoInfo != null) {
                    mBasePresenter.getMapImgAllList(true, false, ttVideoInfo.getLongitude(),
                            ttVideoInfo.getLatitude(), ttVideoInfo.getCity() + " " + ttVideoInfo.getTown(), ttVideoInfo.getStreetId());
                }
            }
        }, recyclerView);
        RvUtils.with(mActivity).gridLayout(3).adapter(mapImgAdapter).into(recyclerView);
        View emptyView = LayoutInflater.from(mActivity).inflate(R.layout.view_empty_map_video, recyclerView, false);
        ImageView ivPublish = emptyView.findViewById(R.id.iv_emptyMapVideo_publish);
        ivPublish.setImageResource(R.mipmap.tt_icon_publish_img);
        ivPublish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TTConfig.hasLogin()) {
                    TTConfig.noUserLoginDo(getActivity());
                    return;
                }
                TTVideoRecodeManage.getInstance().startPublishPhoto(getContext(), true);
            }
        });
        statusLayout.setEmptyView(emptyView);
        ((TextView) statusLayout.getEmptyViewChild(R.id.tv_emptyMapVideo_publishTitle)).setText("暂无图文，快去发布吧！");
    }

    @Override
    protected int getLayoutId() {
        return R.layout.frag_map_video_img_list;
    }

    @Override
    protected TTMapVideoPresenterImpl createPresenter() {
        return new TTMapVideoPresenterImpl(this);
    }

    @Override
    protected void initToolBar() {

    }

//    @Override
//    protected void lazyInitData() {
//        super.lazyInitData();
//    }

    @Override
    protected void initData() {
        statusLayout.setStatus(StatusLayout.LOADING);
        if (ttVideoInfo != null) {
            mBasePresenter.getMapImgAllList(false, false, ttVideoInfo.getLongitude(),
                    ttVideoInfo.getLatitude(), ttVideoInfo.getCity() + " " + ttVideoInfo.getTown(), ttVideoInfo.getStreetId());
        }
    }

    @Override
    protected void registerListener() {
        mapImgAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                TTViewPhotoActivity.start(mapVideoActivity, mapImgAdapter.getItem(position));
            }
        });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(TTPhotoInfo ttPhotoInfo) {
        if (ttPhotoInfo != null && ttVideoInfo != null && ttPhotoInfo.streetId == ttVideoInfo.getStreetId()) {
            if (myImagesData != null) {
                mapVideoActivity.setViewPagerTitle("图文(" + ++myImagesData.imagesCount + ")", 1);
            }
            statusLayout.setStatus(StatusLayout.CONTENT);
            mapImgAdapter.addData(0, ttPhotoInfo);
            mapVideoActivity.tabChange();
        }
    }

    @Override
    public void getMapImgListSuccess(MyImagesData myImagesData, boolean isMore) {
        mapImgAdapter.loadMoreEnd();
        this.myImagesData = myImagesData;
        if (myImagesData == null || myImagesData.data == null) {
            if (!isMore) {
                statusLayout.setStatus(StatusLayout.EMPTY);
            }
        } else {
            statusLayout.setStatus(StatusLayout.CONTENT);
            mapVideoActivity.setViewPagerTitle("图文(" + myImagesData.imagesCount + ")", 1);
            BrvahUtils.setData(mapImgAdapter, myImagesData.data, isMore);
//            mapVideoActivity.tabChange();
        }
    }

    @Override
    public void getMapVideoListSuccess(ListEntity<TTVideoInfo> list, boolean isMore) {

    }

    @Override
    public void getMapShareVideoSuccess(VideoShareInfoEntity videoShareInfoEntity) {

    }

    public MapImgAdapter getMapImgAdapter() {
        return mapImgAdapter;
    }
}
