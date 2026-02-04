package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.widget.ToolBarView;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.TTShopUser;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTShopCheckInrImpl;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTShopCheckInView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;

/**
 * @author XiangBill
 * @date 2020-1-2
 * @description 到店打卡人数
 * @params
 */
public class ShopCheckInPeopleAct extends TTBaseActivity<TTShopCheckInrImpl> implements ITTShopCheckInView {

    private ToolBarView toolBarView;
    private RecyclerView recyclerView;
    private SmartRefreshLayout refreshLayout;
    private ShopCheckInPeopleAdapter checkInPeopleAdapter;

    public static final String START_TIME = "startTime";
    public static final String END_TIME = "endTime";
    public static final String SHOP_ID = "shopId";
    private String startTime;
    private String endTime;
    private String shopId;

    public static void start(Context context, String startTime, String endTime, String shopId) {
        Intent starter = new Intent(context, ShopCheckInPeopleAct.class);
        starter.putExtra(START_TIME, startTime);
        starter.putExtra(END_TIME, endTime);
        starter.putExtra(SHOP_ID, shopId);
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
        startTime = getIntent().getStringExtra(START_TIME);
        endTime = getIntent().getStringExtra(END_TIME);
        shopId = getIntent().getStringExtra(SHOP_ID);
        toolBarView = findViewById(R.id.toolBarView);
        recyclerView = findViewById(R.id.recyclerView_shopCheckInList);
        refreshLayout = findViewById(R.id.refresh_layout);
        checkInPeopleAdapter = new ShopCheckInPeopleAdapter();
        checkInPeopleAdapter.setEnableLoadMore(true);
        checkInPeopleAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getClockUsersByShopId(true, startTime, endTime, shopId);
            }
        }, recyclerView);
        RvUtils.with(this).adapter(checkInPeopleAdapter).into(recyclerView);
    }

    @Override
    protected void initToolBar() {
        toolBarView.setTitle("到店打卡人数");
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
                mBasePresenter.getClockUsersByShopId(false, startTime, endTime, shopId);
            }
        });
    }

    @Override
    public void getMyClockHistoryList(List<ShopDetailData> shopDetailData, boolean isMore, boolean isLoadSuccess) {

    }

    @Override
    public void getClockUsersByShopId(List<TTShopUser> shopUsers, boolean isMore, boolean isLoadSuccess) {
        refreshLayout.finishRefresh();
        if (shopUsers == null || shopUsers.isEmpty()) {
            if (!isMore) {
                checkInPeopleAdapter.setHeaderAndEmpty(true);
                recyclerView.setBackgroundColor(Color.WHITE);
                checkInPeopleAdapter.setEmptyView(R.layout.view_empty_public, recyclerView);
            } else {
                checkInPeopleAdapter.loadMoreEnd();
            }
        } else {
            refreshLayout.setPrimaryColors(getResources().getColor(R.color.color_FFF4F4F4));
            recyclerView.setBackgroundColor(getResources().getColor(R.color.color_FFF4F4F4));
            BrvahUtils.setData(checkInPeopleAdapter, shopUsers, isMore);
        }
    }

    private void addFriendOrOpenChat(TTShopUser info, final int position) {
        if (!TTConfig.hasLogin()) {
            TTConfig.noUserLoginDo(mContext);
            return;
        }
        if (info != null && info.user != null) {
            if (info.imType != 1 && info.imType != 4) {
                TTConfig.intentImAct(mContext, info.user.mbPhn, info.user.truncName, info.user.userLogs);
            } else if (info.imType == 1) {
                showLoading();
                TTConfig.addFriends(info.user.userId, info.user.mbPhn, new TTIMListener() {
                    @Override
                    public void onImResult(boolean bool, int i, String msg) {
                        dismissLoading();
                        if (bool || i == 4) {
                            ToastUtils.show(mContext, "好友申请发送成功");
//                            TTShopUser ttShopUser = checkInPeopleAdapter.getData().get(position);
//                            if (entity.getItemType() != MultiPeopleEntity.TYPE_HEAD) {
                            checkInPeopleAdapter.getData().get(position).imType = 4;
                            checkInPeopleAdapter.notifyDataSetChanged();
//                            }
                        } else if (i == 2) {
                            TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                            dialog.show(getSupportFragmentManager(), "TTAddFriendFullDialog");
                        } else {
                            ToastUtils.show(mContext, msg);
                        }
                    }
                });
            }
        }
    }

    private LoadingDialog mLoadingDialog;

    private void showLoading() {
        if (mLoadingDialog == null)
            mLoadingDialog = new LoadingDialog(getContext());
        mLoadingDialog.show();
    }

    private void dismissLoading() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }

    private class ShopCheckInPeopleAdapter extends BaseQuickAdapter<TTShopUser, BaseViewHolder> {

        ShopCheckInPeopleAdapter() {
            super(R.layout.item_shop_checkin_people);
        }

        @Override
        protected void convert(final BaseViewHolder helper, final TTShopUser item) {
            ImageView ivAddFriends = helper.getView(R.id.iv_checkIn_addFriends);
            helper.setText(R.id.iv_checkIn_date, item.clockMsg);
            if (item.imType == 1) {
                ivAddFriends.setImageResource(R.mipmap.ic_add_friend);
            } else if (item.imType == 2) {
                ivAddFriends.setImageResource(R.mipmap.ic_private_letter);
            } else if (item.imType == 3) {
                ivAddFriends.setImageResource(R.mipmap.ic_private_letter);
            } else if (item.imType == 4) {
                ivAddFriends.setImageResource(R.mipmap.ic_pending);
            }
            if (item.user != null) {
                GlideUtils.loadCircle(mContext, item.user.logo, R.mipmap.tt_icon_base_user_pic, (ImageView) helper.getView(R.id.iv_checkIn_userHead));
                helper.setText(R.id.tv_shopCheckIn_userName, item.user.nickName);
            }
            ivAddFriends.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    addFriendOrOpenChat(item, helper.getAdapterPosition());
                }
            });
        }
    }
}
