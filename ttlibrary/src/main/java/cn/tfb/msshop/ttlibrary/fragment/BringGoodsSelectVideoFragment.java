package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.Adapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.ActivityManager;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;


import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.BringGoodsVideoCollectInfo;
import cn.tfb.msshop.ttlibrary.entity.GoodsMoneyInfo;
import cn.tfb.msshop.ttlibrary.entity.MyVideoBean;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTBringGoodsPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.BringGoodsSelectVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.GoMallTipDialog;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.view.ITTBringGoodsView;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTProgressBarDialog;

/**
 * @author XiangBill
 * @date 2019-10-17
 * @description 視頻庫列表
 * @params
 */

public class BringGoodsSelectVideoFragment extends TTBaseFragment<TTBringGoodsPresenterImpl> implements ITTBringGoodsView, View.OnClickListener {

    private SmartRefreshLayout smartRefreshLayout;
    private RecyclerView recyclerView;
    private SelectVideoAdapter selectVideoAdapter;
    private BringGoodsSelectVideoActivity goodsSelectVideoActivity;
    //    private GoMallTipDialog goMallTipDialog;
    private static final String TAB_TYPE = "tabType";
    private int tabType;

    private TTVideoInfo uploadVideoInfo;

    public static Fragment newInstance(int tabType) {
        BringGoodsSelectVideoFragment libFragment = new BringGoodsSelectVideoFragment();
        Bundle args = new Bundle();
        args.putInt(TAB_TYPE, tabType);
//        args.putInt(USELIMIT, useLimit);
        libFragment.setArguments(args);
        return libFragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tabType = getArguments().getInt(TAB_TYPE);
    }

    @Override
    protected void initView() {
        EventBus.getDefault().register(this);
        goodsSelectVideoActivity = (BringGoodsSelectVideoActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_videoLibList);
        recyclerView = mView.findViewById(R.id.recycler_videoLib);
        selectVideoAdapter = new SelectVideoAdapter();
        selectVideoAdapter.setEnableLoadMore(false);
        selectVideoAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                loadData(true);
            }
        }, recyclerView);
        RvUtils.with(mActivity).gridLayout(3).adapter(selectVideoAdapter).into(recyclerView);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_video_lib_list;
    }

    @Override
    protected TTBringGoodsPresenterImpl createPresenter() {
        return new TTBringGoodsPresenterImpl(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        if (tabType == BringGoodsSelectVideoActivity.TYPE_CHOICE) {
            loadData(false);
        }
    }

    @Override
    protected void lazyInitData() {
        if (tabType != BringGoodsSelectVideoActivity.TYPE_CHOICE) {
            loadData(false);
        }
    }

    private void loadData(boolean isMore) {
        if (tabType == BringGoodsSelectVideoActivity.TYPE_CHOICE) {
            mBasePresenter.getChoiceList(isMore);
        }
        if (tabType == BringGoodsSelectVideoActivity.TYPE_PUBLISH) {
            mBasePresenter.getMyVideoList(isMore, true);
        } else if (tabType == BringGoodsSelectVideoActivity.TYPE_COLLECT) {
            mBasePresenter.getCollectList(2, isMore);
        }
    }

    @Override
    protected void registerListener() {
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                loadData(false);
            }
        });
        selectVideoAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                final TTVideoInfo item = selectVideoAdapter.getItem(position);
                if (item != null && item.getRelResTyp() > 1) {
                    final TTMsgDialog unFollowConfirmDialog = new TTMsgDialog()
                            .setMsg(item.getRelResTyp() == 2?"此视频已关联商品，是否变更？":"此视频已关联服务，是否变更？");
                    unFollowConfirmDialog.setConfirmClick(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            goodsSelectVideoActivity.changeVideo(item);
                            unFollowConfirmDialog.dismiss();
                        }
                    });
                    unFollowConfirmDialog.show(getChildFragmentManager(), "changeVideo");
                } else {
                    goodsSelectVideoActivity.changeVideo(item);
                }
            }
        });
    }

    private void setEmptyView() {
        View view;
        if (tabType == BringGoodsSelectVideoActivity.TYPE_PUBLISH) {
            selectVideoAdapter.setEmptyView(R.layout.view_empty_select_video, recyclerView);
            view = selectVideoAdapter.getEmptyView();
            TextView tvPublish = view.findViewById(R.id.tv_gotoPublish);
            tvPublish.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TTVideoRecodeManage.getInstance().startRecordVideoPage(mActivity, getFragmentManager(), BringGoodsSelectVideoFragment.this);
                }
            });
        } else if (tabType == BringGoodsSelectVideoActivity.TYPE_COLLECT) {
            selectVideoAdapter.setEmptyView(R.layout.view_empty_select_video_collection, recyclerView);
            view = selectVideoAdapter.getEmptyView();
            TextView tvCollect = view.findViewById(R.id.tv_gotoCollection);
            tvCollect.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {


                    final TTMsgDialog unFollowConfirmDialog = new TTMsgDialog()
                            .setMsg("是否先放弃带货操作去收藏视频？");
                    unFollowConfirmDialog.setConfirmClick(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            unFollowConfirmDialog.dismiss();
                            getContext().sendBroadcast(new Intent(BroadcastAction.ACTION_SWITCH_TT_MAIN));
                            try {
                                Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
                                ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
                            } catch (ClassNotFoundException e) {
                                e.printStackTrace();
                                TTVideoActUtils.exitAll();
                            }
                        }
                    });
                    unFollowConfirmDialog.show(getChildFragmentManager(), "changeVideo");
                }
            });
        }
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.ll_videoLib_change) {
        }
    }

    @Override
    public void getCollectListSuccess(BringGoodsVideoCollectInfo bringGoodsVideoCollectInfo, boolean isMore) {
        smartRefreshLayout.finishRefresh();
        selectVideoAdapter.loadMoreEnd();
        if (bringGoodsVideoCollectInfo == null) {
            setEmptyView();
            return;
        }
        if (bringGoodsVideoCollectInfo.data != null && !bringGoodsVideoCollectInfo.data.isEmpty()) {
            BrvahUtils.setData(selectVideoAdapter, bringGoodsVideoCollectInfo.data, isMore);
        } else {
            setEmptyView();
        }
    }

    @Override
    public void getMyVideoListSuccess(MyVideoBean myVideoBean, boolean isMore) {
        smartRefreshLayout.finishRefresh();
        selectVideoAdapter.loadMoreEnd();
        if (myVideoBean == null || myVideoBean.data == null) {
            setEmptyView();
            return;
        }
        if (!myVideoBean.data.isEmpty()) {
            BrvahUtils.setData(selectVideoAdapter, myVideoBean.data, isMore);
        } else {
            setEmptyView();
        }
    }

    @Override
    public void goodsPublishSuccess() {

    }

    @Override
    public void getGoodsInfoSuccess(GoodsMoneyInfo goodsMoneyInfo, boolean isMore) {

    }

    @Override
    public void getUserInfoSuccess() {

    }

    @Override
    public void checkProductPermissionSuccess(TTTakeGoodEntity entity) {

    }


    @Subscribe
    public void onEvent(TXUGCPublishTypeDef.TXPublishParam event) {
        if (event.startClassName.equals(getClass().getName())
                && event.startClassHashcode == hashCode()) {
            TTProgressBarDialog dialog = new TTProgressBarDialog();
            dialog.show(getChildFragmentManager(), getContext(), new TTProgressBarDialog.OnPublishCompleteInterface() {
                @Override
                public void onStartPublish(TTVideoInfo info) {
                    uploadVideoInfo = info;
                }

                @Override
                public void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param) {

                }

                @Override
                public void onPublishServerComplete(int publishId, String videoUrl, String coverUrl, int videoId) {
                    if (uploadVideoInfo != null && uploadVideoInfo.getId() == publishId) {
                        uploadVideoInfo.setVideoUrl(videoUrl);
                        uploadVideoInfo.setVideoLogo(coverUrl);
                        uploadVideoInfo.setId(videoId);
                        selectVideoAdapter.addData(uploadVideoInfo);
                    }
                }

                @Override
                public void onPublishFail(int publishId, String msg) {
                    uploadVideoInfo = null;
                }
            });
            dialog.uploadVideo2(event);
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
    }

    private class SelectVideoAdapter extends BaseQuickAdapter<TTVideoInfo, BaseViewHolder> {

        SelectVideoAdapter() {
            super(R.layout.frag_select_video_list_item);
        }

        @Override
        protected void convert(BaseViewHolder helper, TTVideoInfo item) {
            ImageView ivStauts = helper.getView(R.id.iv_bringGoodsSelectVideo_status);
            helper.setText(R.id.tv_bringGoodsSelectVideo_playsum, SPUtils.toNumber(item.getPlayNum()));
            Glide.with(mContext).load(item.getVideoLogo()).placeholder(R.mipmap.img_place_holder).into((ImageView) helper.getView(R.id.iv_bringGoodsSelectVideo));
            if (item.getRelResTyp() >1) {
                ivStauts.setVisibility(View.VISIBLE);
            } else {
                ivStauts.setVisibility(View.GONE);
            }
        }
    }
}
