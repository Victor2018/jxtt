package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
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
import cn.tfb.msshop.ttlibrary.adapter.SearchReulstShopAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchShopTableAct;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索返回结果门店tab
 * @params
 */
public class SearchResultShopFragment extends TTBaseFragment<TTSearchPresenterImpl2> implements ITTSearchView2, View.OnClickListener {

    private RecyclerView recyclerView;
    private SmartRefreshLayout smartRefreshLayout;
    private SearchReulstShopAdapter reulstShopAdapter;
    private String searchContent;
    private int voiceFlg;
    private int searchType;
    private TextView tvTable;
    private SearchResultActivity searchResultActivity;
    private boolean isLoadData;//上次选中默认切换的时候不用懒加载

    public static Fragment newInstance(String searchContent, int voiceFlg, int searchType) {
        SearchResultShopFragment resultTopicFragment = new SearchResultShopFragment();
        Bundle args = new Bundle();
        args.putString(SearchResultActivity.SEARCH_CONTENT, searchContent);
        args.putInt(SearchResultActivity.SEARCH_VOICEFLG, voiceFlg);
        args.putInt(SearchActivity2.SEARCH_TYPE, searchType);
        resultTopicFragment.setArguments(args);
        return resultTopicFragment;
    }


    @Override
    protected void initView() {
        tvTable = mView.findViewById(R.id.tv_goodsTable);
        searchResultActivity = (SearchResultActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_searchResult);
        recyclerView = mView.findViewById(R.id.recyclerView_searchResult_video);
        reulstShopAdapter = new SearchReulstShopAdapter(searchContent);
        reulstShopAdapter.setEnableLoadMore(true);
        reulstShopAdapter.setHeaderAndEmpty(true);
        reulstShopAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getSearchReulstList(true, false, TTSearchPresenterImpl2.shopType, searchContent, voiceFlg, searchType);
            }
        }, recyclerView);
        RvUtils.with(mActivity).adapter(reulstShopAdapter).into(recyclerView);
    }

    public void setGoodsTable(String tableContent) {
        tvTable.setVisibility(View.VISIBLE);
        int startIndex = tableContent.indexOf("“");
        int endIndex = tableContent.indexOf("”") + 1;
        SpannableString spannableString = new SpannableString(tableContent);
        ForegroundColorSpan colorSpan = new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_f26624));
        spannableString.setSpan(colorSpan, startIndex, endIndex, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        tvTable.setText(spannableString);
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
        searchType = getArguments().getInt(SearchActivity2.SEARCH_TYPE, SearchActivity2.SEARCH_TYPE_SQUARE);
    }

    @Override
    protected void initData() {
        if (isLoadData) {
            smartRefreshLayout.autoRefresh();
            isLoadData = false;
        }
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
            if (reulstShopAdapter != null) {
                reulstShopAdapter.setContent(content);
            }
            smartRefreshLayout.autoRefresh();
        } else {
            ToastUtils.showShort(mActivity, "搜索内容不能为空");
        }
    }

    @Override
    protected void registerListener() {
        tvTable.setOnClickListener(this);
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.matchShopBusinessTypeDesc(false, searchContent, voiceFlg);
                mBasePresenter.getSearchReulstList(false, false, TTSearchPresenterImpl2.shopType, searchContent, voiceFlg, searchType);
            }
        });
        reulstShopAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                ShopDetailData shopDetailData = reulstShopAdapter.getData().get(position);
                if (null != shopDetailData && shopDetailData.canInSquareFlg == 1) {
                    TTVideoActUtils.exitAll();
                    Intent intent = new Intent(BroadcastAction.ACTION_SQUARE_SHOP_SUCCESS);
                    intent.putExtra(SearchActivity2.SHOP_RESULT_INFO, shopDetailData);
                    mActivity.sendBroadcast(intent);
                }
            }
        });
    }

    @Override
    public void getSearchReulstSuccess(SearchInfo searchReusltInfo, boolean isMore, String content) {
        smartRefreshLayout.finishRefresh();
        reulstShopAdapter.loadMoreEnd();
        if (null == searchReusltInfo) {
            reulstShopAdapter.setNewData(null);
            reulstShopAdapter.setEmptyView(R.layout.view_empty_search, recyclerView);
            return;
        }
        String searchContent = voiceFlg == TTSearchPresenterImpl2.voiceType ? searchReusltInfo.getContent() : this.searchContent;
        searchResultActivity.setSearchContent(searchContent);
        reulstShopAdapter.setContent(searchContent);
        if (!isMore) {
            if (null != searchReusltInfo.getShopData()) {
                BrvahUtils.setData(reulstShopAdapter, searchReusltInfo.getShopData(), isMore);
            } else {
                reulstShopAdapter.setNewData(null);
                reulstShopAdapter.setEmptyView(R.layout.view_empty_search, recyclerView);
            }
        } else {
            if (null != searchReusltInfo.getShopData()) {
                BrvahUtils.setData(reulstShopAdapter, searchReusltInfo.getShopData(), isMore);
            }
        }
    }

    @Override
    public void getShopTypeDescSuccess(SearchShopOpenInfo searchShopOpenInfo, boolean isMore) {
        if (searchShopOpenInfo != null) {
            if (searchShopOpenInfo.matched && !TextUtils.isEmpty(searchShopOpenInfo.matchedWord)) {
                setGoodsTable("查看“" + searchShopOpenInfo.matchedWord + "”类目下的商品  〉");
            }else{
                tvTable.setVisibility(View.GONE);
            }
        }else{
            tvTable.setVisibility(View.GONE);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_goodsTable) {
            SearchShopTableAct.startActForResult(mActivity, searchContent);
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
}
