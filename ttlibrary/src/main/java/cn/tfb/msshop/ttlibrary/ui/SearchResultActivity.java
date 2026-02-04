package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mvp.base.util.ActivityUtil;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.fragment.SearchResultAllFragment;
import cn.tfb.msshop.ttlibrary.fragment.SearchResultGoodsFragment;
import cn.tfb.msshop.ttlibrary.fragment.SearchResultShopFragment;
import cn.tfb.msshop.ttlibrary.fragment.SearchResultTopicFragment;
import cn.tfb.msshop.ttlibrary.fragment.SearchResultUserFragment;
import cn.tfb.msshop.ttlibrary.fragment.SearchResultVideoFragment;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;

/**
 * @author XiangBill
 * @date 2019-4-3
 * @description 搜索列表返回结果页面
 * @params
 */

public class SearchResultActivity extends TTBaseActivity<TTSearchPresenterImpl2>{

    private RelativeLayout rlSearchTitle;
    private RelativeLayout rlSearchTitleMore;
    private ImageView ivBack;
    private ImageView ivBack2;
    private TextView tvSearch;
    private TextView tvTitleMore;
    private ViewPager vpContent;
    private TabIndicator tabIndicator;
    private EditText etResult;

    public static final String SEARCH_CONTENT = "searchContent";
    public static final String SEARCH_VOICEFLG = "searchVoiceFlg";

    public static final int VOICE_FLG_VIDEO_MORE = -1;//视频更多
    public static final int VOICE_FLG_GOODS_MORE = -2;//商品更多
    public static final int GOODS_TYPE_ICON_GONE= 0;//不展示商品類型的icon
    public static final int GOODS_TYPE_ICON_SHOW= 1;//展示商品類型的icon

    private CustomPagerAdapter mPagerAdapter;
    private List<CharSequence> tabStringList = new ArrayList<>();
    private List<Fragment> fragmentList = new ArrayList<>();
    private String searchContent;
    private int searchType;//请求模式:1:广场，2:家乡头条
    private int voiceFlg;
    private int tabPosition;
    private Player mPlayer;
    private String clickString;

    @Override
    protected TTSearchPresenterImpl2 createPresenter() {
        return new TTSearchPresenterImpl2(null);
    }

    public static void startActForResult(Activity context, String searchContent, int voiceFlg,int searchType) {
        Intent intent = new Intent(context, SearchResultActivity.class);
        intent.putExtra(SEARCH_CONTENT, searchContent);
        intent.putExtra(SEARCH_VOICEFLG, voiceFlg);
        intent.putExtra(SearchActivity2.SEARCH_TYPE, searchType);
        context.startActivityForResult(intent, SearchEnterActivity.SEARCH_ENTER_CODE);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_search_list_result;
    }

    @Override
    public String getPAGE() {
        return PointConstant.SearchResultPage.PAGE;
    }

    @Override
    protected void initView() {
        searchContent = getIntent().getStringExtra(SEARCH_CONTENT);
        voiceFlg = getIntent().getIntExtra(SEARCH_VOICEFLG, 0);
        searchType = getIntent().getIntExtra(SearchActivity2.SEARCH_TYPE,SearchActivity2.SEARCH_TYPE_SQUARE);
        mPlayer = new Player(MainHandler.get());
        TTVideoActUtils.addTTActivity(this);
        rlSearchTitle = findViewById(R.id.rl_searchTitle);
        rlSearchTitleMore = findViewById(R.id.rl_searchTitleMore);
        tvTitleMore = findViewById(R.id.tv_searchTitleMore);
        tabIndicator = findViewById(R.id.tabIndicator_searchResult);
        vpContent = findViewById(R.id.viewPager_searchResult);
        etResult = findViewById(R.id.et_searchResult);
        ivBack = findViewById(R.id.iv_searchResultBack);
        ivBack2 = findViewById(R.id.iv_searchResultBack2);
        tvSearch = findViewById(R.id.tv_search);
        //如果是更多跳转过来的执行更多的逻辑
        if (voiceFlg == VOICE_FLG_VIDEO_MORE || voiceFlg == VOICE_FLG_GOODS_MORE) {
            tabIndicator.setVisibility(View.GONE);
            rlSearchTitle.setVisibility(View.GONE);
            rlSearchTitleMore.setVisibility(View.VISIBLE);
            switch (voiceFlg){
                case VOICE_FLG_VIDEO_MORE:
                    tvTitleMore.setText("视频");
                    tabStringList.add("视频");
                    fragmentList.add(SearchResultVideoFragment.newInstance(searchContent, voiceFlg,searchType));
                    break;
                case VOICE_FLG_GOODS_MORE:
                    tvTitleMore.setText("商品");
                    tabStringList.add("商品");
                    fragmentList.add(SearchResultGoodsFragment.newInstance(searchContent, voiceFlg,searchType));
                    break;
            }
        } else {
            if (voiceFlg != TTSearchPresenterImpl2.voiceType) {
                etResult.setText(searchContent);
                etResult.setSelection(etResult.length());
            }
            tabIndicator.setVisibility(View.VISIBLE);
            rlSearchTitle.setVisibility(View.VISIBLE);
            rlSearchTitleMore.setVisibility(View.GONE);
            tabStringList.add("综合");
            fragmentList.add(SearchResultAllFragment.newInstance(searchContent, voiceFlg,searchType));
            if(searchType == SearchActivity2.SEARCH_TYPE_SQUARE){
                tabStringList.add("用户");
                tabStringList.add("门店");
                tabStringList.add("商品");
                fragmentList.add(SearchResultUserFragment.newInstance(searchContent, voiceFlg,searchType));
                fragmentList.add(SearchResultShopFragment.newInstance(searchContent, voiceFlg,searchType));
                fragmentList.add(SearchResultGoodsFragment.newInstance(searchContent, voiceFlg,searchType));
            }else{
                tabStringList.add("话题");
                tabStringList.add("视频");
                fragmentList.add(SearchResultTopicFragment.newInstance(searchContent, voiceFlg,searchType));
                fragmentList.add(SearchResultVideoFragment.newInstance(searchContent, voiceFlg,searchType));
            }
        }
        mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tabStringList);
        vpContent.setAdapter(mPagerAdapter);
        vpContent.setOffscreenPageLimit(fragmentList.size());
        tabIndicator.setupWithViewPager(vpContent);
        PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_TAB_ONE);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {
        etResult.setOnClickListener(this);
        rlSearchTitle.setOnClickListener(this);
        tvSearch.setOnClickListener(this);
        ivBack.setOnClickListener(this);
        ivBack2.setOnClickListener(this);
        vpContent.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                tabPosition = position;
                SharePreferenceManager.getInstance().putSearchReusltTab(tabPosition);
                if (!TextUtils.isEmpty(clickString)) {
                    tabChange();
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        tabIndicator.setOnIndicatorChangeListener(new TabIndicator.OnIndicatorChange() {
            @Override
            public void onChange(int position) {
                tabPosition = position;
                SharePreferenceManager.getInstance().putSearchReusltTab(tabPosition);
                if (!TextUtils.isEmpty(clickString)) {
                    tabChange();
                }
            }
        });
    }

    private void tabChange() {
        Fragment fragment = fragmentList.get(tabPosition);
        if (fragment == null) return;
        switch (tabPosition) {
            case 0:
                PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_TAB_ONE);
                SearchResultAllFragment allFragment = (SearchResultAllFragment) fragment;
                allFragment.autoRefresh(clickString);
                break;
            case 1:
                if(searchType == SearchActivity2.SEARCH_TYPE_SQUARE){
                    PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_TAB_TWO);
                    SearchResultUserFragment userFragment = (SearchResultUserFragment) fragment;
                    userFragment.autoRefresh(clickString);
                }else{
                    PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_TAB_THREE);
                    SearchResultTopicFragment topicFragment = (SearchResultTopicFragment) fragment;
                    topicFragment.autoRefresh(clickString);
                }
                break;
            case 2:
                if(searchType == SearchActivity2.SEARCH_TYPE_SQUARE){
                    SearchResultShopFragment shopFragment = (SearchResultShopFragment) fragment;
                    shopFragment.autoRefresh(clickString);
                }else{
                    PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_TAB_FOUR);
                    SearchResultVideoFragment videoFragment = (SearchResultVideoFragment) fragment;
                    videoFragment.autoRefresh(clickString);
                }
                break;
            case 3:
                SearchResultGoodsFragment goodsFragment = (SearchResultGoodsFragment) fragment;
                goodsFragment.autoRefresh(clickString);
                break;
        }
    }

    /**
     * 调用关键词后再过来修改act的内容
     * @param searchContent
     */
    public void setSearchContent(String searchContent) {
        if (voiceFlg == TTSearchPresenterImpl2.voiceType) {
            etResult.setText(searchContent);
            etResult.setSelection(etResult.length());
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_search) {
            clickString = etResult.getText().toString();
            tabChange();
        } else if (id == R.id.iv_searchResultBack || id == R.id.iv_searchResultBack2) {
            ActivityUtil.stopActivity(this);
        }
    }

    @Override
    public void onBackPressed() {
        setResult(SearchEnterActivity.SEARCH_ENTER_CODE);
        super.onBackPressed();
    }

    public void selectTab(int tabType) {
        if (null != vpContent) {
            vpContent.setCurrentItem(tabType);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null) {
            mPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer = null;
        }
    }
}
