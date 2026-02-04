package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.mvp.base.fragment.BaseFragment;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.MapVideoAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.entity.MyImagesData;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMapVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity2;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.ITTMapVideoView;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;

/**
 * @author XiangBill
 * @date 2019-8-12
 * @description 地域視頻
 * @params
 */

public class MapVideoFragment extends TTBaseFragment<TTMapVideoPresenterImpl> implements ITTMapVideoView {

    private RecyclerView recyclerView;
    private StatusLayout statusLayout;
    private MapVideoAdapter mapVideoAdapter;
    private MapVideoActivity2 mapVideoActivity;
    private TTVideoInfo ttVideoInfo;

    public static Fragment newInstance(TTVideoInfo ttVideoInfo) {
        MapVideoFragment libFragment = new MapVideoFragment();
        Bundle args = new Bundle();
        args.putSerializable(MapVideoActivity.VIDEO_INFO, ttVideoInfo);
        libFragment.setArguments(args);
        return libFragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ttVideoInfo = (TTVideoInfo) getArguments().getSerializable(MapVideoActivity.VIDEO_INFO);
    }

    @Override
    protected void initView() {
        mapVideoActivity = (MapVideoActivity2) mActivity;
        statusLayout = mView.findViewById(R.id.status_layout);
        recyclerView = mView.findViewById(R.id.recycler_mapVideoImg);
        mapVideoAdapter = new MapVideoAdapter();
        mapVideoAdapter.setEnableLoadMore(true);
        final String address = ttVideoInfo.getCity() + "" + ttVideoInfo.getTown();
        mapVideoAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getMapVideoAllList(true, false, 1, ttVideoInfo.getLongitude(), ttVideoInfo.getLatitude(), address, ttVideoInfo.getStreetId());
            }
        }, recyclerView);
        RvUtils.with(mActivity).gridLayout(3).adapter(mapVideoAdapter).into(recyclerView);

        View emptyView = LayoutInflater.from(mActivity).inflate(R.layout.view_empty_map_video, recyclerView, false);
        ImageView ivPublish = emptyView.findViewById(R.id.iv_emptyMapVideo_publish);
        ivPublish.setImageResource(R.mipmap.tt_icon_publish_video);
        ivPublish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TTConfig.hasLogin()) {
                    TTConfig.noUserLoginDo(getActivity());
                    return;
                }
                TTVideoRecodeManage.getInstance().startRecordVideoPage(mapVideoActivity, getChildFragmentManager());
            }
        });
        statusLayout.setEmptyView(emptyView);
        ((TextView) statusLayout.getEmptyViewChild(R.id.tv_emptyMapVideo_publishTitle)).setText("暂无视频，快去发布吧！");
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

    @Override
    protected void initData() {
        statusLayout.setStatus(StatusLayout.LOADING);
        mBasePresenter.getMapVideoAllList(false, false, 1, ttVideoInfo.getLongitude(),
                ttVideoInfo.getLatitude(), ttVideoInfo.getCity() + " " + ttVideoInfo.getTown(), ttVideoInfo.getStreetId());
    }


    @Override
    protected void registerListener() {
        mapVideoAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST,
                        mBasePresenter.getPageNo(), WebConfig.PERSONAL_VIDEO_PAGE_SIZE, mapVideoAdapter.getData(), position);
            }
        });
    }

    @Override
    public void getMapVideoListSuccess(ListEntity<TTVideoInfo> list, boolean isMore) {
        mapVideoAdapter.loadMoreEnd();
        if (list == null || list.data == null) {
            if (!isMore) {
                statusLayout.setStatus(StatusLayout.EMPTY);
            }
        } else {
            statusLayout.setStatus(StatusLayout.CONTENT);
            mapVideoActivity.setViewPagerTitle("视频(" + list.countNum + ")", 0);
            BrvahUtils.setData(mapVideoAdapter, list.data, isMore);
            mapVideoActivity.tabChange();
        }
    }

    @Override
    public void getMapImgListSuccess(MyImagesData myImagesData, boolean isMore) {

    }

    @Override
    public void getMapShareVideoSuccess(VideoShareInfoEntity videoShareInfoEntity) {

    }

    public MapVideoAdapter getMapVideoAdapter() {
        return mapVideoAdapter;
    }

    public void setMapVideoAdapter(MapVideoAdapter mapVideoAdapter) {
        this.mapVideoAdapter = mapVideoAdapter;
    }
    //    class MapVideoLoadMoreView extends LoadMoreView {
//
//        @Override
//        public int getLayoutId() {
//            return R.layout.view_map_video_load_more;
//        }
//
//        @Override
//        protected int getLoadingViewId() {
//            return R.id.load_more_loading_view;
//        }
//
//        @Override
//        protected int getLoadFailViewId() {
//            return R.id.load_more_load_fail_view;
//        }
//
//        @Override
//        protected int getLoadEndViewId() {
//            return R.id.load_more_load_end_view;
//        }
//    }

}
