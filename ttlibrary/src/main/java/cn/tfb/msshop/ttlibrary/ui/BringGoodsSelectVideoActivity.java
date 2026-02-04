package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.view.View;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.util.ActivityUtil;
import com.mvp.base.widget.ToolBarView;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.fragment.BringGoodsSelectVideoFragment;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;

/**
 * @author XiangBill
 * @date 2019-10-17
 * @description 选择视频页面
 * @params
 */

public class BringGoodsSelectVideoActivity extends BaseActivity<BasePresenterImpl> {

    private List<CharSequence> tabStringList = new ArrayList<>();
    private List<Fragment> fragmentList = new ArrayList<>();
    private TabIndicator tabIndicator;
    private ViewPager viewPager;
    private CustomPagerAdapter mPagerAdapter;
    private ToolBarView toolbar;
    public final static int TYPE_CHOICE = 0;
    public final static int TYPE_PUBLISH = 1;
    public final static int TYPE_COLLECT = 2;

    @Override
    protected BasePresenterImpl createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_select_video_layout;
    }

    public static void start(Activity context) {
        Intent starter = new Intent(context, BringGoodsSelectVideoActivity.class);
//        starter.putExtra(VIDEO_INFO, ttVideoInfo);
        context.startActivityForResult(starter, 10);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        toolbar = findViewById(R.id.toolBarView);
        tabIndicator = findViewById(R.id.tabIndicator_selectVideo);
        viewPager = findViewById(R.id.viewPager_selectVideo);
        tabStringList.add("精选视频");
        tabStringList.add("我发布的");
        tabStringList.add("我收藏的");
        fragmentList.add(BringGoodsSelectVideoFragment.newInstance(TYPE_CHOICE));
        fragmentList.add(BringGoodsSelectVideoFragment.newInstance(TYPE_PUBLISH));
        fragmentList.add(BringGoodsSelectVideoFragment.newInstance(TYPE_COLLECT));
        mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tabStringList);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(tabStringList.size());
        tabIndicator.setupWithViewPager(viewPager);
    }


    @Override
    protected void initToolBar() {
//        toolbar.getRightView().setText("带货攻略");
        toolbar.getRightView().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WebActivity2.newInstance(getContext(), "带货攻略", TTNetWork.getWebUrl(TTConstant.TT_TAKE_GOODS_PSP,null));
            }
        });
    }

    public void changeVideo(TTVideoInfo item) {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        bundle.putSerializable("videoItem", item);
        intent.putExtras(bundle);
        setResult(RESULT_OK, intent);
        onBackPressed();
    }

    @Override
    protected void initData() {
    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_mapVideo_back) {
            ActivityUtil.stopActivity(this);
        }
    }
}



