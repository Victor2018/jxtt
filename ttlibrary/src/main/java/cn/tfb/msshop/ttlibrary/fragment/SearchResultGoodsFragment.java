package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.SearchGoodsAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索返回结果商品tab
 * @params
 */
public class SearchResultGoodsFragment extends TTBaseFragment<TTSearchPresenterImpl2> implements ITTSearchView2, View.OnClickListener {

    private RecyclerView recyclerGoods;
    private SmartRefreshLayout smartRefreshLayout;
    private SearchGoodsAdapter reulstGoodsAdapter;
    private String searchContent;
    private TextView tvGoodsTable;
    private int searchType;
    private int voiceFlg;
    private SearchResultActivity searchResultActivity;
    private boolean isLoadData;//上次选中默认切换的时候不用懒加载,不设置会导致tab选中但是没有加载数据

    public static Fragment newInstance(String searchContent, int voiceFlg, int searchType) {
        SearchResultGoodsFragment resultUserFragment = new SearchResultGoodsFragment();
        Bundle args = new Bundle();
        args.putString(SearchResultActivity.SEARCH_CONTENT, searchContent);
        args.putInt(SearchResultActivity.SEARCH_VOICEFLG, voiceFlg);
        args.putInt(SearchActivity2.SEARCH_TYPE, searchType);
        resultUserFragment.setArguments(args);
        return resultUserFragment;
    }

    public void setGoodsTable(String tableContent) {
        tvGoodsTable.setVisibility(View.VISIBLE);
        int startIndex = tableContent.indexOf("“");
        int endIndex = tableContent.indexOf("”") + 1;
        SpannableString spannableString = new SpannableString(tableContent);
        ForegroundColorSpan colorSpan = new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_f26624));
        spannableString.setSpan(colorSpan, startIndex, endIndex, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        tvGoodsTable.setText(spannableString);
    }

    @Override
    protected void initView() {
        searchResultActivity = (SearchResultActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_searchResult);
        recyclerGoods = mView.findViewById(R.id.recyclerView_searchResult_video);
        tvGoodsTable = mView.findViewById(R.id.tv_goodsTable);
        reulstGoodsAdapter = new SearchGoodsAdapter(voiceFlg == SearchResultActivity.VOICE_FLG_GOODS_MORE ?
                SearchResultActivity.GOODS_TYPE_ICON_GONE : SearchResultActivity.GOODS_TYPE_ICON_SHOW, searchContent);
        reulstGoodsAdapter.setEnableLoadMore(true);
        reulstGoodsAdapter.setHeaderAndEmpty(true);
        reulstGoodsAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                if (voiceFlg == SearchResultActivity.VOICE_FLG_GOODS_MORE) {
                    mBasePresenter.getHotProductList(true, true);
                } else {
                    mBasePresenter.getSearchReulstList(true, false, TTSearchPresenterImpl2.searchGoods, searchContent, voiceFlg, searchType);
                }
            }
        }, recyclerGoods);
        RvUtils.with(mActivity).adapter(reulstGoodsAdapter).into(recyclerGoods);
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

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        searchContent = getArguments().getString(SearchResultActivity.SEARCH_CONTENT);
        voiceFlg = getArguments().getInt(SearchResultActivity.SEARCH_VOICEFLG, 0);
        searchType = getArguments().getInt(SearchActivity2.SEARCH_TYPE, SearchActivity2.SEARCH_TYPE_SQUARE);
    }

    @Override
    protected void initData() {
        if (isLoadData || TextUtils.isEmpty(searchContent)) {
            smartRefreshLayout.autoRefresh();
            isLoadData = false;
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
        tvGoodsTable.setOnClickListener(this);
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                if (voiceFlg == SearchResultActivity.VOICE_FLG_GOODS_MORE) {
                    mBasePresenter.getHotProductList(false, true);
                } else {
                    mBasePresenter.getSearchReulstList(false, false, TTSearchPresenterImpl2.searchGoods, searchContent, voiceFlg, searchType);
                }
            }
        });
        reulstGoodsAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                ProductInfo info = reulstGoodsAdapter.getData().get(position);
                TTConfig.openProductDetailPage(mContext, info.mprodId, info.productId, null);
            }
        });
    }

    private List<SearchInfo.CategoryInfo> categoryInfos;//三级类目

    @Override
    public void getSearchReulstSuccess(SearchInfo searchHotInfo, boolean isMore, String content) {
        smartRefreshLayout.finishRefresh();
        reulstGoodsAdapter.loadMoreEnd();
        if (null == searchHotInfo) {
            setUserEmpty();
            return;
        }
        String searchContent =  voiceFlg == TTSearchPresenterImpl2.voiceType ? searchHotInfo.getContent() : this.searchContent;
        searchResultActivity.setSearchContent(searchContent);
        reulstGoodsAdapter.setSearchContent(searchContent);
        categoryInfos = searchHotInfo.getCategoryInfos();
        if (voiceFlg != SearchResultActivity.VOICE_FLG_GOODS_MORE && categoryInfos!=null && !categoryInfos.isEmpty()) {
            setGoodsTable("查看“" + searchContent + "”类目下的商品  〉");
        }
        if (!isMore) {
            if (null != searchHotInfo.getProducts()) {
                BrvahUtils.setData(reulstGoodsAdapter, searchHotInfo.getProducts(), isMore);
            } else {
                setUserEmpty();
            }
        } else {
            if (null != searchHotInfo.getUserData()) {
                BrvahUtils.setData(reulstGoodsAdapter, searchHotInfo.getProducts(), isMore);
            }
        }
    }

    private void setUserEmpty() {
        reulstGoodsAdapter.setNewData(null);
        reulstGoodsAdapter.setEmptyView(R.layout.view_empty_search, recyclerGoods);
    }

    @Override
    public void getFindUserInSquareSuccess(List<SearchUserResultInfo> userResultInfos) {
    }

    @Override
    public void getProductListSuccess(List<ProductInfo> list, boolean isMore) {
        smartRefreshLayout.finishRefresh();
        reulstGoodsAdapter.loadMoreEnd();
        if (!isMore) {
            if (list != null) {
                reulstGoodsAdapter.setNewData(list);
            } else {
                reulstGoodsAdapter.setNewData(null);
                reulstGoodsAdapter.setEmptyView(R.layout.view_empty_public, recyclerGoods);
            }
        } else {
            if (null != list) {
                BrvahUtils.setData(reulstGoodsAdapter, list, isMore);
            }
        }
    }

    @Override
    public void getShopTypeDescSuccess(SearchShopOpenInfo searchShopOpenInfo, boolean isMore) {

    }

    @Override
    public void getSearchHotSuccess(ListEntity<SearchHotInfo> searchHotInfos, boolean isMore) {

    }

    @Override
    public void getSearchSuccess(SearchInfo searchInfos, boolean isMore) {

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_goodsTable) {
            if (categoryInfos != null && !categoryInfos.isEmpty()) {
                TTConfig.openProductTable(searchResultActivity, categoryInfos.get(0).categoryid);
            }
        }
    }
}
