package cn.tfb.msshop.ttlibrary.ucg;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.StatusBarUtil;
import com.mvp.base.util.StatusBarUtils;
import com.mvp.base.util.ViewUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.BgmAdapter;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicRootEntity;
import cn.tfb.msshop.ttlibrary.fragment.BgmHotListFragment;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.impl.BGMNewPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.IBGMNewListView;
import cn.tfb.msshop.ttlibrary.widget.BgmWrapContentHeightViewPager;
import cn.tfb.msshop.ttlibrary.widget.MyTitleBarView;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;

/**
 * @author XiangBill
 * @date 2019-6-12
 * @description 选择音乐
 * @params
 */

public class TTBGMNewActivity extends BaseActivity<BGMNewPresenterImpl> implements IBGMNewListView {

    public static final int KEY_BGM_MORE = 0x875;
    public static final int KEY_SET_BGM = 0x874;
    public static final String KEY_MORE_INFO = "moreInfo";

    private View viewStatusBar;
    private View viewBgmLine;
    private EditText etBgmSearch;
    private MyTitleBarView mBarView;
    private View includeEmptyBmg;
    private TextView tvMore;
    private TextView tvAll;
    private RecyclerView recyclerBgmRecommend;
    private RecyclerView recyclerBgmMore;
    private BgmWrapContentHeightViewPager vpContent;
    private TabIndicator tabIndicator;
    private List<CharSequence> tabStringList = new ArrayList<>();
    private List<Fragment> fragmentList = new ArrayList<>();
    private CustomPagerAdapter mPagerAdapter;
    private int tabPostion;
    private BgmAdapter mAdapter;
    private BgmAdapter mAdapterMore;
    private BGMNewPresenterImpl bgmNewPresenter;

    public static void start(Activity context) {
        Intent starter = new Intent(context, TTBGMNewActivity.class);
        context.startActivityForResult(starter, KEY_SET_BGM);
        context.overridePendingTransition(R.anim.anim_bottom_in, 0);
    }

    @Override
    protected BGMNewPresenterImpl createPresenter() {
        return bgmNewPresenter;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_bgm_new_layout;
    }

    @Override
    protected void initView() {
        EventBus.getDefault().register(this);
        bgmNewPresenter = new BGMNewPresenterImpl(this);
        viewStatusBar = findViewById(R.id.view_status_bar);
        etBgmSearch = findViewById(R.id.et_bgmSearch);
        mBarView = findViewById(R.id.mBar_view_bgm);
        tabIndicator = findViewById(R.id.tabIndicator_searchBgm);
        vpContent = findViewById(R.id.viewPager_searchBgm);
        vpContent.setTouch(true);
        recyclerBgmRecommend = findViewById(R.id.recycler_bgmRecommend);
        recyclerBgmMore = findViewById(R.id.recycler_bgmMore);
        tvAll = findViewById(R.id.tv_search_bgmAll);
        tvMore = findViewById(R.id.tv_search_bgmMore);
        includeEmptyBmg = findViewById(R.id.include_empty_bmg);
        viewBgmLine = findViewById(R.id.view_bgmLine);
        tvAll.setOnClickListener(this);
        tvMore.setOnClickListener(this);
        etBgmSearch.setOnClickListener(this);

        StatusBarUtil.setTranslucentForImageViewInFragment(this, null);
        ViewUtils.FlymeSetStatusBarLightMode(this.getWindow(), false);
        TTVideoActUtils.addTTActivity(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ViewGroup.LayoutParams lp = viewStatusBar.getLayoutParams();
            lp.height = StatusBarUtils.getStatusBarHeight(this);
            viewStatusBar.setLayoutParams(lp);
        }
        mBarView.init("选择音乐", (Activity) this);
        mAdapter = new BgmAdapter(-1);
        mAdapterMore = new BgmAdapter(0);
        mAdapter.setBgmNewPresenter(bgmNewPresenter);
        mAdapterMore.setBgmNewPresenter(bgmNewPresenter);
        RvUtils.with(this).adapter(mAdapter).into(recyclerBgmRecommend);
        RvUtils.with(this).adapter(mAdapterMore).into(recyclerBgmMore);
//        mAdapter.setHeaderAndEmpty(true);
//        mAdapterMore.setHeaderAndEmpty(true);
        tabStringList.add("收藏");
        tabStringList.add("热歌榜");
        tabStringList.add("飙升榜");
        tabStringList.add("最新榜");
        fragmentList.add(BgmHotListFragment.newInstance(4));
        fragmentList.add(BgmHotListFragment.newInstance(1));
        fragmentList.add(BgmHotListFragment.newInstance(2));
        fragmentList.add(BgmHotListFragment.newInstance(3));
        mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tabStringList);
        vpContent.setAdapter(mPagerAdapter);
        vpContent.setOffscreenPageLimit(fragmentList.size());
        tabIndicator.setupWithViewPager(vpContent);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        bgmNewPresenter.getBgmList();
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.tv_search_bgmMore) {
            TTBGMMoreListActivity.start(this, 5);
        } else if (id == R.id.tv_search_bgmAll) {
            TTBGMMoreListActivity.start(this, 6);
        } else if (id == R.id.et_bgmSearch) {
            TTBGMSearchActivity.start(TTBGMNewActivity.this);
        }
    }

    private boolean isCollectRefresh;

    @Override
    protected void registerListener() {
        mBarView.setLeftClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBack();
            }
        });
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                moreAdapterPause();
                hotFragPause();
                mAdapter.itemClick(position);
            }
        });
        mAdapterMore.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                adapterPause();
                hotFragPause();
                mAdapterMore.itemClick(position);
            }
        });
        tabIndicator.setOnIndicatorChangeListener(new TabIndicator.OnIndicatorChange() {
            @Override
            public void onChange(int position) {

                BgmHotListFragment fragment = (BgmHotListFragment) fragmentList.get(tabPostion);
                if (fragment != null) {
                    if (isCollectRefresh) {
                        fragment.refreshCollect(false);
                    }
                    if (mAdapter.isPlay()) {
                    } else if (mAdapterMore.isPlay()) {
                    } else {
                        fragment.stopBgm();
                    }
                    tabPostion = position;
                }
            }
        });
        vpContent.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                tabPostion = position;
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    private void hotFragPause() {
        BgmHotListFragment bgmHotListFragment = (BgmHotListFragment) fragmentList.get(tabPostion);
        if (bgmHotListFragment != null) {
            bgmHotListFragment.pauseStatus();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == KEY_BGM_MORE) {
            if (data != null) {
                MusicEntity info = (MusicEntity) data.getSerializableExtra(KEY_MORE_INFO);
                if (info != null && !TextUtils.isEmpty(info.getLocalPath())) {
                    Intent intent = new Intent();
                    intent.putExtra("path", info.getLocalPath());
                    intent.putExtra("name", info.getName());
                    intent.putExtra("id", info.getId());
                    intent.putExtra("cover", info.getMusicLogo());
                    intent.putExtra("bean", info);
                    pushUseMusic(info.getId());
                    setResult(Activity.RESULT_OK, intent);
                    onBackPressed();
                }
            }
        }
    }

    private void pushUseMusic(int id) {
        Map params = new HashMap();
        params.put("musicId", id);
        NetWorkRequest.useMusic(mContext, params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                LogUtils.e("使用音乐上传成功");
            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }

    @Override
    public void onBackPressed() {
        onBack();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(String type) {
        if (type.equals(BroadcastAction.ACTION_BGM_COLLECT)) {
            refreshCollect(null, "");
        }
    }

    public void refreshCollect(MusicEntity musicEntity, String opType) {
        isCollectRefresh = true;
        if (fragmentList != null && !fragmentList.isEmpty()) {
            BgmHotListFragment collectFragment = (BgmHotListFragment) fragmentList.get(0);
            if (collectFragment != null) {
                collectFragment.refreshCollect(false);
            }
        }
        if (musicEntity != null) {
            List<MusicEntity> hotData = mAdapter.getData();
            for (int i = 0; i < hotData.size(); i++) {
                if (hotData.get(i).collectId != null && musicEntity.collectId != null) {
                    if (hotData.get(i).collectId.equals(musicEntity.collectId)) {
                        if (opType.equals("add")) {
                            mAdapter.getData().get(i).collectId = musicEntity.collectId;
                            mAdapter.notifyItemChanged(i);
                        } else {
                            mAdapter.getData().get(i).collectId = null;
                            mAdapter.notifyItemChanged(i);
                        }
                        break;
                    }
                }
            }
            List<MusicEntity> moreData = mAdapterMore.getData();
            for (int i = 0; i < moreData.size(); i++) {
                if (moreData.get(i).collectId != null && musicEntity.collectId != null) {
                    if (moreData.get(i).collectId.equals(musicEntity.collectId)) {
                        if (opType.equals("add")) {
                            mAdapterMore.getData().get(i).collectId = musicEntity.collectId;
                            mAdapterMore.notifyItemChanged(i);
                        } else {
                            mAdapterMore.getData().get(i).collectId = null;
                            mAdapterMore.notifyItemChanged(i);
                        }
                        break;
                    }
                }
            }
        }
    }

    private void onBack() {
        if (mAdapter != null) {
            mAdapter.pauseBgm();
        }
        if (mAdapterMore != null) {
            mAdapterMore.pauseBgm();
        }
        finish();
        overridePendingTransition(0, R.anim.anim_bottom_out);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mAdapter != null) {
            mAdapter.pauseBgm();
        }
        if (mAdapterMore != null) {
            mAdapterMore.pauseBgm();
        }
    }

    public void moreAdapterPause() {
        mAdapterMore.pauseStatus();
    }

    public void adapterPause() {
        mAdapter.pauseStatus();
    }

    public void goneLine() {
        if (viewBgmLine != null) {
            viewBgmLine.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        if (mAdapter != null) mAdapter.clear(true);
        if (mAdapterMore != null) mAdapterMore.clear(true);
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void getBgmRootListView(MusicRootEntity musicRootEntity) {
//        View emptyView = LayoutInflater.from(mActivity).inflate(R.layout.view_empty_public, recyclerBgmRecommend, false);
//        View emptyViewMore = LayoutInflater.from(mActivity).inflate(R.layout.view_empty_public, recyclerBgmMore, false);
//        ImageView ivEmpty = emptyView.findViewById(R.id.iv_empty_search);
//        ImageView ivEmptyMore = emptyViewMore.findViewById(R.id.iv_empty_search);
        if (musicRootEntity != null) {
            if (musicRootEntity.getRecs() == null || musicRootEntity.getRecs().isEmpty()) {
//                ivEmpty.setVisibility(View.GONE);
//                mAdapter.setEmptyView(emptyView);
            } else {
                mAdapter.setNewData(musicRootEntity.getRecs());
            }
            if (musicRootEntity.getOthers() == null || musicRootEntity.getOthers().isEmpty()) {
//                ivEmptyMore.setVisibility(View.GONE);
//                mAdapterMore.setEmptyView(emptyViewMore);
            } else {
                mAdapterMore.setNewData(musicRootEntity.getOthers());
            }
        } else {
//            ivEmpty.setVisibility(View.GONE);
//            ivEmptyMore.setVisibility(View.GONE);
//            mAdapter.setEmptyView(emptyView);
//            mAdapterMore.setEmptyView(emptyViewMore);
        }
    }

    @Override
    public void getMusicFavorites(MusicEntity musicEntity, int position, String opType, int searchType) {
        if (opType.equals("add")) {
            if (musicEntity != null) {
                ToastUtils.show(mActivity, "收藏成功");
                if (searchType == 0) {
                    mAdapterMore.getData().get(position).collectId = musicEntity.collectId;
                    mAdapterMore.notifyItemChanged(position);
                } else {
                    mAdapter.getData().get(position).collectId = musicEntity.collectId;
                    mAdapter.notifyItemChanged(position);
                }
                refreshCollect(null, "");
            } else {
                ToastUtils.show(mActivity, "收藏失败");
            }
        } else {
            if (musicEntity != null) {
                ToastUtils.show(mActivity, "取消成功");
                if (searchType == 0) {
                    mAdapterMore.getData().get(position).collectId = null;
                    mAdapterMore.notifyItemChanged(position);
                } else {
                    mAdapter.getData().get(position).collectId = null;
                    mAdapter.notifyItemChanged(position);
                }
                refreshCollect(null, "");
            } else {
                ToastUtils.show(mActivity, "取消失败");
            }
        }
    }

    @Override
    public void getMusicListView(List<MusicEntity> list, boolean isMore) {

    }

    @Override
    public void getMusicReulstListView(List<MusicEntity> list, boolean isMore) {

    }
}
