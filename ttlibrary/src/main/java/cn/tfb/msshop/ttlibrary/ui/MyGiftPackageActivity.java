package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.ViewPager;
import android.text.Layout;
import android.text.TextPaint;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.widget.ToolBarView;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.fragment.MyGiftPackageFragment;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.callback.OnGetIndicatorViewAdapter;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.IPagerTitleView;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.titles.SimplePagerTitleView;

/**
 * @author XiangBill
 * @date 2019-9-19
 * @description 我的拼团页面
 * @params
 */

public class MyGiftPackageActivity extends BaseActivity<BasePresenterImpl> {

    private static final String INTENT_TYPE = "intentType";
    private List<CharSequence> tabStringList = new ArrayList<>();
    private List<Fragment> fragmentList = new ArrayList<>();
    private CustomPagerAdapter mPagerAdapter;
    private TabIndicator tabIndicator;
    private ToolBarView toolBarView;
    private ViewPager viewPager;

    private List<MySpanTitleView> spanTitleList = new ArrayList<>();

    public static void start(Context context, int intentType) {
        Intent starter = new Intent(context, MyGiftPackageActivity.class);
//        starter.putExtra(INTENT_TYPE, intentType);
        context.startActivity(starter);
    }

    @Override
    protected BasePresenterImpl createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_my_gift_package_layout;
    }

    @Override
    protected void initView() {
        initSpanTitle();
        tabIndicator = findViewById(R.id.tab_myGift);
        viewPager = findViewById(R.id.viewPager_myGift);
        tabStringList.add("我参与的");
        tabStringList.add("我发起的");
        tabStringList.add("广场开奖");
        fragmentList.add(MyGiftPackageFragment.newInstance(1));
        fragmentList.add(MyGiftPackageFragment.newInstance(2));
        fragmentList.add(MyGiftPackageFragment.newInstance(3));
        mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tabStringList);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(tabStringList.size());
        tabIndicator.setGetIndicatorViewAdapter(new OnGetIndicatorViewAdapter() {
            public IPagerTitleView getTitleView(Context context, int index) {
                return spanTitleList.get(index);
            }
        });
        tabIndicator.setupWithViewPager(viewPager);
    }

    public void refreshTab(int type, int tab) {
//        Log.e("INFO", tab + "   refreshTab  " + type);
        if (spanTitleList.size() < 3) return;
        if (type == 1) {
            spanTitleList.get(0).setTab(tab, viewPager.getCurrentItem() == (type - 1));
        } else if (type == 2) {
            spanTitleList.get(1).setTab(tab, viewPager.getCurrentItem() == (type - 1));
        } else {
            spanTitleList.get(2).setTab(tab, viewPager.getCurrentItem() == (type - 1));
        }
    }

    private void initSpanTitle() {
        for (int i = 0; i < 3; i++) {
            MySpanTitleView title1 = new MySpanTitleView(this, i + 1, 0);
            title1.setTextSize(16);
            title1.setSelectTextSize(16);
            title1.setMinWidth(ScreenUtil.dp2px(this, 70));
            title1.setNormalColor(ContextCompat.getColor(this, R.color.color_555555));
            title1.setSelectedColor(ContextCompat.getColor(this, R.color.color_ff6619));
            final int finalI = i;
            title1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    viewPager.setCurrentItem(finalI);
                }
            });
            spanTitleList.add(title1);
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {

    }

    class MySpanTitleView extends SimplePagerTitleView {
        private float mChangePercent = 0.5f;
        TextPaint paint = null;
        private int type;
        private int tab;

        public MySpanTitleView(Context context, int type, int tab) {
            super(context);
            paint = getPaint();
            this.type = type;
            this.tab = tab;
        }

        public void setTab(int tab, boolean isSelected) {
            this.tab = tab;
            setText(getSpTab(type, tab, isSelected));
        }

        public int getType() {
            return type;
        }

        @Override
        public void inLeave(int index, int totalCount, float leavePercent, boolean leftToRight) {
            paint.setFakeBoldText(true);
            if (leavePercent >= mChangePercent) {
                setText(getSpTab(type, tab, false));
                setTextColor(mNormalColor);
                setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
            } else {
                setText(getSpTab(type, tab, true));
                setTextColor(mSelectedColor);
                setTextSize(TypedValue.COMPLEX_UNIT_SP, selectTextSize);
            }
        }

        @Override
        public void onEnter(int index, int totalCount, float enterPercent, boolean leftToRight) {
            paint.setFakeBoldText(true);
            if (enterPercent >= mChangePercent) {
                setText(getSpTab(type, tab, true));
                setTextColor(mSelectedColor);
                setTextSize(TypedValue.COMPLEX_UNIT_SP, selectTextSize);
            } else {
                setText(getSpTab(type, tab, false));
                setTextColor(mNormalColor);
                setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
            }
        }

        @Override
        public void onSelected(int index, int totalCount) {
        }

        public float getChangePercent() {
            return mChangePercent;
        }

        public void setChangePercent(float changePercent) {
            mChangePercent = changePercent;
        }

        public CharSequence getSpTab(int type, int tab, boolean isSelected) {
            SpanUtils sp = new SpanUtils();
            if (type == 1) {
                sp.append("我参与的");
            } else if (type == 2) {
                sp.append("我发起的");
            } else {
                sp.append("广场开奖");
                return sp.create();
            }
            sp.append("（").setFontSize(12, true).setForegroundColor(ContextCompat.getColor(getContext(), isSelected ? R.color.color_ff6619 : R.color.color_999999)).setAlign(Layout.Alignment.ALIGN_CENTER)
                    .append(tab + "").setFontSize(12, true).setForegroundColor(ContextCompat.getColor(getContext(), isSelected ? R.color.color_ff6619 : R.color.color_999999)).setAlign(Layout.Alignment.ALIGN_CENTER)
                    .append("）").setFontSize(12, true).setForegroundColor(ContextCompat.getColor(getContext(), isSelected ? R.color.color_ff6619 : R.color.color_999999)).setAlign(Layout.Alignment.ALIGN_CENTER);
            return sp.create();
        }
    }
}
