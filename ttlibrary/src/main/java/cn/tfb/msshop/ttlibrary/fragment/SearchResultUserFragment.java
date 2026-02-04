package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;


import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.SearchReulstUserAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.ui.addressbook.TTInviteFriendsActivity;
import cn.tfb.msshop.ttlibrary.ui.addressbook.TTInviteFriendsJxqAct;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索返回结果用户tab
 * @params
 */
public class SearchResultUserFragment extends TTBaseFragment<TTSearchPresenterImpl2> implements ITTSearchView2 {

    private RecyclerView recyclerUser;
    private SmartRefreshLayout smartRefreshLayout;
    private SearchReulstUserAdapter reulstUserAdapter;
    private SearchUserResultInfo searchUserResultInfo;
    private String searchContent;
    private int voiceFlg;
    private int searchType;
    private SearchResultActivity searchResultActivity;
    private boolean isLoadData;//上次选中默认切换的时候不用懒加载

    public static Fragment newInstance(String searchContent, int voiceFlg,int searchType) {
        SearchResultUserFragment resultUserFragment = new SearchResultUserFragment();
        Bundle args = new Bundle();
        args.putString(SearchResultActivity.SEARCH_CONTENT, searchContent);
        args.putInt(SearchResultActivity.SEARCH_VOICEFLG, voiceFlg);
        args.putInt(SearchActivity2.SEARCH_TYPE, searchType);
        resultUserFragment.setArguments(args);
        return resultUserFragment;
    }


    @Override
    protected void initView() {
        searchResultActivity = (SearchResultActivity) mActivity;
        smartRefreshLayout = mView.findViewById(R.id.smartRefreshLayout_searchResult);
        recyclerUser = mView.findViewById(R.id.recyclerView_searchResult_video);
        reulstUserAdapter = new SearchReulstUserAdapter();
        reulstUserAdapter.setEnableLoadMore(true);
        reulstUserAdapter.setHeaderAndEmpty(true);
        reulstUserAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getSearchReulstList(true, false, TTSearchPresenterImpl2.userType, searchContent, voiceFlg,searchType);
            }
        }, recyclerUser);
        RvUtils.with(mActivity).adapter(reulstUserAdapter).into(recyclerUser);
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
        searchType = getArguments().getInt(SearchActivity2.SEARCH_TYPE,SearchActivity2.SEARCH_TYPE_SQUARE);
    }

    @Override
    protected void initData() {
        if (isLoadData) {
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
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getSearchReulstList(false, false, TTSearchPresenterImpl2.userType, searchContent, voiceFlg,searchType);
            }
        });
        reulstUserAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                searchUserResultInfo = reulstUserAdapter.getData().get(position);
                if (null != searchUserResultInfo) {
                    mBasePresenter.findUserInSquare(searchUserResultInfo.userId);
                }
            }
        });
    }

    @Override
    public void getSearchReulstSuccess(SearchInfo searchHotInfo, boolean isMore, String content) {
        smartRefreshLayout.finishRefresh();
        reulstUserAdapter.loadMoreEnd();
        if (null == searchHotInfo) {
            setUserEmpty();
//            if (searchHotInfo != null) {
//                searchResultActivity.searchError(searchHotInfo);
//            }
            return;
        }
        searchResultActivity.setSearchContent(searchHotInfo.getContent());
        if (!isMore) {
            if (null != searchHotInfo.getUserData()) {
                BrvahUtils.setData(reulstUserAdapter, searchHotInfo.getUserData(), isMore);
            } else {
                setUserEmpty();
            }
        } else {
            if (null != searchHotInfo.getUserData()) {
                BrvahUtils.setData(reulstUserAdapter, searchHotInfo.getUserData(), isMore);
            }
        }
    }

    private void setUserEmpty() {
        reulstUserAdapter.setNewData(null);
        reulstUserAdapter.setEmptyView(R.layout.view_empty_search, recyclerUser);
        View emptyView = reulstUserAdapter.getEmptyView();
        TextView tvStatus = emptyView.findViewById(R.id.tv_searchEmptyStatus);
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TTInviteFriendsJxqAct.gotoInviteFriendsAct(mActivity, 0);
            }
        });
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
            if (searchUserResultInfo != null) {
                TTConfig.gotoUserInfoAct(mActivity, searchUserResultInfo.getUserId(), searchUserResultInfo.setPrivacy);
            }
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
