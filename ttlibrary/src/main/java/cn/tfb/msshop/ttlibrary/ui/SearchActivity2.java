package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.Point;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.youth.banner.Banner;
import com.youth.banner.listener.OnBannerListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.SearchGoodsAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchHomeTownAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchHotAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchReulstShopAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchShopAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SearchUserAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TouTiaoVideoListAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AdveriseDataInfo;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.VoiceSearchDialog;
import cn.tfb.msshop.ttlibrary.util.GlideImageLoader;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;
import cn.tfb.msshop.ttlibrary.widget.VoiceSearchBezierView;

/**
 * @author XiangBill
 * @date 2019-11-15
 * @description 搜索列表页面
 * @params
 */

public class SearchActivity2 extends TTBaseActivity<TTSearchPresenterImpl2> implements ITTSearchView2 {

    private ImageView ivBack;
    private ImageView ivRecording;
    private ImageView ivAnim;
    private EditText etSearchEnter;
    private TextView tvVideoMore;
    private TextView tvTopicMore;
    private TextView tvListMore;
    private TextView tvGoodsMore;
    private LinearLayout llSearchUser;
    private LinearLayout llSearchShop;
    private LinearLayout llSearchGoods;
    private LinearLayout llSearchVideo;
    private LinearLayout llSearchTopic;
    private LinearLayout llSearchList;
    private RelativeLayout rlBanner;
    private RelativeLayout rlRoot;
    private Banner banner;
    private RecyclerView recyclerUser;//推荐用户
    private RecyclerView recyclerShop;//推荐门店
    private RecyclerView recyclerGoods;//推荐商品
    private RecyclerView recyclerTopic;//推荐话题
    private RecyclerView recyclerVideo;//推荐视频
    private RecyclerView recyclerList;//家乡榜单
    private SearchUserAdapter searchUserAdapter;//用戶
    private SearchReulstShopAdapter searchShopAdapter;//門店
    private SearchGoodsAdapter searchGoodsAdapter;//商品
    private TouTiaoVideoListAdapter searchVideoAdapter;
    private SearchHotAdapter searchTopicAdapter;//話題
    private SearchHomeTownAdapter listAdapter;//家鄉榜單
    private SearchUserResultInfo searchUserResultInfo;
    private VoiceSearchDialog voiceSearchDialog;
    public static final String USER_RESULT_INFOS = "userResultInfos";
    public static final String SHOP_RESULT_INFO = "shopResultInfo";

    private Player mPlayer;
    private boolean isSearching;
    private int searchType;
    public static final String SEARCH_TYPE = "searchType";
    public static final int SEARCH_TYPE_SQUARE = 1;//广场
    public static final int SEARCH_TYPE_TOUTIAO = 2;//家乡头条

    public static void startAct(Activity context, int searchType) {
        Intent intent = new Intent(context, SearchActivity2.class);
        intent.putExtra(SEARCH_TYPE, searchType);
        context.startActivity(intent);
    }

    @Override
    protected TTSearchPresenterImpl2 createPresenter() {
        return new TTSearchPresenterImpl2(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_search_list2;
    }

    @Override
    public String getPAGE() {
        return PointConstant.SearchVideoPage.PAGE;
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


    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        searchType = getIntent().getIntExtra(SEARCH_TYPE, 1);
        rlBanner = findViewById(R.id.rl_searchBanner);
        banner = findViewById(R.id.banner_search);
        ivBack = findViewById(R.id.iv_searchBack);
        ivAnim = findViewById(R.id.iv_searchList_anim);
        ivRecording = findViewById(R.id.iv_searchList_recording);
        etSearchEnter = findViewById(R.id.et_searchEnter);
        recyclerUser = findViewById(R.id.recycler_searchRecommendUser);
        recyclerShop = findViewById(R.id.recycler_searchRecommendShop);
        recyclerTopic = findViewById(R.id.recycler_searchRecommendTopic);
        recyclerGoods = findViewById(R.id.recycler_searchRecommendGoods);
        recyclerVideo = findViewById(R.id.recycler_searchRecommendVideo);
        recyclerList = findViewById(R.id.recycler_searchRecommendList);
        tvVideoMore = findViewById(R.id.tv_searchVideoMore);
        tvTopicMore = findViewById(R.id.tv_searchTopicMore);
        tvListMore = findViewById(R.id.tv_searchListMore);
        tvGoodsMore = findViewById(R.id.tv_searchGoodsMore);
        llSearchUser = findViewById(R.id.ll_searchUser);
        llSearchShop = findViewById(R.id.ll_searchShop);
        llSearchGoods = findViewById(R.id.ll_searchGoods);
        llSearchVideo = findViewById(R.id.ll_searchVideo);
        llSearchTopic = findViewById(R.id.ll_searchTopic);
        llSearchList = findViewById(R.id.ll_searchList);
        rlRoot = findViewById(R.id.rl_searchListRoot);
        if (searchType == SEARCH_TYPE_TOUTIAO) {
            searchVideoAdapter = new TouTiaoVideoListAdapter();
            searchVideoAdapter.setColor(getResources().getColor(R.color.color_e4e4e4));
            searchVideoAdapter.setCardElevation(1);
            RvUtils.with(this).gridLayout(2).itemDecoration(new GridSpacingItemDecoration(2,
                    getResources().getDimensionPixelSize(R.dimen.tt_dp10), true, 0))
                    .adapter(searchVideoAdapter).into(recyclerVideo);
            searchTopicAdapter = new SearchHotAdapter();
            RvUtils.with(this).gridLayout(3).adapter(searchTopicAdapter).into(recyclerTopic);
            listAdapter = new SearchHomeTownAdapter();
            RvUtils.with(this).gridLayout(2).adapter(listAdapter).into(recyclerList);
        } else {
            searchUserAdapter = new SearchUserAdapter();
            RvUtils.with(this).oriention(RvUtils.HORIZONTAL_LIST).adapter(searchUserAdapter).into(recyclerUser);
            searchShopAdapter = new SearchReulstShopAdapter("");
            RvUtils.with(this).adapter(searchShopAdapter).into(recyclerShop);
            searchGoodsAdapter = new SearchGoodsAdapter(SearchResultActivity.GOODS_TYPE_ICON_GONE, "");
            searchGoodsAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    ProductInfo info = searchGoodsAdapter.getData().get(position);
                    TTConfig.openProductDetailPage(mContext, info.mprodId, info.productId, null);
                }
            });
            RvUtils.with(this).adapter(searchGoodsAdapter).into(recyclerGoods);
        }
        mPlayer = new Player(MainHandler.get());
    }


    @Override
    protected void initToolBar() {

    }

    private void initBanner(final List<AdveriseDataInfo> list) {
        if (list == null || list.isEmpty()) {
            rlBanner.setVisibility(View.GONE);
            return;
        }
        rlBanner.setVisibility(View.VISIBLE);
        List<String> images = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            images.add(list.get(i).getPicUrl());
        }
        banner.setImageLoader(new GlideImageLoader());
        //设置图片集合
        banner.setImages(images);
        //banner设置方法全部调用完毕时最后调用
        banner.start();
        banner.setOnBannerListener(new OnBannerListener() {
            @Override
            public void OnBannerClick(int position) {
                TTAdvActivity.start(SearchActivity2.this, list.get(position).getActivityUrl());
            }
        });
    }


    @Override
    protected void initData() {
        mBasePresenter.getSearchAllList2(false, searchType);
        if (searchType == SEARCH_TYPE_SQUARE) {
            mBasePresenter.getHotProductList(false, false);
        }
    }

    @Override
    protected void registerListener() {
        tvTopicMore.setOnClickListener(this);
        tvListMore.setOnClickListener(this);
        tvVideoMore.setOnClickListener(this);
        tvGoodsMore.setOnClickListener(this);
        ivBack.setOnClickListener(this);
        ivRecording.setOnClickListener(this);
        etSearchEnter.setOnClickListener(this);
        if (searchType == SEARCH_TYPE_TOUTIAO) {
            searchVideoAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    PointPathListManage.setClickName(PointConstant.SearchResultPage.CLICK_VIDEO);
                    TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_SEARCH_RESLUT_VIDEO, mBasePresenter.getPageNo(),
                            searchVideoAdapter.getData(), position, "");
                }
            });
            searchTopicAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    PointPathListManage.setClickName(PointConstant.SearchVideoPage.CLICK_TOPIC);
                    TTTopicListActivity.start(SearchActivity2.this, searchTopicAdapter.getData().get(position).getId());
                }
            });
            listAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    LeaderboardActivity.intentStart(SearchActivity2.this, listAdapter.getData().get(position).getTopicId());
                }
            });
        } else {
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
                        TTVideoActUtils.exitAll();
                        Intent intent = new Intent(BroadcastAction.ACTION_SQUARE_SHOP_SUCCESS);
                        intent.putExtra(SearchActivity2.SHOP_RESULT_INFO, shopDetailData);
                        mActivity.sendBroadcast(intent);
                    }
                }
            });
            searchGoodsAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    ProductInfo productInfo = searchGoodsAdapter.getData().get(position);
                    TTConfig.openProductDetailPage(mContext, productInfo.mprodId, productInfo.productId, null);
                }
            });
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_searchBack) {
            onBackPressed();
        } else if (id == R.id.et_searchEnter) {
            PointPathListManage.setClickName(PointConstant.SearchVideoPage.CLICK_SEARCH);
            SearchEnterActivity.startAct(this, searchType);
        } else if (id == R.id.iv_searchList_recording) {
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
                    SharePreferenceManager.getInstance().saveSearchHistory(voiceText);
                    ivAnim.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            SearchResultActivity.startActForResult(SearchActivity2.this, voiceText, TTSearchPresenterImpl2.voiceType, searchType);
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
        } else if (id == R.id.tv_searchTopicMore) {
            PointPathListManage.setClickName(PointConstant.SearchVideoPage.CLICK_MORE_TOPIC);
            TTTopicMoreListActivity.startAct(this);
        } else if (id == R.id.tv_searchVideoMore) {
            SearchResultActivity.startActForResult(this, "", SearchResultActivity.VOICE_FLG_VIDEO_MORE, searchType);
        } else if (id == R.id.tv_searchListMore) {
            TTRankingMoreListActivity.startAct(this);
        } else if (id == R.id.tv_searchGoodsMore) {
            SearchResultActivity.startActForResult(this, "", SearchResultActivity.VOICE_FLG_GOODS_MORE, searchType);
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
    public void getSearchSuccess(SearchInfo searchInfos, boolean isMore) {
        if (searchInfos != null) {
            if (searchType == SEARCH_TYPE_TOUTIAO) {
                if (searchInfos.getVideoData() != null && searchInfos.getVideoData().getData() != null) {
                    llSearchVideo.setVisibility(View.VISIBLE);
                    searchVideoAdapter.setNewData(searchInfos.getVideoData().getData());
                } else {
                    llSearchVideo.setVisibility(View.GONE);
                }
                if (searchInfos.getHotTopicData() != null) {
                    llSearchTopic.setVisibility(View.VISIBLE);
                    searchTopicAdapter.setNewData(searchInfos.getHotTopicData());
                } else {
                    llSearchTopic.setVisibility(View.GONE);
                }
                if (searchInfos.getTopicData() != null) {
                    llSearchList.setVisibility(View.VISIBLE);
                    listAdapter.setNewData(searchInfos.getTopicData());
                } else {
                    llSearchList.setVisibility(View.GONE);
                }
            } else {
                initBanner(searchInfos.getAdveriseData());
                if (searchInfos.getUserData() != null) {
                    llSearchUser.setVisibility(View.VISIBLE);
                    searchUserAdapter.setNewData(searchInfos.getUserData());
                } else {
                    llSearchUser.setVisibility(View.GONE);
                }
                if (searchInfos.getShopData() != null) {
                    llSearchShop.setVisibility(View.VISIBLE);
                    searchShopAdapter.setNewData(searchInfos.getShopData());
                } else {
                    llSearchShop.setVisibility(View.GONE);
                }
            }
        }
    }

    @Override
    public void getFindUserInSquareSuccess(List<SearchUserResultInfo> userResultInfos) {
        if (userResultInfos != null && !userResultInfos.isEmpty()) {
            TTVideoActUtils.exitAll();
            Intent intent = new Intent(BroadcastAction.ACTION_SQUARE_USER_SUCCESS);
            intent.putExtra(USER_RESULT_INFOS, new ArrayList<>(userResultInfos));
            sendBroadcast(intent);
        } else {
            if (searchUserResultInfo != null) {
                TTConfig.gotoUserInfoAct(this, searchUserResultInfo.getUserId(), searchUserResultInfo.setPrivacy);
            }
        }
    }

    @Override
    public void getProductListSuccess(List<ProductInfo> list, boolean isMore) {
        if (list != null) {
            llSearchGoods.setVisibility(View.VISIBLE);
            List<ProductInfo> productInfos = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                if (productInfos.size() == 3) {
                    break;
                }
                productInfos.add(list.get(i));
            }
            searchGoodsAdapter.setNewData(productInfos);
        } else {
            llSearchGoods.setVisibility(View.GONE);
        }
    }

    @Override
    public void getShopTypeDescSuccess(SearchShopOpenInfo searchShopOpenInfo, boolean isMore) {

    }

    @Override
    public void getSearchReulstSuccess(SearchInfo searchHotInfo, boolean isMore, String content) {

    }

    @Override
    public void getSearchHotSuccess(ListEntity<SearchHotInfo> searchHotInfos, boolean isMore) {

    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null) {
            mPlayer.pause();
        }
    }

}
