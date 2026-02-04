package cn.tfb.msshop.ttlibrary.ui;

import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.mvp.base.activity.BaseActivity;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.fragment.VideoLibFragment;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTVideoLibPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.AnimationUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTVideoLibView;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;

/**
 * @author XiangBill
 * @date 2019-5-7
 * @description 視頻庫頁面
 * @params
 */

public class VideoLibActivity extends BaseActivity<TTVideoLibPresenterImpl> implements ITTVideoLibView {

    private TabIndicator tabIndicator;
    private LinearLayout llWatermark;
    private ViewPager viewPager;
    private ImageView ivGuide;
    private View includeEmpty;
    private List<CharSequence> tabStringList = new ArrayList<>();
    private List<Fragment> fragmentList = new ArrayList<>();
    private CustomPagerAdapter mPagerAdapter;
    private VideoLibListInfo videoLibListInfo;

    @Override
    protected TTVideoLibPresenterImpl createPresenter() {
        return new TTVideoLibPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_video_lib;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        includeEmpty = findViewById(R.id.include_empty);
        llWatermark = findViewById(R.id.ll_videoLib_watermark);
        tabIndicator = findViewById(R.id.tabIndicator_videoLib);
        viewPager = findViewById(R.id.viewPager_videoLib);
        ivGuide = findViewById(R.id.iv_videoLib_guide);
        if (SharePreferenceManager.getInstance().getVideoLibGuide()) {
            ivGuide.setVisibility(View.VISIBLE);
        } else {
            ivGuide.setVisibility(View.GONE);
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    protected void initData() {
        mBasePresenter.postVideoLibList(false);
    }

    @Override
    protected void registerListener() {
        ivGuide.setOnClickListener(this);
        llWatermark.setOnClickListener(this);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    public void showDeleteWatermark() {
        if (videoLibListInfo != null && videoLibListInfo.getDybtn() == 1) {
            AnimationUtil.showFABAnimation(mActivity, llWatermark);
        }
    }

    public void hideDeleteWatermark() {
        AnimationUtil.hideFABAnimation(mActivity, llWatermark);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ll_videoLib_watermark) {
            VideoRemoveWatermarkActivity.startAct(this);
        } else if (id == R.id.iv_videoLib_guide) {
            ivGuide.setVisibility(View.GONE);
            SharePreferenceManager.getInstance().putVideoLibGuide(false);
        }
    }

    @Override
    public void videoWatermarkSuccess(String videoUrl) {

    }

    @Override
    public void videoLibListSuccess(VideoLibListInfo videoLibListInfo, boolean isMore) {
        if (videoLibListInfo != null && videoLibListInfo.getTags() != null) {
            this.videoLibListInfo = videoLibListInfo;
            for (int i = 0; i < videoLibListInfo.getTags().size(); i++) {
                tabStringList.add(videoLibListInfo.getTags().get(i).getName());
                fragmentList.add(VideoLibFragment.newInstance(videoLibListInfo.getTags().get(i).getId(), videoLibListInfo.getUseLimit()));
            }
            mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tabStringList);
            viewPager.setAdapter(mPagerAdapter);
            viewPager.setOffscreenPageLimit(tabStringList.size());
            tabIndicator.setupWithViewPager(viewPager);
            llWatermark.setVisibility(videoLibListInfo.getDybtn() == 1 ? View.VISIBLE : View.GONE);
        } else {
            includeEmpty.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void videoLibTabListSuccess(VideoLibListInfo videoLibListInfo, boolean isMore) {

    }
}
