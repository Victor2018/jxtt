package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.tencent.ugc.TXVideoEditConstants;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTGiftGivingPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.GiftGivingActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.view.ITTGiftGivingView;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.VideoPreviewDialog;
import cn.tfb.msshop.ttlibrary.widget.VoicePreviewDialog;

/**
 * @author XiangBill
 * @date 2019-7-8
 * @description 語音和視頻公用
 * @params
 */

public class GiftGivingFragment extends BaseFragment<TTGiftGivingPresenterImpl> implements ITTGiftGivingView,
        VideoPreviewDialog.OnGivingVideoClick, VoicePreviewDialog.OnDownLoadVideoClick {

    private SmartRefreshLayout smartRefreshLayout;
    private RecyclerView recyclerView;
    private GiftGivingAdapter giftGivingAdapter;
    private int distance;//滑动距离
    private boolean visible = true;
    private int tabType;//tab類型
    private int intentType;//入口類型
    private GiftGivingActivity giftGivingActivity;
    private VideoPreviewDialog videoPreviewDialog;
    private VoicePreviewDialog voicePreviewDialog;

    public static Fragment newInstance(int tabType, int intentType) {
        GiftGivingFragment givingFragment = new GiftGivingFragment();
        Bundle args = new Bundle();
        args.putInt(GiftGivingActivity.TAB_TYPE, tabType);
        args.putInt(GiftGivingActivity.INTENT_TYPE, intentType);
        givingFragment.setArguments(args);
        return givingFragment;
    }


    @Override
    protected void initView() {
        giftGivingActivity = (GiftGivingActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_giftGivingList);
        recyclerView = mView.findViewById(R.id.recycler_giftGiving);
        giftGivingAdapter = new GiftGivingAdapter();
        giftGivingAdapter.setEnableLoadMore(false);
        giftGivingAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                refresh(tabType, true,false);
            }
        }, recyclerView);
        RvUtils.with(mActivity).gridLayout(3).adapter(giftGivingAdapter).into(recyclerView);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tabType = getArguments().getInt(GiftGivingActivity.TAB_TYPE);
        intentType = getArguments().getInt(GiftGivingActivity.INTENT_TYPE);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.frag_gift_giving_list;
    }

    @Override
    protected TTGiftGivingPresenterImpl createPresenter() {
        return new TTGiftGivingPresenterImpl(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        refresh(tabType, false,true);
    }

    public void refresh(int tabType, boolean isMore,boolean isLoading) {
        if (tabType == 0) {
            mBasePresenter.getTabList(isMore,isLoading, intentType, 1, 2, 1);
        } else {
            mBasePresenter.getTabList(isMore,false, intentType, 1, 1, 1);
        }
    }

    @Override
    protected void registerListener() {
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                EventBus.getDefault().post(BroadcastAction.ACTION_GIFTGIVING_SUCCESS);
//                initData();
            }
        });
        giftGivingAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                GiftGivingTabListEntity giftGivingTabListEntity = giftGivingAdapter.getData().get(position);
                if (tabType == 0) {
                    if (voicePreviewDialog == null) {
                        voicePreviewDialog = new VoicePreviewDialog();
                    }
                    voicePreviewDialog.setDownLoadClickListener(GiftGivingFragment.this);
                    voicePreviewDialog.show(getFragmentManager(), "voicePreview", intentType, giftGivingTabListEntity);
                } else {
                    if (videoPreviewDialog == null) {
                        videoPreviewDialog = new VideoPreviewDialog();
                    }
                    videoPreviewDialog.setGivingListener(GiftGivingFragment.this);
                    videoPreviewDialog.show(getFragmentManager(), "videoPreview", intentType, giftGivingTabListEntity);
                }
            }
        });
    }

    @Override
    public void onGivingVoiceClick(GiftGivingTabListEntity givingTabListEntity) {
        if (givingTabListEntity != null && giftGivingActivity != null) {
            giftGivingActivity.previewClick(givingTabListEntity);
        }
    }

    @Override
    public void onGivingVideoClick(GiftGivingTabListEntity givingTabListEntity) {
        if (givingTabListEntity != null && giftGivingActivity != null) {
            giftGivingActivity.previewClick(givingTabListEntity);
        }
    }

    @Override
    public void postImageListSuccess(List<RecordingImgeEntity> list, boolean isMore) {

    }

    @Override
    public void createSignatureSuccess(String sign) {

    }

    @Override
    public void onVideoInfoResult(TXVideoEditConstants.TXVideoInfo videoInfo) {

    }

    @Override
    public void onVoiceInfoResult(boolean isSuccess, String filePath) {

    }

    @Override
    public void uploadSucceed(int publishId, String videoUrl, String coverUrl, int videoId) {

    }

    @Override
    public void uploadFail(int publishId) {

    }

    @Override
    public void postTabCountSuccess(GiftGivingTabCountEntity giftGivingTabCountEntity) {

    }

    @Override
    public void postTabListSuccess(List<GiftGivingTabListEntity> giftGivingTabListEntities, boolean isMore) {
//        PromptHelper.dismissLoadingDialog();
        smartRefreshLayout.finishRefresh();
        if (isMore) {
            giftGivingAdapter.loadMoreEnd();
        }
        if (giftGivingTabListEntities == null || giftGivingTabListEntities.isEmpty()) {
            giftGivingAdapter.setHeaderAndEmpty(true);
            View emptyView = LayoutInflater.from(mActivity).inflate(R.layout.view_empty_list_white, recyclerView, false);
            TextView textView = emptyView.findViewById(R.id.tv_emptyListBlack);
            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            textView.setTextColor(mActivity.getResources().getColor(R.color.color_FFBDBDBD));
            if(tabType == 0){
                textView.setText("去录制你的第一个送礼语音吧！");
            }else{
                textView.setText("去录制你的第一个送礼视频吧！");
            }
            giftGivingAdapter.setEmptyView(emptyView);
            return;
        }
        BrvahUtils.setData(giftGivingAdapter, giftGivingTabListEntities, isMore);
    }

    @Override
    public void giftGivingDelete(boolean isSuccess, int position) {
        if (giftGivingAdapter != null && isSuccess) {
            giftGivingAdapter.getData().remove(position);
            giftGivingAdapter.notifyItemRemoved(position);
            giftGivingAdapter.notifyDataSetChanged();
            EventBus.getDefault().post(BroadcastAction.ACTION_GIFTGIVING_SUCCESS);
        }
    }

    private class GiftGivingAdapter extends BaseQuickAdapter<GiftGivingTabListEntity, BaseViewHolder> {

        private TTMsgDialog deleteDialog;

        GiftGivingAdapter() {
            super(R.layout.frag_gift_giving_list_item);
        }

        @Override
        protected void convert(final BaseViewHolder helper, final GiftGivingTabListEntity item) {
            ImageView ivIcon = helper.getView(R.id.iv_giftGiving_icon);
            ImageView ivDelete = helper.getView(R.id.iv_giftGiving_delete);
            ImageView ivBg = helper.getView(R.id.iv_giftGiving_imgBg);
            ImageView ivMode = helper.getView(R.id.iv_giftGiving_imgMode);
            TextView tvCheck = helper.getView(R.id.tv_giftGiving_check);
            helper.setText(R.id.tv_giftGiving_date, item.getIssueTimeDate());
            helper.setText(R.id.tv_giftGiving_content, item.getTitle());
            GlideUtils.loadRound2(mActivity, item.getVideoLogo(), R.mipmap.img_place_holder, R.mipmap.img_place_holder,
                    10, ((ImageView) helper.getView(R.id.iv_giftGiving_img)));
            //只有用戶私有的情況下才顯示刪除按鈕
            if (item.getPrivateType() == 1) {
                ivDelete.setVisibility(View.VISIBLE);
                ivMode.setVisibility(View.GONE);
            } else {
                ivDelete.setVisibility(View.GONE);
                ivMode.setVisibility(View.VISIBLE);
            }
            if (tabType == 0) {
                ivIcon.setImageResource(R.drawable.tt_icon_voice_white_playing_3);
            } else {
                ivIcon.setImageResource(R.mipmap.icon_play);
            }
            if (item.getCheckStatus() == 2) {
                tvCheck.setVisibility(View.VISIBLE);
                ivBg.setVisibility(View.VISIBLE);
                tvCheck.setText("审核不通过");
            }else if(item.getCheckStatus() == 0){
                tvCheck.setVisibility(View.GONE);
                ivBg.setVisibility(View.GONE);
            } else {
                tvCheck.setVisibility(View.VISIBLE);
                ivBg.setVisibility(View.GONE);
                tvCheck.setText("审核中");
            }
            ivDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDeleteDialog(item.getId(), helper.getAdapterPosition());
                }
            });
        }

        private void showDeleteDialog(final int id, final int position) {
            if (deleteDialog == null) {
                deleteDialog = new TTMsgDialog().setMsg("是否确认删除此视频送礼说？");
            }
            deleteDialog.setConfirmClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mBasePresenter.deleteGiftGiving(id, position);
                    deleteDialog.dismiss();
                }
            });
            deleteDialog.show(getFragmentManager(), "deleteDialog");
        }
    }

//    private void scrollHide() {
//        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
//            @Override
//            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
//                super.onScrollStateChanged(recyclerView, newState);
//            }
//
//            @Override
//            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
//                super.onScrolled(recyclerView, dx, dy);
//                if (distance < -ViewConfiguration.getTouchSlop() && !visible) {
//                    //显示fab
//                    giftGivingActivity.showDeleteWatermark();
//                    distance = 0;
//                    visible = true;
//                } else if (distance > ViewConfiguration.getTouchSlop() && visible) {
//                    //隐藏
//                    giftGivingActivity.hideDeleteWatermark();
//                    distance = 0;
//                    visible = false;
//                }
//                if ((dy > 0 && visible) || (dy < 0 && !visible))//向下滑并且可见  或者  向上滑并且不可见
//                    distance += dy;
//            }
//        });
//    }
}
