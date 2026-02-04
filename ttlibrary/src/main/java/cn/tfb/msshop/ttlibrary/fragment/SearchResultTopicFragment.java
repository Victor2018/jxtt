package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;


import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.SearchReulstTopicAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchReusltInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.ITTSearchPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.ui.TTTopicListActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索返回结果用户tab
 * @params
 */
public class SearchResultTopicFragment extends TTBaseFragment<TTSearchPresenterImpl2> implements ITTSearchView2 {

    private RecyclerView recyclerView;
    private SmartRefreshLayout smartRefreshLayout;
    private SearchReulstTopicAdapter reulstTopicAdapter;
    private String searchContent;
    private int voiceFlg;
    private int searchType;
    private SearchResultActivity searchResultActivity;
    private boolean isLoadData;//上次选中默认切换的时候不用懒加载

    public static Fragment newInstance(String searchContent, int voiceFlg,int searchType) {
        SearchResultTopicFragment resultTopicFragment = new SearchResultTopicFragment();
        Bundle args = new Bundle();
        args.putString(SearchResultActivity.SEARCH_CONTENT, searchContent);
        args.putInt(SearchResultActivity.SEARCH_VOICEFLG, voiceFlg);
        args.putInt(SearchActivity2.SEARCH_TYPE, searchType);
        resultTopicFragment.setArguments(args);
        return resultTopicFragment;
    }


    @Override
    protected void initView() {
        searchResultActivity = (SearchResultActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_searchResult);
        recyclerView = mView.findViewById(R.id.recyclerView_searchResult_video);
        reulstTopicAdapter = new SearchReulstTopicAdapter(searchContent);
        reulstTopicAdapter.setEnableLoadMore(true);
        reulstTopicAdapter.setHeaderAndEmpty(true);
        reulstTopicAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getSearchReulstList(true, false, TTSearchPresenterImpl2.searchTopic, searchContent, voiceFlg,searchType);
            }
        }, recyclerView);
        RvUtils.with(mActivity).adapter(reulstTopicAdapter).into(recyclerView);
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
    protected void initToolBar() {

    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        searchContent = getArguments().getString(SearchResultActivity.SEARCH_CONTENT);
        voiceFlg = getArguments().getInt(SearchResultActivity.SEARCH_VOICEFLG, 0);
        searchType = getArguments().getInt(SearchActivity2.SEARCH_TYPE,SearchActivity2.SEARCH_TYPE_SQUARE);
    }

    @Override
    protected void initData() {
        if (isLoadData) {
            smartRefreshLayout.autoRefresh();
            isLoadData = false;
        }
    }

    public void refreshData() {
        isLoadData = true;
    }

    @Override
    protected void lazyInitData() {
        super.lazyInitData();
        if (!isLoadData) {
            smartRefreshLayout.autoRefresh();
        }
    }

    public void autoRefresh(String content) {
        if (!TextUtils.isEmpty(content)) {
            searchContent = content;
            voiceFlg = 0;
            SharePreferenceManager.getInstance().saveSearchHistory(content);
            smartRefreshLayout.autoRefresh();
        } else {
            ToastUtils.showShort(mActivity, "搜索内容不能为空");
        }
    }

    @Override
    protected void registerListener() {
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getSearchReulstList(false, false, TTSearchPresenterImpl2.searchTopic, searchContent, voiceFlg,searchType);
            }
        });
        reulstTopicAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_TOPIC);
                TTTopicListActivity.start(mActivity, reulstTopicAdapter.getItem(position).getTopicId());
            }
        });
    }

    @Override
    public void getSearchSuccess(SearchInfo searchInfos, boolean isMore) {

    }

    private void setEmpty(){
        reulstTopicAdapter.setNewData(null);
        reulstTopicAdapter.setEmptyView(R.layout.view_empty_search, recyclerView);
    }
    @Override
    public void getSearchReulstSuccess(SearchInfo searchHotInfo, boolean isMore, String content) {
        smartRefreshLayout.finishRefresh();
        reulstTopicAdapter.loadMoreEnd();
        if (null == searchHotInfo) {
            setEmpty();
            return;
        }
        String searchContent =  voiceFlg == TTSearchPresenterImpl2.voiceType ? searchHotInfo.getContent() : this.searchContent;
        searchResultActivity.setSearchContent(searchContent);
        reulstTopicAdapter.setContent(searchContent);
        if (!isMore) {
            if (null != searchHotInfo.getTopicDataList()) {
                BrvahUtils.setData(reulstTopicAdapter, searchHotInfo.getTopicDataList(), isMore);
            } else {
                setEmpty();
            }
        } else {
            if (null != searchHotInfo.getTopicDataList()) {
                BrvahUtils.setData(reulstTopicAdapter, searchHotInfo.getTopicDataList(), isMore);
            }
        }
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
