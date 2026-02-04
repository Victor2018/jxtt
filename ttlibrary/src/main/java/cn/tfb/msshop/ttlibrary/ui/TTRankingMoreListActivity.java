package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.ActivityUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.tencent.cos.xml.utils.StringUtils;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.RankingMoreListAdapter;
import cn.tfb.msshop.ttlibrary.entity.MoreRankingInfo;
import cn.tfb.msshop.ttlibrary.entity.RankingInfo;
import cn.tfb.msshop.ttlibrary.presenter.ITTRankingListPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTRankingListPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTRankingListView;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author XiangBill
 * @date 2019-3-12
 * @description 更多榜单（家乡话题排行榜）
 * @params
 */

public class TTRankingMoreListActivity extends BaseActivity<ITTRankingListPresenter> implements ITTRankingListView {

    private RecyclerView recyclerView;
    private TextView tvMoreRanking;//更多选项按钮
    private TextView tvRankingMy;
    private RankingMoreListAdapter moreListAdapter;
    private ImageView ivBack;
    private ImageView ivShare;
    private SmartRefreshLayout smartRefreshLayout;
    private ProgressActivity commonListProgress;
    private RelativeLayout rlTitle;
    private View listHeadView;
    private TopicShareDialog dialog;
    private int mDistance = 0;//用来累计每次滑动的Y坐标

    @Override
    protected ITTRankingListPresenter createPresenter() {
        return new TTRankingListPresenterImpl(this);
    }

    public static void startAct(Activity context) {
        Intent intent = new Intent(context, TTRankingMoreListActivity.class);
        intent.putExtra("", "");
        context.startActivity(intent);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_ranking_more_list;
    }

    @Override
    protected void initView() {
        listHeadView = View.inflate(this, R.layout.tt_ranking_more_list_head, null);
        tvMoreRanking = listHeadView.findViewById(R.id.tv_rankingMore);
        tvRankingMy = listHeadView.findViewById(R.id.tv_rankingMy);
        setTranslucentForImageViewInFragment();
        ivBack = findViewById(R.id.iv_rankingMoreBack);
        ivShare = findViewById(R.id.iv_rankingMoreShare);
        recyclerView = findViewById(R.id.recycle_rankingMore);
        commonListProgress = findViewById(R.id.common_list_progress);
        smartRefreshLayout = findViewById(R.id.smartRefreshLayout_rankingMoreList);
        rlTitle = findViewById(R.id.rl_ranking_title);
        rlTitle.getBackground().mutate().setAlpha(0);
        moreListAdapter = new RankingMoreListAdapter(this, 0);
        moreListAdapter.addHeaderView(listHeadView);
        moreListAdapter.setEnableLoadMore(true);
        moreListAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getDataList(true);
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
        mBasePresenter.getDataList(false);
    }

    @Override
    protected void registerListener() {
        tvMoreRanking.setOnClickListener(this);
        tvRankingMy.setOnClickListener(this);
        ivBack.setOnClickListener(this);
        ivShare.setOnClickListener(this);
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getDataList(false);
            }
        });
        moreListAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (!moreListAdapter.getData().isEmpty() && moreListAdapter.getData() != null) {
                    LeaderboardActivity.intentStart(TTRankingMoreListActivity.this, moreListAdapter.getData().get(position).getTopicId());
                }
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
                mDistance += dy;
                if (mDistance >= 0 && mDistance < 765) {
                    rlTitle.getBackground().mutate().setAlpha(mDistance / 3);
                } else if (mDistance >= 755) {
                    rlTitle.getBackground().mutate().setAlpha(255);
                }
            }
        });
//        nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
//
//            @Override
//            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
//                //顶部栏透明度控制
//if (dy >= 0 && dy < 765) {
//                    rlTitle.getBackground().mutate().setAlpha(dy / 3);
//                } else if (dy >= 755) {
//                    rlTitle.getBackground().mutate().setAlpha(255);
//                }
//            }
//        });
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.tv_rankingMore) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(this);
                return;
            }
            startActivity(new Intent(this, TTTopicMoreListActivity.class));
        } else if (viewId == R.id.iv_rankingMoreShare) {
            if (dialog == null) {
                dialog = new TopicShareDialog();
            }
            dialog.show(getSupportFragmentManager(), TopicShareDialog.TOPIC_RANKING_LIST, "", R.drawable.tt_icon_bangdan_mrt);
        } else if (viewId == R.id.iv_rankingMoreBack) {
            ActivityUtil.stopActivity(this);
        } else if (viewId == R.id.tv_rankingMy) {
            if(TTConfig.hasLogin()){
                TTRankingMyListActivity.startAct(this);
            }else{
                TTConfig.noUserLoginDo(this);
            }
        }
    }

    @Override
    public void setDataListView(RankingInfo rankingInfo, boolean isMore, boolean isLoadSuccess) {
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
    public void setMyDataListView(RankingInfo rankingInfo, boolean isMore, boolean isLoadSuccess) {

    }

}
