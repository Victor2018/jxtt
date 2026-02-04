package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.widget.ToolBarView;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.TTShopUser;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTShopCheckInrImpl;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.view.ITTShopCheckInView;

/**
 * @author XiangBill
 * @date 2020-1-2
 * @description 到店打卡记录
 * @params
 */
public class ShopCheckInRecordingAct extends TTBaseActivity<TTShopCheckInrImpl> implements ITTShopCheckInView {

    private ToolBarView toolBarView;
    private RecyclerView recyclerView;
    private SmartRefreshLayout refreshLayout;
    private ShopCheckInRecordingAdapter recordingAdapter;

    public static void start(Context context) {
        Intent starter = new Intent(context, ShopCheckInRecordingAct.class);
        context.startActivity(starter);
    }
    @Override
    protected TTShopCheckInrImpl createPresenter() {
        return new TTShopCheckInrImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_shop_checin_list;
    }

    @Override
    protected void initView() {
        toolBarView = findViewById(R.id.toolBarView);
        recyclerView = findViewById(R.id.recyclerView_shopCheckInList);
        refreshLayout = findViewById(R.id.refresh_layout);
        recordingAdapter = new ShopCheckInRecordingAdapter();
        recordingAdapter.setEnableLoadMore(true);
        recordingAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getMyClockHistoryList(true);
            }
        }, recyclerView);
        RvUtils.with(this).adapter(recordingAdapter).into(recyclerView);
    }

    @Override
    protected void initToolBar() {
        toolBarView.setTitle("到店打卡记录");
    }

    @Override
    protected void initData() {
        refreshLayout.autoRefresh();
    }

    @Override
    protected void registerListener() {
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getMyClockHistoryList(false);
            }
        });
    }

    @Override
    public void getMyClockHistoryList(List<ShopDetailData> shopDetailData, boolean isMore, boolean isLoadSuccess) {
        refreshLayout.finishRefresh();
        if (shopDetailData == null || shopDetailData.isEmpty()) {
            if (!isMore) {
                recordingAdapter.setHeaderAndEmpty(true);
                recyclerView.setBackgroundColor(Color.WHITE);
                recordingAdapter.setEmptyView(R.layout.view_empty_public, recyclerView);
            } else {
                recordingAdapter.loadMoreEnd();
            }
        } else {
            refreshLayout.setPrimaryColors(getResources().getColor(R.color.color_FFF4F4F4));
            recyclerView.setBackgroundColor(getResources().getColor(R.color.color_FFF4F4F4));
            BrvahUtils.setData(recordingAdapter, shopDetailData, isMore);
        }
    }

    @Override
    public void getClockUsersByShopId(List<TTShopUser> shopUsers, boolean isMore, boolean isLoadSuccess) {

    }

    private class ShopCheckInRecordingAdapter extends BaseQuickAdapter<ShopDetailData, BaseViewHolder> {

        ShopCheckInRecordingAdapter() {
            super(R.layout.item_shop_checkin_recording);
        }

        @Override
        protected void convert(final BaseViewHolder helper, final ShopDetailData item) {
            TextView tvDiscount = helper.getView(R.id.tv_shopCheckIn_RecordingDiscount);
            LinearLayout llDiscount = helper.getView(R.id.ll_shopCheckIn_RecordingDiscount);
            GlideUtils.loadRound2(mContext, item.shopLogUrl, R.color.white, R.color.white,
                    4, (ImageView) helper.getView(R.id.iv_shopCheckIn_RecordingImg));
            helper.setText(R.id.tv_shopCheckIn_RecordingName, item.shopName);
            helper.setText(R.id.tv_shopCheckIn_RecordingType, item.businessTypeDesc);
            helper.setText(R.id.tv_shopCheckIn_RecordingAddress, item.shopAddress);
            helper.setVisible(R.id.iv_shopCheckIn_RecordingProof, !item.shopStatus.equals("0"));
            String discount = "";
            if (item.cutdownType == 1){
                DecimalFormat df = new DecimalFormat("0.#");
                discount = String.format(Locale.getDefault(),"进店%s折",df.format(item.discountValue));
            }else if (item.cutdownType == 2){
                DecimalFormat df = new DecimalFormat("0.##");
                discount = String.format(Locale.getDefault(),"立减%s元",df.format(item.cutdownAmt));
            }else{
            }
            llDiscount.setVisibility(item.hasDiscount ==1 ? View.VISIBLE :View.VISIBLE);
            tvDiscount.setText(discount);
            helper.setOnClickListener(R.id.iv_shopCheckIn_RecordingProof, new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });
        }
    }
}
