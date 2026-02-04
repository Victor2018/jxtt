package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.TouTiaoVideoListAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;


/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索返回结果视频 tab
 * @params
 */

public class SearchResultVideoFragment extends TTBaseFragment<TTSearchPresenterImpl2> implements ITTSearchView2 {

    private SmartRefreshLayout smartRefreshLayout;
    private RecyclerView recyclerViewVideo;
    private TouTiaoVideoListAdapter videoListAdapter;
    private String searchContent;
    private int voiceFlg;
    private int searchType;
    private SearchResultActivity searchResultActivity;
    private boolean isLoadData;//上次选中默认切换的时候不用懒加载

    public static Fragment newInstance(String searchContent, int voiceFlg,int searchType) {
        SearchResultVideoFragment resultVideoFragment = new SearchResultVideoFragment();
        Bundle args = new Bundle();
        args.putString(SearchResultActivity.SEARCH_CONTENT, searchContent);
        args.putInt(SearchResultActivity.SEARCH_VOICEFLG, voiceFlg);
        args.putInt(SearchActivity2.SEARCH_TYPE, searchType);
        resultVideoFragment.setArguments(args);
        return resultVideoFragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        searchContent = getArguments().getString(SearchResultActivity.SEARCH_CONTENT, "");
        voiceFlg = getArguments().getInt(SearchResultActivity.SEARCH_VOICEFLG, 0);
        searchType = getArguments().getInt(SearchActivity2.SEARCH_TYPE,SearchActivity2.SEARCH_TYPE_SQUARE);
    }

    @Override
    protected void initData() {
        if (isLoadData || TextUtils.isEmpty(searchContent)) {
            smartRefreshLayout.autoRefresh();
            isLoadData = false;
        }
    }

    public void refreshData() {
        isLoadData = true;
    }

    public void autoRefresh(String content) {
        if (!TextUtils.isEmpty(content)) {
            searchContent = content;
            voiceFlg = 0;
            SharePreferenceManager.getInstance().saveSearchHistory(content);
            if (videoListAdapter != null) {
                videoListAdapter.setSearchContent(content);
            }
            smartRefreshLayout.autoRefresh();
        } else {
            ToastUtils.showShort(mActivity, "搜索内容不能为空");
        }
    }

    @Override
    protected void lazyInitData() {
        super.lazyInitData();
        if (!isLoadData) {
            smartRefreshLayout.autoRefresh();
        }
    }

    @Override
    protected void initView() {
        searchResultActivity = (SearchResultActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_searchResult);
        recyclerViewVideo = mView.findViewById(R.id.recyclerView_searchResult_video);
        videoListAdapter = new TouTiaoVideoListAdapter();
        videoListAdapter.setColor(getResources().getColor(R.color.color_e4e4e4));
        videoListAdapter.setCardElevation(1);
        videoListAdapter.setSearchContent(searchContent);
        videoListAdapter.setEnableLoadMore(true);
        videoListAdapter.setHeaderAndEmpty(true);
        videoListAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getSearchReulstList(true, false, TTSearchPresenterImpl2.videoType, searchContent, voiceFlg,searchType);
            }
        }, recyclerViewVideo);
        RvUtils.with(mActivity)
                .itemDecoration(new GridSpacingItemDecoration(2, getResources().getDimensionPixelSize(R.dimen.tt_dp2),
                        getResources().getDimensionPixelSize(R.dimen.tt_dp10), true))
                .gridLayout(2).adapter(videoListAdapter)
                .into(recyclerViewVideo);
//        PlayVideoEvent.getInstance().addListener(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_search_list_result_all;
    }

    @Override
    protected TTSearchPresenterImpl2 createPresenter() {
        return new TTSearchPresenterImpl2(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void registerListener() {
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getSearchReulstList(false, false, TTSearchPresenterImpl2.videoType, searchContent, voiceFlg,searchType);
            }
        });
        videoListAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_VIDEO);
                TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_SEARCH_RESLUT_VIDEO, mBasePresenter.getPageNo(),
                        videoListAdapter.getData(), position, searchContent);
            }
        });
    }

    @Override
    public void getSearchReulstSuccess(SearchInfo searchReusltInfo, boolean isMore, String content) {
        smartRefreshLayout.finishRefresh();
        videoListAdapter.loadMoreEnd();
        if (null == searchReusltInfo) {
            videoListAdapter.setNewData(null);
            videoListAdapter.setEmptyView(R.layout.view_empty_search, recyclerViewVideo);
            return;
        }
        String searchContent =  voiceFlg == TTSearchPresenterImpl2.voiceType ? searchReusltInfo.getContent() : this.searchContent;
        searchResultActivity.setSearchContent(searchContent);
        videoListAdapter.setSearchContent(searchContent);
        if (!isMore) {
            if (null != searchReusltInfo.getVideoData() && null != searchReusltInfo.getVideoData().getData()) {
                BrvahUtils.setData(videoListAdapter, searchReusltInfo.getVideoData().getData(), isMore);
            } else {
                videoListAdapter.setNewData(null);
                videoListAdapter.setEmptyView(R.layout.view_empty_search, recyclerViewVideo);
            }
        } else {
            if (null != searchReusltInfo.getVideoData().getData()) {
                BrvahUtils.setData(videoListAdapter, searchReusltInfo.getVideoData().getData(), isMore);
            }
        }
    }

    @Override
    public void getSearchSuccess(SearchInfo searchInfos, boolean isMore) {

    }

    @Override
    public void getSearchHotSuccess(ListEntity<SearchHotInfo> searchHotInfos, boolean isMore) {

    }

    @Override
    public void getFindUserInSquareSuccess(List<SearchUserResultInfo> userResultInfo) {

    }

    @Override
    public void getProductListSuccess(List<ProductInfo> list, boolean isMore) {

    }

    @Override
    public void getShopTypeDescSuccess(SearchShopOpenInfo searchShopOpenInfo, boolean isMore) {

    }
}
