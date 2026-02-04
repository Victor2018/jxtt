package cn.tfb.msshop.ttlibrary.ucg;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.StatusBarUtil;
import com.mvp.base.util.StatusBarUtils;
import com.mvp.base.util.ViewUtils;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.tencent.cos.xml.utils.StringUtils;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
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
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.IBGMNewListView;
import cn.tfb.msshop.ttlibrary.widget.MyTitleBarView;

/**
 * @author XiangBill
 * @date 2019-6-12
 * @description 搜索结果页面
 * @params
 */

public class TTBGMSearchReulstActivity extends BaseActivity<BGMNewPresenterImpl> implements IBGMNewListView {

    private SmartRefreshLayout refreshLayout;
    private MyTitleBarView mBarView;
    private ImageView ivClear;
    private TextView tvCancel;
    private EditText editText;
    private RecyclerView recyclerView;
    private View viewStatusBar;
    private String searchContent;
    private BgmAdapter mAdapter;
    private InputMethodManager imm;
    public static final String KEY_SAARCH_CONTENT = "searchContent";
    private BGMNewPresenterImpl bgmNewPresenter;

    public static void start(Activity context, String searchContent) {
        Intent starter = new Intent(context, TTBGMSearchReulstActivity.class);
        starter.putExtra(KEY_SAARCH_CONTENT, searchContent);
        context.startActivityForResult(starter, TTBGMNewActivity.KEY_BGM_MORE);
//        context.overridePendingTransition(R.anim.anim_bottom_in, 0);
    }

    @Override
    protected BGMNewPresenterImpl createPresenter() {
        return bgmNewPresenter;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_search_bgm_reulst_list;
    }

    @Override
    protected void initView() {
        bgmNewPresenter = new BGMNewPresenterImpl(this, 20);
        imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        searchContent = getIntent().getStringExtra(KEY_SAARCH_CONTENT);
        editText = findViewById(R.id.et_searchBgmResult);
        editText.setText(searchContent);
        editText.setSelection(editText.length());
        viewStatusBar = findViewById(R.id.view_status_bar);
        ivClear = findViewById(R.id.iv_searchListEnter_clear);
        tvCancel = findViewById(R.id.tv_searchBgm_cancel);
        mBarView = findViewById(R.id.mBar_view_bgmSearchResult);
        recyclerView = findViewById(R.id.recyclerView_searchBgm_result);
        refreshLayout = findViewById(R.id.smartRefreshLayout_bgmResult);
        StatusBarUtil.setTranslucentForImageViewInFragment(this, null);
        ViewUtils.FlymeSetStatusBarLightMode(this.getWindow(), false);
        TTVideoActUtils.addTTActivity(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ViewGroup.LayoutParams lp = viewStatusBar.getLayoutParams();
            lp.height = StatusBarUtils.getStatusBarHeight(this);
            viewStatusBar.setLayoutParams(lp);
        }
        mBarView.init("选择音乐", (Activity) this);
        mAdapter = new BgmAdapter(7);
        mAdapter.setBgmNewPresenter(bgmNewPresenter);
        mAdapter.setEnableLoadMore(true);
        mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                bgmNewPresenter.getSearchBgmList(searchContent, true);
            }
        }, recyclerView);
        RvUtils.with(this).adapter(mAdapter).into(recyclerView);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        bgmNewPresenter.getSearchBgmList(searchContent, false);
    }

    @Override
    protected void registerListener() {
        ivClear.setOnClickListener(this);
        tvCancel.setOnClickListener(this);
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                mAdapter.itemClick(position);
            }
        });
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                bgmNewPresenter.getSearchBgmList(searchContent, false);
            }
        });
        editText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    if (editText.getText().toString().isEmpty()) {
                        ToastUtils.showShort(TTBGMSearchReulstActivity.this, getString(R.string.content_empty));
                    } else {
                        imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                        bgmNewPresenter.getSearchBgmList(editText.getText().toString(), false);
                        saveBgmSearcgHistory(editText.getText().toString());
                    }
                    return true;
                }
                return false;
            }
        });
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String enterStr = s.toString();
                if (!StringUtils.isEmpty(enterStr)) {
                    ivClear.setVisibility(View.VISIBLE);
                } else {
                    ivClear.setVisibility(View.GONE);
                }
            }
        });
    }

    private void saveBgmSearcgHistory(String word) {
        try {
            List<String> historyList = JSON.parseArray(SharePreferenceManager.getInstance().getBgmSearchHistory(), String.class);
            if (historyList != null) {
                //超过八条就删除最后一条，并且插入到第一条
                for (int i = 0; i < historyList.size(); i++) {
                    if (historyList.get(i).equals(word)) {
                        historyList.add(0, historyList.remove(i));
                        SharePreferenceManager.getInstance().putBgmSearchHistory(JSON.toJSONString(historyList));
                        return;
                    }
                }
                if (historyList.size() == 10) {
                    historyList.remove(historyList.size() - 1);
                }
                historyList.add(0, word);
            } else {
                historyList = new ArrayList<>();
                historyList.add(word);
            }
            SharePreferenceManager.getInstance().putBgmSearchHistory(JSON.toJSONString(historyList));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.tv_searchBgm_cancel) {
            onBackPressed();
        }else if(id == R.id.iv_searchListEnter_clear){
            editText.setText("");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == TTBGMNewActivity.KEY_BGM_MORE) {
            if (data != null) {
                MusicEntity info = (MusicEntity) data.getSerializableExtra(TTBGMNewActivity.KEY_MORE_INFO);
                if (info == null || TextUtils.isEmpty(info.getLocalPath())) return;
                Intent intent = new Intent();
                intent.putExtra(TTBGMNewActivity.KEY_MORE_INFO, info);
                setResult(TTBGMNewActivity.KEY_BGM_MORE, intent);
            }
            onBackPressed();
        }
    }

    @Override
    public void onBackPressed() {
        onBack();
    }

    private void onBack() {
        if (mAdapter != null) {
            mAdapter.pauseBgm();
        }
        Intent intent = new Intent();
        setResult(TTBGMNewActivity.KEY_BGM_MORE, intent);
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
    public void getMusicReulstListView(List<MusicEntity> list, boolean isMore) {
        PromptHelper.dismissLoadingDialog();
        refreshLayout.finishRefresh();
        mAdapter.loadMoreEnd();
        if (list == null && !isMore) {
            mAdapter.setHeaderAndEmpty(true);
            mAdapter.setNewData(null);
            mAdapter.setEmptyView(R.layout.view_empty_search, recyclerView);
        } else {
            BrvahUtils.setData(mAdapter, list, isMore);
        }
    }

    @Override
    public void getMusicListView(List<MusicEntity> list, boolean isMore) {
    }

    @Override
    public void getBgmRootListView(MusicRootEntity musicRootEntity) {

    }

    @Override
    public void getMusicFavorites(MusicEntity musicEntity, int position, String opType, int searchType) {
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
