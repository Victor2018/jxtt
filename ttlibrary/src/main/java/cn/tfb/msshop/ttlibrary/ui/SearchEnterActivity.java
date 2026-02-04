package cn.tfb.msshop.ttlibrary.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.iflytek.cloud.InitListener;
import com.iflytek.cloud.RecognizerListener;
import com.iflytek.cloud.RecognizerResult;
import com.iflytek.cloud.SpeechConstant;
import com.iflytek.cloud.SpeechError;
import com.iflytek.cloud.SpeechRecognizer;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.ActivityUtil;
import com.tencent.cos.xml.utils.StringUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ui.dialog.VoiceSearchDialog;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.EdUtils;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;
import cn.tfb.msshop.ttlibrary.widget.FlowView;
import cn.tfb.msshop.ttlibrary.widget.VoiceSearchBezierView;

/**
 * @author XiangBill
 * @date 2019-4-4
 * @description 搜索输入页面
 * @params
 */

public class SearchEnterActivity extends BaseActivity<TTSearchPresenterImpl2> implements ITTSearchView2 {

    private ImageView ivRecording;
    private ImageView ivAnim;
    private FlowView flowViewHot;
    private EditText etEnter;
    private ImageView ivBack;
    private TextView tvAll;
    private TextView tvSearch;
    private RecyclerView recyclerViewHistory;//本地历史记录
    private RecyclerView recyclerViewInput;//输入搜索联动
    private View viewLine;
    private SearchEnterHistoryAdapter historyAdapter;
    private VoiceSearchDialog voiceSearchDialog;
    private SearchEnterHotAdapter hotAdapter;
    private SearchInputAdapter inputAdapter;
    private List<String> historyList = new ArrayList<>();
    private List<SearchHotInfo> searchHotInfoList = new ArrayList<>();
    private InputMethodManager imm;
    private boolean isLoadAll;
    public static final int SEARCH_ENTER_CODE = 200;
    private Player mPlayer;
    private int searchType;
    private boolean isSearching;

    @Override
    protected TTSearchPresenterImpl2 createPresenter() {
        return new TTSearchPresenterImpl2(this);
    }


    public static void startAct(Activity context,int searchType) {
        Intent intent = new Intent(context, SearchEnterActivity.class);
        intent.putExtra(SearchActivity2.SEARCH_TYPE, searchType);
        context.startActivity(intent);
    }

    @Override
    protected int getLayoutId() {
//        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        return R.layout.activity_search_list_enter;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        searchType = getIntent().getIntExtra(SearchActivity2.SEARCH_TYPE, SearchActivity2.SEARCH_TYPE_SQUARE);
        imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        recyclerViewHistory = findViewById(R.id.recyclerView_searchList_enterHistory);
        recyclerViewInput = findViewById(R.id.recyclerView_searchList_enterInput);
        ivAnim = findViewById(R.id.iv_searchList_anim);
        ivBack = findViewById(R.id.iv_searchBack);
        etEnter = findViewById(R.id.et_searchListEnter);
        tvAll = findViewById(R.id.tv_searchList_enter_all);
        viewLine = findViewById(R.id.view_searchList_enter_line);
        flowViewHot = findViewById(R.id.flowView_searchList_enterHot);
        ivRecording = findViewById(R.id.iv_searchEnter_recording);
        tvSearch = findViewById(R.id.tv_searchListEnter_search);
        mPlayer = new Player(MainHandler.get());
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (null != voiceSearchDialog && voiceSearchDialog.isAdded()) {
            // 退出时释放连接
            voiceSearchDialog.dismiss();
        }
        TTVideoActUtils.removeActivity(this);
        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == SEARCH_ENTER_CODE) {
            setViewStatus();
            recyclerViewInput.setVisibility(View.GONE);
        }
    }


    @Override
    protected void initData() {
        mBasePresenter.getSearchHotList(false,searchType);
        historyList = JSON.parseArray(SharePreferenceManager.getInstance().getSearchHistory(), String.class);
        historyAdapter = new SearchEnterHistoryAdapter();
        historyAdapter.setEnableLoadMore(false);
        BrvahUtils.setData(historyAdapter, historyList, true);
        RvUtils.with(this).adapter(historyAdapter).into(recyclerViewHistory);
        setViewStatus();
        hotAdapter = new SearchEnterHotAdapter(searchHotInfoList);
        flowViewHot.setAdapter(hotAdapter);
        inputAdapter = new SearchInputAdapter();
        RvUtils.with(this).adapter(inputAdapter).into(recyclerViewInput);
    }

    private void setViewStatus() {
        if (historyList == null || historyList.isEmpty()) {
            tvAll.setVisibility(View.GONE);
            recyclerViewHistory.setVisibility(View.GONE);
            viewLine.setVisibility(View.GONE);
        } else {
            recyclerViewHistory.setVisibility(View.VISIBLE);
            viewLine.setVisibility(View.VISIBLE);
            if (historyList.size() <= 2) {
                tvAll.setVisibility(View.GONE);
            } else {
                tvAll.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    protected void registerListener() {
        EdUtils.setDisableEmoji(etEnter);
        tvSearch.setOnClickListener(this);
        ivRecording.setOnClickListener(this);
        tvAll.setOnClickListener(this);
        ivBack.setOnClickListener(this);
        setEditTextInput();
        historyAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                SearchResultActivity.startActForResult(SearchEnterActivity.this, historyAdapter.getItem(position),TTSearchPresenterImpl2.contentType,searchType);
            }
        });
        inputAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                String word = inputAdapter.getData().get(position);
                gotSearchReusltAct(word);
            }
        });
        etEnter.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    gotSearchReusltAct(etEnter.getText().toString());
                    return true;
                }
                return false;
            }
        });
        flowViewHot.setOnItemClickListener(new FlowView.OnItemClickListener() {
            @Override
            public void onItemClick(FlowView flowView, View view, int position) {
                String word = searchHotInfoList.get(position).getWord();
                gotSearchReusltAct(word);
            }
        });
    }

    private void gotSearchReusltAct(String searchContent) {
        if (searchContent == null || searchContent.isEmpty()) {
            ToastUtils.showShort(SearchEnterActivity.this, getString(R.string.content_empty));
        } else {
            imm.hideSoftInputFromWindow(etEnter.getWindowToken(), 0);
            List<String> strings = SharePreferenceManager.getInstance().saveSearchHistory(searchContent);
            if (strings != null) {
                historyList = strings;
                historyAdapter.setNewData(historyList);
                setViewStatus();
            }
            SearchResultActivity.startActForResult(SearchEnterActivity.this, searchContent, TTSearchPresenterImpl2.contentType,searchType);
        }
    }


    private void setEditTextInput() {
        etEnter.addTextChangedListener(new TextWatcher() {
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
                    recyclerViewInput.setVisibility(View.VISIBLE);
//                    ivClear.setVisibility(View.VISIBLE);
                    inputAdapter.enterFilter(enterStr);
                    mBasePresenter.getSearchReulstList(false, false, TTSearchPresenterImpl2.allType,
                            etEnter.getText().toString(), TTSearchPresenterImpl2.contentType,searchType);
                } else {
                    recyclerViewInput.setVisibility(View.GONE);
//                    ivClear.setVisibility(View.GONE);
                }
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null) {
            mPlayer.pause();
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_searchBack) {
            ActivityUtil.stopActivity(this);
        } else if (id == R.id.tv_searchList_enter_all) {
            if (tvAll.getText().equals("清除全部搜索记录")) {
                SharePreferenceManager.getInstance().removeSearchHistory();
                historyList.clear();
                historyAdapter.setNewData(historyList);
                tvAll.setText("全部搜索记录");
                setViewStatus();
            } else {
                isLoadAll = true;
                tvAll.setText("清除全部搜索记录");
                historyAdapter.notifyDataSetChanged();
            }
        } else if (id == R.id.iv_searchEnter_recording) {
            if (mPlayer != null) {
                mPlayer.pause();
            }
            voiceSearchDialog = new VoiceSearchDialog();
            voiceSearchDialog.setVoiceType(2);
            voiceSearchDialog.setGravity(Gravity.BOTTOM);
            voiceSearchDialog.show(getSupportFragmentManager(), "searchEnter");
            voiceSearchDialog.setOnVoiceCompleteListener(new VoiceSearchDialog.OnVoiceCompleteListener() {
                @Override
                public void OnVoiceComplete(final String voiceText) {
                    isSearching = true;
//                    etEnter.setText("");
                    List<String> strings = SharePreferenceManager.getInstance().saveSearchHistory(voiceText);
                    if (strings != null) {
                        historyList = strings;
                        historyAdapter.setNewData(historyList);
                        setViewStatus();
                    }
                    ivAnim.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            SearchResultActivity.startActForResult(SearchEnterActivity.this, voiceText, TTSearchPresenterImpl2.voiceType,searchType);
                            etEnter.setText(voiceText);
                            etEnter.setSelection(etEnter.length());
                        }
                    }, 1000);
                }
            });
            voiceSearchDialog.setOnVoiceSearchDismissListener(new VoiceSearchDialog.OnVoiceSearchDismissListener() {
                @Override
                public void OnVoiceSearchDismiss() {
                    if (!isSearching) {
                        playTipVoice("square_voice_close_tip.mp3");
                    }
                    hideVoiceSearchIcon();
                    isSearching = false;
                }
            });
        } else if (id == R.id.tv_searchListEnter_search) {
            gotSearchReusltAct(etEnter.getText().toString());
        }
    }

    private void playTipVoice(String fileName) {
        if (mActivity == null) return;
        try {
            AssetFileDescriptor fd = mActivity.getAssets().openFd(fileName);
            mPlayer.playUrl(fd, false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void hideVoiceSearchIcon() {
        VoiceSearchBezierView bezierView = new VoiceSearchBezierView(mActivity);
        int[] position = new int[2];
        ivAnim.getLocationInWindow(position);
        bezierView.setStartPosition(new Point(position[0], position[1]));
        int[] endPosition = new int[2];
        ivRecording.getLocationInWindow(endPosition);
        bezierView.setEndPosition(new Point(endPosition[0], endPosition[1]));// y 为0 到顶部，x为随机生成
        ViewGroup rootView = (ViewGroup) mActivity.getWindow().getDecorView();
//        ViewGroup rootView = (ViewGroup) rlRoot;
        rootView.addView(bezierView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        bezierView.startBeizerAnimation();
    }

    @Override
    public void getSearchHotSuccess(ListEntity<SearchHotInfo> searchHotInfos, boolean isMore) {
        if (null != searchHotInfos && null != searchHotInfos.data) {
            searchHotInfoList = searchHotInfos.data;
            hotAdapter.setSearchHotInfoList(searchHotInfoList);
            hotAdapter.notifyDataSetChanged();
        }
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

    @Override
    public void getSearchSuccess(SearchInfo searchInfos, boolean isMore) {

    }

    @Override
    public void getSearchReulstSuccess(SearchInfo searchHotInfo, boolean isMore, String content) {
        try {
//            if (!content.equals(etEnter.getText().toString())) {
//                return;
//            }
            if (null != searchHotInfo && null != searchHotInfo.getKeywordData()) {
                inputAdapter.setNewData(searchHotInfo.getKeywordData());
            } else {
                inputAdapter.getData().clear();
                inputAdapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 本地搜索历史记录
     */
    private class SearchEnterHistoryAdapter extends BaseQuickAdapter<String, BaseViewHolder> {

        SearchEnterHistoryAdapter() {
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
                        historyAdapter.remove(helper.getAdapterPosition());
                        historyList = historyAdapter.getData();
                        setViewStatus();
                        SharePreferenceManager.getInstance().putSearchHistory(JSON.toJSONString(historyList));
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

    /**
     * 热门搜索推荐
     */
    private class SearchEnterHotAdapter extends BaseAdapter {

        private List<SearchHotInfo> searchHotInfoList;
        private LayoutInflater mInflater;

        SearchEnterHotAdapter(List<SearchHotInfo> searchHotInfoList) {
            mInflater = LayoutInflater.from(SearchEnterActivity.this);
            this.searchHotInfoList = searchHotInfoList;
        }

        public List<SearchHotInfo> getSearchHotInfoList() {
            return searchHotInfoList;
        }

        public void setSearchHotInfoList(List<SearchHotInfo> searchHotInfoList) {
            this.searchHotInfoList = searchHotInfoList;
        }

        @Override
        public int getCount() {
            return searchHotInfoList.size();
        }

        @Override
        public Object getItem(int position) {
            return searchHotInfoList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertViews, ViewGroup parent) {
            SearchEnterHotViewHolder viewHolder;
//            if (convertViews == null) {
            viewHolder = new SearchEnterHotViewHolder();
            // 由于我们只需要将XML转化为View，并不涉及到具体的布局，所以第二个参数通常设置为null
            convertViews = mInflater.inflate(R.layout.activity_search_list_enter_hot, null);
            //对viewHolder的属性进行赋值
            viewHolder.ivIcon = convertViews.findViewById(R.id.iv_searchEnter_hot);
            viewHolder.tvTitle = convertViews.findViewById(R.id.tv_searchEnter_hot);
//                convertViews.setTag(viewHolder);
//            } else {//如果缓存池中有对应的view缓存，则直接通过getTag取出viewHolder
//                viewHolder = (SearchEnterHotViewHolder) convertViews.getTag();
//            }
            SearchHotInfo item = searchHotInfoList.get(position);
            viewHolder.tvTitle.setText(item.getWord());
            if (position == 0 || position == 1 || position == 2) {
                viewHolder.ivIcon.setVisibility(View.VISIBLE);
            } else {
                viewHolder.ivIcon.setVisibility(View.GONE);
            }
            return convertViews;
        }

        class SearchEnterHotViewHolder {
            TextView tvTitle;
            ImageView ivIcon;
        }
    }

    /**
     * 搜索中的适配器
     */
    private class SearchInputAdapter extends BaseQuickAdapter<String, BaseViewHolder> {

        private String filterStr = "";

        SearchInputAdapter() {
            super(R.layout.activity_search_list_enter_input);
        }

        @Override
        protected void convert(BaseViewHolder helper, String item) {
            if (null == item) return;
            TextView tvTitle = helper.getView(R.id.tv_searchList_enterInput_title);
            tvTitle.setText(item);
            if (StringUtils.isEmpty(filterStr)) {
                tvTitle.setTextColor(getResources().getColor(R.color.color_333333));
            } else {
                try {
                    int index = item.indexOf(filterStr);
                    //查找當前的主题和搜索的主题一样的地方并且进行变色
                    SpannableString spannableString = new SpannableString(item);
                    ForegroundColorSpan colorSpan = new ForegroundColorSpan(getResources().getColor(R.color.color_f26624));
                    spannableString.setSpan(colorSpan, index, index + filterStr.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                    tvTitle.setText(spannableString);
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
