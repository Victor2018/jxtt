package cn.tfb.msshop.ttlibrary.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;


import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTGiftPackagePresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.GiftGivingActivity;
import cn.tfb.msshop.ttlibrary.ui.MyGiftPackageActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.view.ITTGifPackageView;

/**
 * @author XiangBill
 * @date 2019-9-19
 * @description 我的礼包
 * @params
 */

public class MyGiftPackageFragment extends BaseFragment<TTGiftPackagePresenterImpl> implements ITTGifPackageView {

    private SmartRefreshLayout smartRefreshLayout;
    private RecyclerView recyclerView;
    private MyGiftAdapter myGiftAdapter;
    private MyGiftPackageActivity myGiftPackageActivity;
    private int tabType;//tab類型

    public static Fragment newInstance(int tabType) {
        MyGiftPackageFragment givingFragment = new MyGiftPackageFragment();
        Bundle args = new Bundle();
        args.putInt(GiftGivingActivity.TAB_TYPE, tabType);
        givingFragment.setArguments(args);
        return givingFragment;
    }

    @Override
    protected void initView() {
        myGiftPackageActivity = (MyGiftPackageActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_giftGivingList);
//        smartRefreshLayout.setPrimaryColors();
        recyclerView = mView.findViewById(R.id.recycler_giftGiving);
        myGiftAdapter = new MyGiftAdapter();
        myGiftAdapter.setEnableLoadMore(false);
        myGiftAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                loadData(true);
            }
        }, recyclerView);
        RvUtils.with(mActivity).adapter(myGiftAdapter).into(recyclerView);
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tabType = getArguments().getInt(GiftGivingActivity.TAB_TYPE);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.frag_my_gift_package_list;
    }

    @Override
    protected TTGiftPackagePresenterImpl createPresenter() {
        return new TTGiftPackagePresenterImpl(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        loadData(false);
    }

    private void loadData(boolean isMore) {
        if (tabType == 3) {
            mBasePresenter.getShopWinningList(isMore, false);
        } else {
            mBasePresenter.getPackageProduct(tabType, isMore, tabType == 1);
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
        myGiftAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                String url = TTConfig.encryptUserInfoIntoURL(mContext, myGiftAdapter.getData().get(position).getGiftPackageUrl());
                if (!TextUtils.isEmpty(url) && !"".equals(url)) {
                    TTConfig.openWebView(mContext, url);
                } else {
                    PromptHelper.showToast(mContext, "礼包地址错误");
                }
            }
        });
    }

    @Override
    public void getPackageProduct(GiftPackageInfo giftPackageInfo, boolean isMore) {
        smartRefreshLayout.finishRefresh();
        myGiftAdapter.loadMoreEnd();
        if (giftPackageInfo == null) return;
        if (myGiftPackageActivity != null) {
            myGiftPackageActivity.refreshTab(tabType, giftPackageInfo.getCount());
        }
        if (giftPackageInfo.getData() != null && !giftPackageInfo.getData().isEmpty()) {
            BrvahUtils.setData(myGiftAdapter, giftPackageInfo.getData(), isMore);
        } else {
            if (isMore) return;
            myGiftAdapter.setHeaderAndEmpty(true);
            View emptyView = LayoutInflater.from(mActivity).inflate(R.layout.view_empty_public, recyclerView, false);
            TextView tvMsg = emptyView.findViewById(R.id.tv_emptyListBlack);
            tvMsg.setText("最近3天内暂无相关内容哦!");
            myGiftAdapter.setEmptyView(emptyView);
        }
    }

    @Override
    public void getShopWinningList(List<GiftPackageInfo.GiftPackageInfoItem> giftPackageInfos, boolean isMore) {
        smartRefreshLayout.finishRefresh();
        if (giftPackageInfos == null || giftPackageInfos.isEmpty()) {
            if (isMore){
                myGiftAdapter.loadMoreEnd();
                return;
            }
            myGiftAdapter.setHeaderAndEmpty(true);
            View emptyView = LayoutInflater.from(mActivity).inflate(R.layout.view_empty_public, recyclerView, false);
            TextView tvMsg = emptyView.findViewById(R.id.tv_emptyListBlack);
            tvMsg.setText("最近3天内暂无相关内容哦!");
            myGiftAdapter.setEmptyView(emptyView);
        } else {
            if (isMore) {
                myGiftAdapter.loadMoreComplete();
                myGiftAdapter.addData(giftPackageInfos);
            } else {
                myGiftAdapter.setNewData(giftPackageInfos);
                myGiftAdapter.disableLoadMoreIfNotFullPage();
            }
        }
    }

    @Override
    public void getShopWinningListFail(boolean isMore) {
        if (isMore) {
            myGiftAdapter.loadMoreComplete();
        }else{
            smartRefreshLayout.finishRefresh();
        }
    }

    private class MyGiftAdapter extends BaseQuickAdapter<GiftPackageInfo.GiftPackageInfoItem, BaseViewHolder> {

        MyGiftAdapter() {
            super(R.layout.act_my_gift_package_item_layout);
        }

        @Override
        protected void convert(final BaseViewHolder helper, final GiftPackageInfo.GiftPackageInfoItem item) {
            ImageView ivStatus = helper.getView(R.id.iv_myGiftItem_status);
            TextView tvStatus = helper.getView(R.id.tv_myGiftItem_status);
            GlideUtils.load(mActivity, item.getProductMainUrl(), R.mipmap.ic_default_img, R.mipmap.ic_default_img, ((ImageView) helper.getView(R.id.iv_myGiftItem_img)));
            helper.setText(R.id.tv_myGiftItem_content, item.getProductTitle());
            if (item.getSponsorName() != null && !TextUtils.isEmpty(item.getSponsorName())) {
                String name = "活动由" + "“" + item.getSponsorName() + "”" + " 提供 ";
                SpannableString spannableString = new SpannableString(name);
                ForegroundColorSpan colorSpan = new ForegroundColorSpan(Color.parseColor("#FFFF6619"));
                int start = name.indexOf('“');
                int end = name.indexOf('”') + 1;
                spannableString.setSpan(colorSpan, start, end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                helper.setText(R.id.tv_myGiftItem_name, spannableString);
            }
            if (tabType == 3) {
                tvStatus.setText(item.getWinningTime() + "     已开奖");
                return;
            }
            if (item.getStatus() == 0) {
                if (item.getActivityType() == 1) {//拼團禮包
                    int differSum = item.getSumNumber() - item.getCurrentNumber();
                    String sumStr = "当前共" + item.getCurrentNumber() + "人参团，还差" + differSum + "人成团";
                    SpannableString spannableString = new SpannableString(sumStr);
                    ForegroundColorSpan colorSpan1 = new ForegroundColorSpan(Color.parseColor("#FFFF6619"));
                    ForegroundColorSpan colorSpan2 = new ForegroundColorSpan(Color.parseColor("#FFFF6619"));
                    int start = sumStr.indexOf('共') + 1;
                    int end = sumStr.indexOf('人');
                    int start2 = sumStr.indexOf('差') + 1;
                    int end2 = sumStr.lastIndexOf('人');
                    spannableString.setSpan(colorSpan1, start, end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                    spannableString.setSpan(colorSpan2, start2, end2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
//                helper.setText(R.id.tv_myGiftItem_name, spannableString);
                    tvStatus.setText(spannableString);
                    ivStatus.setVisibility(View.GONE);
                } else {
                    tvStatus.setText("未领取");
                }
            } else if (item.getStatus() == 1) {
                if (item.getActivityType() == 1) {//拼團禮包
                    if (tabType == 1) {
                        ivStatus.setImageResource(R.mipmap.tt_icon_yizhongjiang);
                        tvStatus.setTextColor(getResources().getColor(R.color.color_FF13CB50));
                        tvStatus.setText("已中奖");
                    } else {
                        tvStatus.setText("已开奖");
                        tvStatus.setTextColor(getResources().getColor(R.color.color_FF999999));
                    }
                } else {//普通禮包
                    tvStatus.setText("已领取");
                }
            } else if (item.getStatus() == 2) {
                ivStatus.setImageResource(R.mipmap.tt_icon_weizhongjiang);
                tvStatus.setText("未中奖");
                tvStatus.setTextColor(getResources().getColor(R.color.color_FF999999));
            } else if (item.getStatus() == 3) {
                ivStatus.setImageResource(R.mipmap.tt_icon_yiguoqi);
                tvStatus.setText("已过期");
                tvStatus.setTextColor(getResources().getColor(R.color.color_FF999999));
                if (tabType == 1) {
                    ivStatus.setVisibility(View.VISIBLE);
                } else {
                    ivStatus.setVisibility(View.GONE);
                }
            }
        }
    }
}
