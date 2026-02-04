package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.fragment.BaseFragment;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.BgmAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicRootEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.BGMNewPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTBGMNewActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.IBGMNewListView;

/**
 * @author XiangBill
 * @date 2019-6-12
 * @description 热歌 飙升 最新榜
 * @params
 */

public class BgmHotListFragment extends BaseFragment<BGMNewPresenterImpl> implements IBGMNewListView {

    public static final String SEARCH_BGM_TYPE = "searchBgmType";
    private RecyclerView recyclerView;
    private int searchBgmType;
    private boolean isViewCreated;//Fragment的View加载完毕的标记
    private boolean isUIVisible; //Fragment对用户可见的标记
    private BgmAdapter mAdapter;
    private TTBGMNewActivity ttbgmNewActivity;
    private BGMNewPresenterImpl bgmNewPresenter;

    public static Fragment newInstance(int searchBgmType) {
        BgmHotListFragment searchBgmListFragment = new BgmHotListFragment();
        Bundle args = new Bundle();
        args.putInt(SEARCH_BGM_TYPE, searchBgmType);
        searchBgmListFragment.setArguments(args);
        return searchBgmListFragment;
    }

    @Override
    protected void initView() {
        ttbgmNewActivity = (TTBGMNewActivity) mActivity;
        recyclerView = mView.findViewById(R.id.recyclerView_searchBgmList);
        mAdapter = new BgmAdapter(searchBgmType);
        mAdapter.setBgmNewPresenter(bgmNewPresenter);
//        mAdapter.setEnableLoadMore(false);
        RvUtils.with(mActivity).adapter(mAdapter).into(recyclerView);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.ftag_search_bgm_list;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        searchBgmType = getArguments().getInt(SEARCH_BGM_TYPE);
        bgmNewPresenter = new BGMNewPresenterImpl(this, 15);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
//        当onViewCreated()方法执行时,表明View已经加载完毕,此时改变isViewCreated标记为true,并调用lazyLoad()方法
        isViewCreated = true;
        lazyLoad();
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

    private void lazyLoad() {
        //这里进行双重标记判断,是因为setUserVisibleHint会多次回调,并且会在onCreateView执行前回调,必须确保onCreateView加载完毕且页面可见,才加载数据
        if (isViewCreated && isUIVisible) {
            bgmNewPresenter.getBgmTabList(searchBgmType, false, false);
            //数据加载完毕,恢复标记,防止重复加载
            isViewCreated = false;
            isUIVisible = false;
        }
    }

    @Override
    protected BGMNewPresenterImpl createPresenter() {
        return bgmNewPresenter;
    }


    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
    }

    @Override
    protected void registerListener() {
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                TTBGMNewActivity ttbgmNewActivity = (TTBGMNewActivity) mActivity;
                if (ttbgmNewActivity != null) {
                    ttbgmNewActivity.adapterPause();
                    ttbgmNewActivity.moreAdapterPause();
                }
                mAdapter.itemClick(position);
            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        pauseBgm();
    }

    public void pauseBgm() {
        if (mAdapter != null) {
//            mAdapter.setPlayOver(true);
            mAdapter.pauseBgm();
        }
    }

    public void stopBgm(){
        if (mAdapter!=null){
            mAdapter.stopBgm();
        }
    }

    public void pauseStatus() {
        if (mAdapter != null) {
            mAdapter.pauseStatus();
        }
    }

    @Override
    public void onDestroyView() {
        if (mAdapter != null) mAdapter.clear(false);
        super.onDestroyView();
    }

    @Override
    public void getMusicListView(List<MusicEntity> list, boolean isMore) {
        if (null != list && !list.isEmpty()) {
            mAdapter.setNewData(list);
        } else {
            mAdapter.setNewData(null);
            mAdapter.setEmptyView(R.layout.view_empty_public, recyclerView);
            TextView tvEmpty = mAdapter.getEmptyView().findViewById(R.id.tv_emptyListBlack);
            tvEmpty.setPadding(0,0,0, ScreenUtil.dip2px(40));
            if (searchBgmType == 4) {
                tvEmpty.setText("暂无收藏～");
            }
            ttbgmNewActivity.goneLine();
            mAdapter.getEmptyView().findViewById(R.id.iv_empty_search).setVisibility(View.GONE);
        }
    }

    public void refreshCollect(boolean isLoading) {
        bgmNewPresenter.getBgmTabList(searchBgmType, false, isLoading);
    }

    @Override
    public void getMusicFavorites(MusicEntity musicEntity, int position, String opType, int searchType) {
        if (opType.equals("add")) {
            if (musicEntity != null) {
                ToastUtils.show(mActivity, "收藏成功");
                mAdapter.getData().get(position).collectId = musicEntity.collectId;
                mAdapter.notifyItemChanged(position);
//                EventBus.getDefault().post(BroadcastAction.ACTION_BGM_COLLECT);
                ttbgmNewActivity.refreshCollect(musicEntity, opType);
            } else {
                ToastUtils.show(mActivity, "收藏失败");
            }
        } else {
            if (musicEntity != null) {
                ToastUtils.show(mActivity, "取消成功");
                mAdapter.getData().get(position).collectId = null;
//                mAdapter.notifyItemChanged(position);
                mAdapter.stopBgm();
//                EventBus.getDefault().post(BroadcastAction.ACTION_BGM_COLLECT);
                ttbgmNewActivity.refreshCollect(musicEntity, opType);
            } else {
                ToastUtils.show(mActivity, "取消失败");
            }
        }
    }

    @Override
    public void getMusicReulstListView(List<MusicEntity> list, boolean isMore) {

    }

    @Override
    public void getBgmRootListView(MusicRootEntity musicRootEntity) {
    }
}
