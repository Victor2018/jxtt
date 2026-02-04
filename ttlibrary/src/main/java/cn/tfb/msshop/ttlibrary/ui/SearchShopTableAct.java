package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.widget.ToolBarView;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.SearchReulstShopAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;

/**
 * @author XiangBill
 * @date 2020-1-=7
 * @description 类目商品页面
 * @params
 */

public class SearchShopTableAct extends TTBaseActivity<TTSearchPresenterImpl2> implements ITTSearchView2 {

    private ToolBarView toolBarView;
    private RecyclerView recyclerView;
    private SmartRefreshLayout smartRefreshLayout;
    private SearchReulstShopAdapter reulstShopAdapter;
    private String searchContent;

    public static void startActForResult(Activity context, String searchContent) {
        Intent intent = new Intent(context, SearchShopTableAct.class);
        intent.putExtra(SearchResultActivity.SEARCH_CONTENT, searchContent);
        context.startActivity(intent);
    }

    @Override
    protected TTSearchPresenterImpl2 createPresenter() {
        return new TTSearchPresenterImpl2(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_search_list_shop_open;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        searchContent = getIntent().getStringExtra(SearchResultActivity.SEARCH_CONTENT);
        toolBarView = findViewById(R.id.toolBarView);
        smartRefreshLayout = findViewById(R.id.smartRefreshLayout_shopOpen);
        recyclerView = findViewById(R.id.recyclerView_searchResultShopOpen);
        reulstShopAdapter = new SearchReulstShopAdapter("");
        reulstShopAdapter.setEnableLoadMore(true);
        reulstShopAdapter.setHeaderAndEmpty(true);
        reulstShopAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getSearchReulstList(true, false, TTSearchPresenterImpl2.shopOpenType,
                        searchContent, TTSearchPresenterImpl2.contentType, SearchActivity2.SEARCH_TYPE_SQUARE);
            }
        }, recyclerView);
        RvUtils.with(mActivity).adapter(reulstShopAdapter).into(recyclerView);
    }

    @Override
    protected void initToolBar() {
        toolBarView.setTitle(searchContent);
    }

    @Override
    protected void initData() {
        smartRefreshLayout.autoRefresh();
    }

    @Override
    protected void registerListener() {
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getSearchReulstList(false, false, TTSearchPresenterImpl2.shopOpenType,
                        searchContent, TTSearchPresenterImpl2.contentType, SearchActivity2.SEARCH_TYPE_SQUARE);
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
