package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;

import com.autonavi.amap.mapcore.interfaces.IAMap;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.widget.ToolBarView;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.RankingMoreListAdapter;
import cn.tfb.msshop.ttlibrary.entity.RankingInfo;
import cn.tfb.msshop.ttlibrary.presenter.ITTRankingListPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTRankingListPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTRankingListView;

/**
 * @author XiangBill
 * @date 2019-3-12
 * @description 更多榜单（家乡话题排行榜）
 * @params
 */

public class TTRankingMyListActivity extends BaseActivity<TTRankingListPresenterImpl> implements ITTRankingListView {

    private RecyclerView recyclerView;
    private ImageView ivBack;
    private ToolBarView toolBarView;
    private RankingMoreListAdapter moreListAdapter;
    private SmartRefreshLayout smartRefreshLayout;

    @Override
    protected TTRankingListPresenterImpl createPresenter() {
        return new TTRankingListPresenterImpl(this);
    }

    public static void startAct(Activity context) {
        Intent intent = new Intent(context, TTRankingMyListActivity.class);
        intent.putExtra("", "");
        context.startActivity(intent);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_my_ranking_list;
    }

    @Override
    protected void initView() {
        setTranslucentForImageViewInFragment();
        ivBack = findViewById(R.id.iv_rankingMyBack);
        recyclerView = findViewById(R.id.recycle_rankingMy);
        smartRefreshLayout = findViewById(R.id.smartRefreshLayout_rankingMyList);
        toolBarView = findViewById(R.id.toolBarView);
        moreListAdapter = new RankingMoreListAdapter(this, 1);
        moreListAdapter.setEnableLoadMore(true);
        moreListAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getMyDataList(true);
            }
        }, recyclerView);
        RvUtils.with(this).adapter(moreListAdapter).into(recyclerView);
        TTVideoActUtils.addTTActivity(this);
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    protected void initData() {
        smartRefreshLayout.autoRefresh();
    }

    @Override
    protected void registerListener() {
        ivBack.setOnClickListener(this);
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getMyDataList(false);
            }
        });
        moreListAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                LeaderboardActivity.intentStart(TTRankingMyListActivity.this, moreListAdapter.getData().get(position).getTopicId());
            }
        });
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_rankingMyBack) {
            onBackPressed();
        }
    }

    @Override
    public void setMyDataListView(RankingInfo rankingInfo, boolean isMore, boolean isLoadSuccess) {
        smartRefreshLayout.finishRefresh();
        if (rankingInfo == null || rankingInfo.getData() == null) {
            if (!isMore) {
                moreListAdapter.setHeaderAndEmpty(true);
                moreListAdapter.setEmptyView(R.layout.view_empty_list_black, recyclerView);
            } else {
                moreListAdapter.loadMoreEnd();
            }
        } else {
            BrvahUtils.setData(moreListAdapter, rankingInfo.getData(), isMore);
        }
    }

    @Override
    public void setDataListView(RankingInfo rankingInfo, boolean isMore, boolean isLoadSuccess) {
    }

}
