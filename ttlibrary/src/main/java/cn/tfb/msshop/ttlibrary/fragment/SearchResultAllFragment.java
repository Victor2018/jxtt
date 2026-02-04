package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.SearchGoodsAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchReulstShopAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchReulstTopicAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchShopAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchUserAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TouTiaoVideoListAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.ui.TTTopicListActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;


/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索返回结果综合 tab
 * @params
 */

public class SearchResultAllFragment extends BaseFragment<TTSearchPresenterImpl2> implements ITTSearchView2, View.OnClickListener {

    private SmartRefreshLayout smartRefreshLayout;
    private RecyclerView recyclerViewVideo;
    private RecyclerView recyclerTopic;
    private RecyclerView recyclerUser;
    private RecyclerView recyclerShop;
    private RecyclerView recyclerGoods;
    private View searchHeadView;
    private TextView tvTopicMore;
    private TextView tvVideoMore;
    private TextView tvShopMore;
    private TextView tvUserMore;
    private TextView tvGoodsMore;
    private LinearLayout llUser;
    private LinearLayout llShop;
    private LinearLayout llVideo;
    private LinearLayout llTopic;
    private LinearLayout llGoods;
    private TouTiaoVideoListAdapter videoListAdapter;
    private SearchUserAdapter searchUserAdapter;//用户
    private SearchReulstShopAdapter searchShopAdapter;//門店
    private SearchGoodsAdapter searchGoodsAdapter;//商品
    private SearchReulstTopicAdapter searchTopicAdapter;//話題
    private String searchContent;
    private SearchUserResultInfo searchUserResultInfo;
    private int voiceFlg;
    private SearchResultActivity searchResultActivity;
    private int searchType;

    public static Fragment newInstance(String searchContent, int voiceFlg, int searchType) {
        SearchResultAllFragment resultAllFragment = new SearchResultAllFragment();
        Bundle args = new Bundle();
        args.putString(SearchResultActivity.SEARCH_CONTENT, searchContent);
        args.putInt(SearchResultActivity.SEARCH_VOICEFLG, voiceFlg);
        args.putInt(SearchActivity2.SEARCH_TYPE, searchType);
        resultAllFragment.setArguments(args);
        return resultAllFragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        searchContent = getArguments().getString(SearchResultActivity.SEARCH_CONTENT);
        voiceFlg = getArguments().getInt(SearchResultActivity.SEARCH_VOICEFLG);
        searchType = getArguments().getInt(SearchActivity2.SEARCH_TYPE,SearchActivity2.SEARCH_TYPE_SQUARE);
    }

    @Override
    protected void initView() {
        //头部布局
        searchResultActivity = (SearchResultActivity) mActivity;
        searchHeadView = View.inflate(mActivity, R.layout.activity_search_list_result_all_head, null);
        llUser = searchHeadView.findViewById(R.id.ll_searchResult_user);
        llShop = searchHeadView.findViewById(R.id.ll_searchResult_shop);
        llTopic = searchHeadView.findViewById(R.id.ll_searchResult_topic);
        llGoods = searchHeadView.findViewById(R.id.ll_searchResultGoods);
        llVideo = searchHeadView.findViewById(R.id.ll_searchResult_video);
        tvTopicMore = searchHeadView.findViewById(R.id.tv_searchResult_topicMore);
        tvVideoMore = searchHeadView.findViewById(R.id.tv_searchResult_videoMore);
        tvUserMore = searchHeadView.findViewById(R.id.tv_searchResult_userMore);
        tvShopMore = searchHeadView.findViewById(R.id.tv_searchResult_shopMore);
        tvGoodsMore = searchHeadView.findViewById(R.id.tv_searchResultGoodsMore);
        recyclerTopic = searchHeadView.findViewById(R.id.recycler_searchResult_topic);
        recyclerUser = searchHeadView.findViewById(R.id.recycler_searchResult_user);
        recyclerShop = searchHeadView.findViewById(R.id.recycler_searchResult_shop);
        recyclerGoods = searchHeadView.findViewById(R.id.recycler_searchResult_goods);
        //主布局
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_searchResult);
        recyclerViewVideo = mView.findViewById(R.id.recyclerView_searchResult_video);

        videoListAdapter = new TouTiaoVideoListAdapter();
        videoListAdapter.setSearchContent(searchContent);
        videoListAdapter.setEnableLoadMore(true);
        videoListAdapter.setHeaderAndEmpty(true);
        videoListAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getSearchReulstList(true, false, TTSearchPresenterImpl2.allType, searchContent, voiceFlg,searchType);
            }
        }, recyclerViewVideo);
        RvUtils.with(mActivity).gridLayout(2)
                .itemDecoration(new GridSpacingItemDecoration(2,
                        getResources().getDimensionPixelSize(R.dimen.tt_dp10), true, 1))
                .adapter(videoListAdapter).into(recyclerViewVideo);
        if (searchType == SearchActivity2.SEARCH_TYPE_SQUARE) {
            searchUserAdapter = new SearchUserAdapter();
            RvUtils.with(mActivity).gridLayout(4).adapter(searchUserAdapter).into(recyclerUser);
            searchShopAdapter = new SearchReulstShopAdapter(searchContent);
            RvUtils.with(mActivity).adapter(searchShopAdapter).into(recyclerShop);
            searchGoodsAdapter = new SearchGoodsAdapter(SearchResultActivity.GOODS_TYPE_ICON_GONE,searchContent);
            RvUtils.with(mActivity).adapter(searchGoodsAdapter).into(recyclerGoods);
        } else {
            searchTopicAdapter = new SearchReulstTopicAdapter(searchContent);
            RvUtils.with(mActivity).adapter(searchTopicAdapter).into(recyclerTopic);
        }
        videoListAdapter.addHeaderView(searchHeadView);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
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
    protected void initData() {
        smartRefreshLayout.autoRefresh();
    }

    public void autoRefresh(String content) {
        if (!TextUtils.isEmpty(content)) {
            searchContent = content;
            voiceFlg = 0;
            SharePreferenceManager.getInstance().saveSearchHistory(content);
            if (videoListAdapter != null) {
                videoListAdapter.setSearchContent(content);
            }
            if (searchShopAdapter != null) {
                searchShopAdapter.setContent(content);
            }
            smartRefreshLayout.autoRefresh();
        } else {
            ToastUtils.showShort(mActivity, "搜索内容不能为空");
        }
    }

    @Override
    protected void registerListener() {
        tvUserMore.setOnClickListener(this);
        tvShopMore.setOnClickListener(this);
        tvGoodsMore.setOnClickListener(this);
        tvTopicMore.setOnClickListener(this);
        tvVideoMore.setOnClickListener(this);
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getSearchReulstList(false, true, TTSearchPresenterImpl2.allType, searchContent, voiceFlg,searchType);
            }
        });
        if(searchType == SearchActivity2.SEARCH_TYPE_TOUTIAO){
            searchTopicAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    PointPathListManage.setClickName(PointConstant.SearchVideoPage.CLICK_TOPIC);
                    TTTopicListActivity.start(mActivity, searchTopicAdapter.getData().get(position).getTopicId());
                }
            });
            videoListAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_VIDEO);
                    TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_SEARCH_RESLUT_ALL, mBasePresenter.getPageNo(),
                            videoListAdapter.getData(), position, searchContent);
                }
            });
        }else{
            searchUserAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    searchUserResultInfo = searchUserAdapter.getData().get(position);
                    if (null != searchUserResultInfo) {
                        mBasePresenter.findUserInSquare(searchUserResultInfo.userId);
                    }
                }
            });
            searchShopAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    ShopDetailData shopDetailData = searchShopAdapter.getData().get(position);
                    if (null != shopDetailData && shopDetailData.canInSquareFlg == 1) {
                        Intent intent = new Intent(BroadcastAction.ACTION_SQUARE_SHOP_SUCCESS);
                        intent.putExtra(SearchActivity2.SHOP_RESULT_INFO, shopDetailData);
                        mActivity.sendBroadcast(intent);
                        TTVideoActUtils.exitAll();
                    }
                }
            });
            searchGoodsAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    ProductInfo info = searchGoodsAdapter.getData().get(position);
                    TTConfig.openProductDetailPage(mContext, info.mprodId, info.productId, null);
                }
            });
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_searchResult_userMore) {
            PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_MORE_USER);
            searchResultActivity.selectTab(1);
        } else if (id == R.id.tv_searchResult_shopMore) {
            searchResultActivity.selectTab(2);
        } else if (id == R.id.tv_searchResultGoodsMore) {
            searchResultActivity.selectTab(3);
        } else if (id == R.id.tv_searchResult_topicMore) {
            PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_MORE_TOPIC);
            searchResultActivity.selectTab(1);
        } else if (id == R.id.tv_searchResult_videoMore) {
            PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_MORE_VIDEO);
            searchResultActivity.selectTab(2);
        }
    }

    private void setEmpty(LinearLayout... linearLayout) {
        for (LinearLayout layout : linearLayout) {
            layout.setVisibility(View.GONE);
        }
        videoListAdapter.setNewData(null);
        videoListAdapter.setEmptyView(R.layout.view_empty_search, recyclerViewVideo);
    }

    @Override
    public void getSearchReulstSuccess(SearchInfo searchReusltInfo, boolean isMore, String content) {
        smartRefreshLayout.finishRefresh();
        if (null == searchReusltInfo) {
            setEmpty(llTopic, llVideo, llUser, llShop, llGoods);
            return;
        }
        try {
            String searchContent =  voiceFlg == TTSearchPresenterImpl2.voiceType ? searchReusltInfo.getContent() : this.searchContent;
            if (!isMore) {
                if (searchType == SearchActivity2.SEARCH_TYPE_SQUARE) {
                    if (null == searchReusltInfo.getUserData() && null == searchReusltInfo.getShopData() && null == searchReusltInfo.getProducts() ) {
                        setEmpty(llUser, llShop, llGoods);
                    } else {
                        if (null == searchReusltInfo.getUserData()) {
                            llUser.setVisibility(View.GONE);
                        } else {
                            llUser.setVisibility(View.VISIBLE);
                            searchUserAdapter.setNewData(searchReusltInfo.getUserData());
                        }
                        if (null == searchReusltInfo.getShopData()) {
                            llShop.setVisibility(View.GONE);
                        } else {
                            llShop.setVisibility(View.VISIBLE);
                            searchShopAdapter.setNewData(searchReusltInfo.getShopData());
                        }
                        if (null == searchReusltInfo.getProducts()) {
                            llGoods.setVisibility(View.GONE);
                        } else {
                            llGoods.setVisibility(View.VISIBLE);
                            searchGoodsAdapter.setNewData(searchReusltInfo.getProducts());
                        }
                    }
                    searchShopAdapter.setContent(searchContent);
                    searchGoodsAdapter.setSearchContent(searchContent);
                } else {
                    if ((null == searchReusltInfo.getVideoData() || null == searchReusltInfo.getVideoData().getData())
                            && null == searchReusltInfo.getTopicDataList()) {
                        setEmpty(llTopic, llVideo);
                    } else {
                        if (null == searchReusltInfo.getTopicDataList()) {
                            llTopic.setVisibility(View.GONE);
                        } else {
                            llTopic.setVisibility(View.VISIBLE);
                            searchTopicAdapter.setNewData(searchReusltInfo.getTopicDataList());
                        }
                        if (null == searchReusltInfo.getVideoData() || null == searchReusltInfo.getVideoData().getData()) {
                            llVideo.setVisibility(View.GONE);
                            videoListAdapter.setNewData(null);
                        } else {
                            llVideo.setVisibility(View.VISIBLE);
                            BrvahUtils.setData(videoListAdapter, searchReusltInfo.getVideoData().getData(), isMore);
                        }
                    }
                    searchTopicAdapter.setContent(searchContent);
                    videoListAdapter.setSearchContent(searchContent);
                }
            } else {
                if (searchReusltInfo.getVideoData() != null) {
                    BrvahUtils.setData(videoListAdapter, searchReusltInfo.getVideoData().getData(), isMore);
                }
                videoListAdapter.loadMoreEnd();
            }
            searchResultActivity.setSearchContent(searchContent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void getFindUserInSquareSuccess(List<SearchUserResultInfo> userResultInfos) {
        if (userResultInfos != null && !userResultInfos.isEmpty()) {
            if (userResultInfos.get(0).setPrivacy == 0) {
                TTVideoActUtils.exitAll();
                Intent intent = new Intent(BroadcastAction.ACTION_SQUARE_USER_SUCCESS);
                intent.putExtra(SearchActivity2.USER_RESULT_INFOS, new ArrayList<>(userResultInfos));
                mActivity.sendBroadcast(intent);
            } else {
                ToastUtils.show(mActivity, R.string.user_turned_on_privacy_settings);
            }
        } else {
            TTConfig.gotoUserInfoAct(mActivity, searchUserResultInfo.getUserId(), searchUserResultInfo.setPrivacy);
        }
    }

    @Override
    public void getProductListSuccess(List<ProductInfo> list, boolean isMore) {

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
}
