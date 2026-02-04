package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;


import java.io.File;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTVideoLibPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoEditerAct;
import cn.tfb.msshop.ttlibrary.ui.VideoLibActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTVideoLibView;
import cn.tfb.msshop.ttlibrary.widget.VideoPreviewDialog;
import cn.tfb.msshop.ttlibrary.widget.DownLoadVideoDialog;

/**
 * @author XiangBill
 * @date 2019-5-7
 * @description 視頻庫列表
 * @params
 */

public class VideoLibFragment extends BaseFragment<TTVideoLibPresenterImpl> implements VideoPreviewDialog.OnDownLoadVideoClick,
        DownLoadVideoDialog.OnDownLoadSuccessCallBack, ITTVideoLibView, View.OnClickListener {

    private SmartRefreshLayout smartRefreshLayout;
    private RecyclerView recyclerView;
    private VideoLibAdapter videoLibAdapter;
    private boolean isViewCreated;//Fragment的View加载完毕的标记
    private boolean isUIVisible; //Fragment对用户可见的标记
    private boolean visible = true;//是否显示去水印的logo
    private int distance;//滑动距离
    private int tagsId;//tab標簽id
    private int useLimit;//控制數量
    private VideoPreviewDialog videoPreviewDialog;
    private VideoLibActivity videoLibActivity;
    private View footerView;
    private LinearLayout llChange;
    private int itemPosition;
    public static String TAGSID = "tagsId";
    public static String USELIMIT = "useLimit";

    public static Fragment newInstance(int tagsId, int useLimit) {
        VideoLibFragment libFragment = new VideoLibFragment();
        Bundle args = new Bundle();
        args.putInt(TAGSID, tagsId);
        args.putInt(USELIMIT, useLimit);
        libFragment.setArguments(args);
        return libFragment;
    }

    private void lazyLoad() {
        //这里进行双重标记判断,是因为setUserVisibleHint会多次回调,并且会在onCreateView执行前回调,必须确保onCreateView加载完毕且页面可见,才加载数据
        if (isViewCreated && isUIVisible) {
            //数据加载完毕,恢复标记,防止重复加载
            isViewCreated = false;
            isUIVisible = false;
            mBasePresenter.postVideoLibTabList(tagsId, false);
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        //防止数据预加载, 只预加载View，不预加载数据
        //isVisibleToUser这个boolean值表示:该Fragment的UI 用户是否可见
        if (isVisibleToUser) {
            isUIVisible = true;
            lazyLoad();
        } else {
            isUIVisible = false;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tagsId = getArguments().getInt(TAGSID);
        useLimit = getArguments().getInt(USELIMIT);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        isViewCreated = true;
        lazyLoad();
    }

    @Override
    protected void initView() {
        videoLibActivity = (VideoLibActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_videoLibList);
        recyclerView = mView.findViewById(R.id.recycler_videoLib);
        videoLibAdapter = new VideoLibAdapter();
        videoLibAdapter.setEnableLoadMore(false);
        videoLibAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                videoLibAdapter.loadMoreEnd();
            }
        }, recyclerView);
        RvUtils.with(mActivity)
//                .itemDecoration(new GridSpacingItemDecoration(4, 0, true, 1))
                .gridLayout(4).adapter(videoLibAdapter)
                .into(recyclerView);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_video_lib_list;
    }

    @Override
    protected TTVideoLibPresenterImpl createPresenter() {
        return new TTVideoLibPresenterImpl(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.postVideoLibTabList(tagsId, false);
            }
        });
        videoLibAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (useLimit == 0) {
                    ToastUtils.showShort(mActivity, "今日视频库选用次数已用完，明天再来");
                    return;
                }
                itemPosition = videoLibAdapter.getItem(position).getId();
                if (videoPreviewDialog == null) {
                    videoPreviewDialog = new VideoPreviewDialog();
                }
                videoPreviewDialog.setDownLoadClickListener(VideoLibFragment.this);
                VideoLibListInfo.VideoLibListItemInfo videoLibListItemInfo = videoLibAdapter.getData().get(position);
                videoPreviewDialog.show(getFragmentManager(), "videoPreview", videoLibListItemInfo.getVideoPic(), videoLibListItemInfo.getVideoPath(),
                        videoLibListItemInfo.getId(), videoLibListItemInfo.getVideoLength());
            }
        });
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (distance < -ViewConfiguration.getTouchSlop() && !visible) {
                    //显示fab
                    videoLibActivity.showDeleteWatermark();
                    distance = 0;
                    visible = true;
                } else if (distance > ViewConfiguration.getTouchSlop() && visible) {
                    //隐藏
                    videoLibActivity.hideDeleteWatermark();
                    distance = 0;
                    visible = false;
                }
                if ((dy > 0 && visible) || (dy < 0 && !visible))//向下滑并且可见  或者  向上滑并且不可见
                    distance += dy;
            }
        });
    }

    private void requestPermission(final String videoUrl) {
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                }).callback(new PermissionUtils.SimpleCallback() {
            @Override
            public void onGranted() {
                DownLoadVideoDialog downLoadVideoDialog = new DownLoadVideoDialog();
                downLoadVideoDialog.setDownLoadSuccessListener(VideoLibFragment.this);
                downLoadVideoDialog.show(getFragmentManager(), videoUrl);
            }

            @Override
            public void onDenied() {
                PromptHelper.showToast(mActivity, "保存视频到本地需要使用存储卡使用权限，请授予相关权限。");
            }
        }).request();
    }

    @Override
    public void onDownloadSuccess(File file) {
        Intent intent = new Intent(getActivity(), TTVideoEditerAct.class);
        intent.putExtra(TCConstants.VIDEO_EDITER_IMPORT, true);
        intent.putExtra(TCConstants.CollectVideoId, itemPosition);
        intent.putExtra(TCConstants.VIDEO_EDITER_PATH, file.getAbsolutePath());
        intent.putExtra(TTConstant.EDITER_VIDEO_TYPE, TTConstant.VideoFrom.CLOUD_VIDEO);
        startActivity(intent);
    }

    @Override
    public void videoWatermarkSuccess(String videoUrl) {

    }

    @Override
    public void videoLibListSuccess(VideoLibListInfo videoLibListInfo, boolean isMore) {

    }

    @Override
    public void videoLibTabListSuccess(VideoLibListInfo videoLibListInfo, boolean isMore) {
        smartRefreshLayout.finishRefresh();
//        videoLibAdapter.loadMoreEnd();
        if (videoLibListInfo == null) {
            videoLibAdapter.setHeaderAndEmpty(true);
            videoLibAdapter.setEmptyView(R.layout.view_empty_public, recyclerView);
            return;
        }
        try {
            if (videoLibListInfo.getVideolibs() != null && !videoLibListInfo.getVideolibs().isEmpty()) {
                BrvahUtils.setData(videoLibAdapter, videoLibListInfo.getVideolibs(), isMore);
                if (footerView == null && videoLibListInfo.getVideolibs().size() == 60) {
                    footerView = LayoutInflater.from(videoLibActivity).inflate(R.layout.view_video_lib_change, null);
                    llChange = footerView.findViewById(R.id.ll_videoLib_change);
                    llChange.setOnClickListener(this);
                    footerView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    videoLibAdapter.addFooterView(footerView);
                    videoLibAdapter.setLoadMoreView(new VideoLibLoadMoreView());
                }
            } else {
                videoLibAdapter.setHeaderAndEmpty(true);
                videoLibAdapter.setEmptyView(R.layout.view_empty_public, recyclerView);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClickDownload(String videoUrl) {
        if (TTConfig.TTPublishing || videoUrl == null) {
            PromptHelper.showToast(mActivity, "正在上传视频，为了保证避免引起上传失败，请稍后再试。");
            return;
        }
        requestPermission(videoUrl);
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.ll_videoLib_change) {
            if (videoLibAdapter.getItemCount() > 0) {
                recyclerView.smoothScrollToPosition(0);
            }
            mBasePresenter.postVideoLibTabList(tagsId, false);
        }
    }

    private class VideoLibAdapter extends BaseQuickAdapter<VideoLibListInfo.VideoLibListItemInfo, BaseViewHolder> {

        VideoLibAdapter() {
            super(R.layout.activity_video_lib_list_item);
        }

        @Override
        protected void convert(BaseViewHolder helper, VideoLibListInfo.VideoLibListItemInfo item) {
            helper.setText(R.id.tv_videoLib_videoLength, TCUtils.formattedTime(item.getVideoLength()));
            Glide.with(mContext).load(item.getVideoPic()).placeholder(R.mipmap.img_place_holder).into((ImageView) helper.getView(R.id.iv_videoLib_img));
        }
    }


    class VideoLibLoadMoreView extends LoadMoreView {

        @Override
        public int getLayoutId() {
            return R.layout.view_map_video_load_more;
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
            return R.id.load_more_load_end_view2;
        }
    }
}
