package cn.tfb.msshop.ttlibrary.ucg;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.StatusBarUtil;
import com.mvp.base.util.StatusBarUtils;
import com.mvp.base.util.ViewUtils;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.BgmAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicRootEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.BGMNewPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.IBGMNewListView;
import cn.tfb.msshop.ttlibrary.widget.MyTitleBarView;

/**
 * @author XiangBill
 * @date 2019-6-12
 * @description 更多音乐 推荐更多 公用
 * @params
 */

public class TTBGMMoreListActivity extends BaseActivity<BGMNewPresenterImpl> implements IBGMNewListView {

    private SmartRefreshLayout refreshLayout;
    private MyTitleBarView mBarView;
    private RecyclerView recyclerView;
    private View viewStatusBar;
    private BgmAdapter mAdapter;
    private int type;
    public static final String KEY_TYPE = "type";
    private BGMNewPresenterImpl bgmNewPresenter;

    public static void start(Activity context, int type) {
        Intent starter = new Intent(context, TTBGMMoreListActivity.class);
        starter.putExtra(KEY_TYPE, type);
        context.startActivityForResult(starter, TTBGMNewActivity.KEY_BGM_MORE);
//        context.overridePendingTransition(R.anim.anim_bottom_in, 0);
    }

    @Override
    protected BGMNewPresenterImpl createPresenter() {
        return bgmNewPresenter;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_bgm_more_list_layout;
    }

    @Override
    protected void initView() {
        bgmNewPresenter = new BGMNewPresenterImpl(this, type == 5 ? 20 : 9);
        type = getIntent().getIntExtra(KEY_TYPE, 0);
        viewStatusBar = findViewById(R.id.view_status_bar);
        mBarView = findViewById(R.id.mBar_view_bgmMore);
        recyclerView = findViewById(R.id.recycler_bgmMore);
        refreshLayout = findViewById(R.id.smartRefreshLayout_bgmMore);
        StatusBarUtil.setTranslucentForImageViewInFragment(this, null);
        ViewUtils.FlymeSetStatusBarLightMode(this.getWindow(), false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ViewGroup.LayoutParams lp = viewStatusBar.getLayoutParams();
            lp.height = StatusBarUtils.getStatusBarHeight(this);
            viewStatusBar.setLayoutParams(lp);
        }

        TTVideoActUtils.addTTActivity(this);
        mAdapter = new BgmAdapter(type);
        mAdapter.setBgmNewPresenter(bgmNewPresenter);
        if (type == 5) {
            mBarView.init("更多", (Activity) this);
        } else { //否則是6
            mBarView.init("推荐", (Activity) this);
        }
        mAdapter.setEnableLoadMore(true);
        mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                loadData(true);
            }
        }, recyclerView);
        RvUtils.with(this).adapter(mAdapter).into(recyclerView);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        loadData(false);
    }

    private void loadData(boolean isLoadMore) {
        if (type == 5) {
            bgmNewPresenter.getBgmTabList(-1, isLoadMore, false);
        } else {
            bgmNewPresenter.getBgmRecommendList(isLoadMore);
        }
    }

    @Override
    protected void registerListener() {
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                mAdapter.itemClick(position);
            }
        });
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                loadData(false);
            }
        });
    }

    @Override
    public void onBackPressed() {
        onBack();
    }

    private void onBack() {
        if (mAdapter != null) {
            mAdapter.pauseBgm();
        }
        finish();
        overridePendingTransition(0, R.anim.anim_bottom_out);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mAdapter != null) {
            mAdapter.pauseBgm();
        }
    }

    @Override
    protected void onDestroy() {
        if (mAdapter != null) mAdapter.clear(false);
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    public void getMusicListView(List<MusicEntity> list, boolean isMore) {
        PromptHelper.dismissLoadingDialog();
        refreshLayout.finishRefresh();
        if (list == null) {
            if (!isMore) {
                mAdapter.setHeaderAndEmpty(true);
                mAdapter.setEmptyView(R.layout.view_empty_public, recyclerView);
            } else {
                mAdapter.loadMoreEnd();
            }
        } else {
            BrvahUtils.setData(mAdapter, list, isMore);
        }
    }

    @Override
    public void getMusicReulstListView(List<MusicEntity> list, boolean isMore) {

    }

    @Override
    public void getBgmRootListView(MusicRootEntity musicRootEntity) {

    }

    @Override
    public void getMusicFavorites(MusicEntity musicEntity, int position, String opType,int searchType) {
        if (opType.equals("add")) {
            if (musicEntity != null) {
                ToastUtils.show(mActivity, "收藏成功");
                mAdapter.getData().get(position).collectId = musicEntity.collectId;
                mAdapter.notifyItemChanged(position);
                EventBus.getDefault().post(BroadcastAction.ACTION_BGM_COLLECT);
            } else {
                ToastUtils.show(mActivity, "收藏失败");
            }
        } else {
            if (musicEntity != null) {
                ToastUtils.show(mActivity, "取消成功");
                mAdapter.getData().get(position).collectId = null;
                mAdapter.notifyItemChanged(position);
                EventBus.getDefault().post(BroadcastAction.ACTION_BGM_COLLECT);
            } else {
                ToastUtils.show(mActivity, "取消失败");
            }
        }
    }
}
