package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.constraint.ConstraintLayout;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.ActivityUtil;
import com.mvp.base.util.SoftInputUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.tencent.cos.xml.utils.StringUtils;


import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.presenter.ITTTopicPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTTopicPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.EdUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.view.ITTTopicView;

/**
 * @author XiangBill
 * @date 2019-3-13
 * @description 话题搜索编辑页
 * @params
 */

public class TTSearchTopicActivity extends BaseActivity<ITTTopicPresenter> implements ITTTopicView, View.OnClickListener {

    private RecyclerView recyclerView;
    private SmartRefreshLayout refreshLayout;
    private TextView tvNoTopic;
    private TextView tvCancel;
    private EditText etSearchTopic;
    private ImageView ivClear;
    private ImageView ivClose;
    private SearchTopicAdapter searchTopicAdapter;
    private ConstraintLayout constraintLayoutRoot;
    private InputMethodManager imm;
    private boolean isAddTopic;//是否要添加主题到服务器
    public static final String IS_ADD_TAG = "isAddTag";//是否要添加主题到服务器 key

    @Override
    protected ITTTopicPresenter createPresenter() {
        return new TTTopicPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_search_topic;
    }

    @Override
    protected void initView() {
        recyclerView = findViewById(R.id.recyclerView_searchTopic);
        refreshLayout = findViewById(R.id.refreshLayout_searchTopic);
        tvNoTopic = findViewById(R.id.tv_searchTopic_noTopic);
        etSearchTopic = findViewById(R.id.et_searchTopic);
        tvCancel = findViewById(R.id.tv_searchTopic_cancel);
        ivClear = findViewById(R.id.iv_searchTopic_clear);
        ivClose = findViewById(R.id.iv_searchTopic_close);
        constraintLayoutRoot = findViewById(R.id.constraintLayout_searchTopic);
//        StatusBarUtil.setTranslucentForImageViewInFragment(this, constraintLayoutRoot);
        imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        searchTopicAdapter = new SearchTopicAdapter();
        searchTopicAdapter.setEnableLoadMore(true);
        searchTopicAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.searchTopicList(true, searchTopicAdapter.getFilterStr());
            }
        }, recyclerView);
        EdUtils.setDisableEmoji(etSearchTopic);
        RvUtils.with(this).adapter(searchTopicAdapter).into(recyclerView);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.searchTopicList(false, "");
        PromptHelper.showLoadingDialog(this, "玩命加载中...");
    }

    @Override
    protected void registerListener() {
        tvCancel.setOnClickListener(this);
        ivClose.setOnClickListener(this);
        ivClear.setOnClickListener(this);
        tvNoTopic.setOnClickListener(this);
        etSearchTopic.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    imm.hideSoftInputFromWindow(etSearchTopic.getWindowToken(), 0);
                    return true;
                }
                return false;
            }
        });
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.searchTopicList(false, searchTopicAdapter.getFilterStr());
            }
        });
        setEditTextInput();
        searchTopicAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                TopicInfo topicInfo = searchTopicAdapter.getData().get(position);
                if (null == topicInfo) {
                    toast("数据有误");
                } else {
                    Intent intent = new Intent();
                    intent.putExtra(TTPublishActivity.SearchTopicResultKey, topicInfo);
                    intent.putExtra(IS_ADD_TAG, topicInfo.getTopicId() == 0);
                    setResult(TTPublishActivity.SearchTopicResultCode, intent);
                    finish();
                }
            }
        });
    }

    private void setEditTextInput() {
        etSearchTopic.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                searchTopicAdapter.setNewData(new ArrayList<TopicInfo>());
                String enterStr = s.toString();
                if (!StringUtils.isEmpty(enterStr)) {
                    ivClear.setVisibility(View.VISIBLE);
                } else {
                    ivClear.setVisibility(View.GONE);
                }
                searchTopicAdapter.enterFilter(enterStr);
                mBasePresenter.searchTopicList(false, enterStr);
            }
        });
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.tv_searchTopic_cancel) {
            SoftInputUtil.hideSoftInput(this);
            ActivityUtil.stopActivity(this);
        } else if (viewId == R.id.iv_searchTopic_close) {
            ActivityUtil.stopActivity(this);
        } else if (viewId == R.id.tv_searchTopic_noTopic) {
            Intent intent = new Intent();
            intent.putExtra(TTPublishActivity.SearchTopicResultKey, new TopicInfo(""));
            setResult(TTPublishActivity.SearchTopicResultCode, intent);
            finish();
        } else if (viewId == R.id.iv_searchTopic_clear) {
            ivClear.setVisibility(View.GONE);
            etSearchTopic.setText("");
        }
    }


    @Override
    public void setSearchTopicListView(List<TopicInfo> topicInfos, boolean isMore, boolean isLoadSuccess) {
        PromptHelper.dismissLoadingDialog();
        refreshLayout.finishRefresh();
        if (topicInfos == null || topicInfos.isEmpty()) {
            if (isMore) {
                searchTopicAdapter.loadMoreEnd();
            } else {
                if (!StringUtils.isEmpty(searchTopicAdapter.getFilterStr())) {
                    List<TopicInfo> searchEmptyList = new ArrayList<>();
                    searchEmptyList.add(new TopicInfo(searchTopicAdapter.getFilterStr()));
                    BrvahUtils.setData(searchTopicAdapter, searchEmptyList, isMore);
                } else {
                    searchTopicAdapter.setEmptyView(R.layout.view_empty_list_white, recyclerView);
                }
            }
        } else {
            if (!StringUtils.isEmpty(searchTopicAdapter.getFilterStr())) {
                boolean isExistTopic = false;
                for (int i = 0; i < topicInfos.size(); i++) {
                    TopicInfo topicInfo = topicInfos.get(i);
                    if (topicInfo.getTopicName().equals(searchTopicAdapter.getFilterStr())) {
                        isExistTopic = true;
                        break;
                    }
                }
                if (!isExistTopic) {
                    searchTopicAdapter.getData().clear();
                    topicInfos.add(0, new TopicInfo(searchTopicAdapter.getFilterStr()));
                }
                BrvahUtils.setData(searchTopicAdapter, topicInfos, isMore);
            } else {
                BrvahUtils.setData(searchTopicAdapter, topicInfos, isMore);
            }
        }
    }

    @Override
    public void setTopicAllListView(List<TopicInfo> topicInfoItems, boolean isMore) {

    }

    @Override
    public void setTopicListView(TopicInfo topicInfo, boolean isMore) {

    }

    @Override
    public void addTopicView(Integer topicId) {
//        if (null == topicId) {
//            toast("请重新添加话题");
//            return;
//        }
//        Intent intent = new Intent();
//        TopicInfo topicInfo = new TopicInfo();
//        topicInfo.setTopicName(searchTopicAdapter.getFilterStr());
//        topicInfo.setTopicId(topicId);
//        intent.putExtra(TTPublishActivity.SearchTopicResultKey, topicInfo);
//        setResult(TTPublishActivity.SearchTopicResultCode, intent);
//        finish();
    }

    @Override
    public void checkBlacklistSuccess(TTUserAccount entity) {

    }

    @Override
    public void checkBlacklistFail() {

    }

    private class SearchTopicAdapter extends BaseQuickAdapter<TopicInfo, BaseViewHolder> {

        private String filterStr = "";

        SearchTopicAdapter() {
            super(R.layout.activity_search_topic_item);
        }

        @Override
        protected void convert(BaseViewHolder helper, TopicInfo item) {
            if (null == item) return;
            TextView tvTitle = helper.getView(R.id.tv_searchTopic_itemTitle);
            ImageView ivIcon = helper.getView(R.id.iv_searchTopic_item);
            RelativeLayout rlRoot = helper.getView(R.id.rl_search_topic_item_root);
            String topicName = item.getTopicName();
            tvTitle.setText(topicName);
            if(item.getRanking() == 1 && item.getEffective() == 1){
                ivIcon.setVisibility(View.VISIBLE);
//                rlRoot.setBackgroundResource(R.mipmap.publish_hit_list_bg);
            }else{
                ivIcon.setVisibility(View.GONE);
//                rlRoot.setBackgroundColor(Color.WHITE);
            }
            if (StringUtils.isEmpty(filterStr)) {
                tvTitle.setTextColor(getResources().getColor(R.color.color_333333));
            } else {
                try {
                    if (isAddTopic) {
                        tvTitle.setTextColor(getResources().getColor(R.color.color_f26624));
                    } else {
                        int index = topicName.indexOf(filterStr);
                        //查找當前的主题和搜索的主题一样的地方并且进行变色
                        SpannableString spannableString = new SpannableString(topicName);
                        ForegroundColorSpan colorSpan = new ForegroundColorSpan(getResources().getColor(R.color.color_f26624));
                        spannableString.setSpan(colorSpan, index, index + filterStr.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                        tvTitle.setText(spannableString);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }

        public void enterFilter(String filterStr) {
            this.filterStr = filterStr;
        }

        public String getFilterStr() {
            return filterStr;
        }
    }
}
