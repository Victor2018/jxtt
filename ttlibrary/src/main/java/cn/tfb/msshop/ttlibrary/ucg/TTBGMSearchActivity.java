package cn.tfb.msshop.ttlibrary.ucg;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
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
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.StatusBarUtil;
import com.mvp.base.util.StatusBarUtils;
import com.mvp.base.util.ViewUtils;
import com.tencent.cos.xml.utils.StringUtils;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.BGMListPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.IBGMListView;
import cn.tfb.msshop.ttlibrary.widget.MyTitleBarView;

/**
 * @author XiangBill
 * @date 2019-6-12
 * @description 搜索音乐
 * @params
 */

public class TTBGMSearchActivity extends BaseActivity<BasePresenter>{

    private View viewStatusBar;
    private MyTitleBarView mBarView;
    private ImageView ivClear;
    private TextView tvSearchBgmAll;
    private TextView tvCancel;
    private EditText etSearchBgmEnter;
    private RecyclerView recyclerViewHistory;
    private List<String> historyList = new ArrayList<>();
    private SearchBgmrHistoryAdapter bgmrHistoryAdapter = new SearchBgmrHistoryAdapter();
    private InputMethodManager imm;
    private boolean isLoadAll;

    public static void start(Activity context) {
        Intent starter = new Intent(context, TTBGMSearchActivity.class);
        context.startActivityForResult(starter, TTBGMNewActivity.KEY_BGM_MORE);
//        context.overridePendingTransition(R.anim.anim_bottom_in, 0);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_search_bgm_list_enter;
    }

    @Override
    protected void initView() {
        imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        etSearchBgmEnter = findViewById(R.id.et_searchBgmEnter);
        viewStatusBar = findViewById(R.id.view_status_bar);
        mBarView = findViewById(R.id.mBar_view_bgmSearch);
        tvSearchBgmAll = findViewById(R.id.tv_searchBgm_all);
        recyclerViewHistory = findViewById(R.id.recyclerView_searchBgm_enterHistory);
        tvCancel = findViewById(R.id.tv_searchBgm_cancel);
        ivClear = findViewById(R.id.iv_searchListEnter_clear);

        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.setTranslucentForImageViewInFragment(this, null);
        ViewUtils.FlymeSetStatusBarLightMode(this.getWindow(), false);
        TTVideoActUtils.addTTActivity(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ViewGroup.LayoutParams lp = viewStatusBar.getLayoutParams();
            lp.height = StatusBarUtils.getStatusBarHeight(this);
            viewStatusBar.setLayoutParams(lp);
        }

        tvSearchBgmAll.setOnClickListener(this);
        tvCancel.setOnClickListener(this);
        mBarView.init("搜索音乐", (Activity) this);
        RvUtils.with(this).adapter(bgmrHistoryAdapter).into(recyclerViewHistory);
        historyList = JSON.parseArray(SharePreferenceManager.getInstance().getBgmSearchHistory(), String.class);
        setViewStatus();
    }

    @Override
    protected void initToolBar() {

    }

    private void setViewStatus() {
        if (historyList == null || historyList.isEmpty()) {
            tvSearchBgmAll.setVisibility(View.GONE);
        } else {
            if (historyList.size() <= 2) {
                tvSearchBgmAll.setVisibility(View.GONE);
            } else {
                tvSearchBgmAll.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    protected void initData() {
        bgmrHistoryAdapter.setNewData(historyList);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.tv_searchBgm_all) {
            if (tvSearchBgmAll.getText().equals("清除全部搜索记录")) {
                SharePreferenceManager.getInstance().removeSearchBgmHistory();
                historyList.clear();
                bgmrHistoryAdapter.setNewData(historyList);
                tvSearchBgmAll.setText("全部搜索记录");
            } else {
                isLoadAll = true;
                tvSearchBgmAll.setText("清除全部搜索记录");
                bgmrHistoryAdapter.notifyDataSetChanged();
            }
            setViewStatus();
        } else if (id == R.id.tv_searchBgm_cancel) {
            onBackPressed();
        }else if(id == R.id.iv_searchListEnter_clear){
            etSearchBgmEnter.setText("");
        }
    }

    @Override
    protected void registerListener() {
        ivClear.setOnClickListener(this);
        bgmrHistoryAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                TTBGMSearchReulstActivity.start(TTBGMSearchActivity.this, bgmrHistoryAdapter.getItem(position));
            }
        });
        etSearchBgmEnter.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    if (etSearchBgmEnter.getText().toString().isEmpty()) {
                        ToastUtils.showShort(TTBGMSearchActivity.this, getString(R.string.content_empty));
                    } else {
                        TTBGMSearchReulstActivity.start(TTBGMSearchActivity.this, etSearchBgmEnter.getText().toString());
                        imm.hideSoftInputFromWindow(etSearchBgmEnter.getWindowToken(), 0);
                        saveBgmSearcgHistory(etSearchBgmEnter.getText().toString());
                    }
                    return true;
                }
                return false;
            }
        });
        etSearchBgmEnter.addTextChangedListener(new TextWatcher() {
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == TTBGMNewActivity.KEY_BGM_MORE) {
            if (data != null) {
                MusicEntity info = (MusicEntity) data.getSerializableExtra(TTBGMNewActivity.KEY_MORE_INFO);
                if (info != null && !TextUtils.isEmpty(info.getLocalPath())){
                    Intent intent = new Intent();
                    intent.putExtra(TTBGMNewActivity.KEY_MORE_INFO, info);
                    setResult(TTBGMNewActivity.KEY_BGM_MORE, intent);
                }
            }
            onBackPressed();
        }
    }

    /**
     * 保存音樂搜索记录到本地
     *
     * @param word
     */
    private void saveBgmSearcgHistory(String word) {
        try {
            if (historyList != null) {
                //超过八条就删除最后一条，并且插入到第一条
                for (int i = 0; i < historyList.size(); i++) {
                    if (historyList.get(i).equals(word)) {
                        historyList.add(0, historyList.remove(i));
                        bgmrHistoryAdapter.setNewData(historyList);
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
            bgmrHistoryAdapter.setNewData(historyList);
            setViewStatus();
            SharePreferenceManager.getInstance().putBgmSearchHistory(JSON.toJSONString(historyList));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 本地搜索历史记录
     */
    private class SearchBgmrHistoryAdapter extends BaseQuickAdapter<String, BaseViewHolder> {

        SearchBgmrHistoryAdapter() {
            super(R.layout.activity_search_list_enter_history);
        }

        @Override
        protected void convert(final BaseViewHolder helper, final String item) {
            helper.setText(R.id.tv_searchEnter_title, item);
            ImageView ivClose = helper.getView(R.id.iv_searchEnter_close);
            ivClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        bgmrHistoryAdapter.remove(helper.getAdapterPosition());
                        historyList = bgmrHistoryAdapter.getData();
                        setViewStatus();
                        SharePreferenceManager.getInstance().putBgmSearchHistory(JSON.toJSONString(historyList));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            if (!isLoadAll && historyList != null) {
                if (historyList.size() == 1) {
                    return 1;
                } else {
                    return 2;
                }
            } else {
                return super.getItemCount();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }
}
