package cn.tfb.msshop.ttlibrary.ucg;

import android.content.Context;
import android.content.Intent;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentStatePagerAdapter;
import android.support.v4.view.ViewPager;
import android.util.Log;
import android.view.View;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.fragment.ChooseFileFragment;
import cn.tfb.msshop.ttlibrary.presenter.impl.ChooseFilePresenterImpl;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.widget.MyTitleBarView;
import cn.tfb.msshop.ttlibrary.widget.entity.TTChoosEvent;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;

public class TTVideoChooseActivity extends BaseActivity<BasePresenter> {
    TabIndicator tabIndicator;
    ViewPager viewPager;
    MyTitleBarView mBarView;

    private ChooseFileFragment videoFragment;
    private ChooseFileFragment picFragment;

    private TTConstant.VideoFrom videoFrom;


    public static void start(Context context,TTConstant.VideoFrom videoFrom) {
        Intent starter = new Intent(context, TTVideoChooseActivity.class);
        starter.putExtra(TTConstant.EDITER_VIDEO_TYPE,videoFrom);
        context.startActivity(starter);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_video_choose_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        videoFrom = (TTConstant.VideoFrom) getIntent().getSerializableExtra(TTConstant.EDITER_VIDEO_TYPE);
        if (videoFrom == null){
            finish();
            return;
        }
        Log.e("videoFrom",videoFrom.getExplain());
        tabIndicator = findViewById(R.id.tabIndicator);
        viewPager = findViewById(R.id.view_pager);
        mBarView = findViewById(R.id.mBar_view);

        mBarView.init("相册", "下一步", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (viewPager.getCurrentItem() == 0) {
                    videoFragment.doSelect();
                } else {
                    picFragment.doSelect();
                }
            }
        }, true, this);
        mBarView.setLeftClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                back();
            }
        });
        mBarView.setRightTvVisiblity(false);
        mBarView.setRightTvEnabed(false);
        List<Fragment> fragmentList = new ArrayList<>();
        fragmentList.add(videoFragment = ChooseFileFragment.newInstance(ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO,videoFrom));
        fragmentList.add(picFragment = ChooseFileFragment.newInstance(ChooseFilePresenterImpl.TYPE_CHOOSE_PIC,videoFrom));

        List<CharSequence> tab_list = new ArrayList<>();
        tab_list.add("视频");
        tab_list.add("图片");
        CustomPagerAdapter mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tab_list);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(fragmentList.size());
        tabIndicator.setupWithViewPager(viewPager);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if (viewPager.getAdapter() instanceof FragmentStatePagerAdapter) {
                    Fragment fg = ((FragmentStatePagerAdapter) viewPager.getAdapter()).getItem(position);
                    if (fg instanceof ChooseFileFragment) {
                        ((ChooseFileFragment) fg).getSelectSize();
                    }
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    private void back() {
        finish();
        TTUCGVideoRecordActivity.backTo(this,videoFrom);
    }

    @Override
    public void onBackPressed() {
        back();
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {
        EventBus.getDefault().register(this);
    }

    @Subscribe
    public void onEvent(TTChoosEvent event) {
        if (event.type == ChooseFilePresenterImpl.TYPE_CHOOSE_PIC) {
            mBarView.setRightTvVisiblity(true);
            mBarView.setRightTvEnabed(event.selectorSize >= 3);
        } else {
            mBarView.setRightTvVisiblity(false);
            mBarView.setRightTvEnabed(event.selectorSize >= 1);
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }
}
