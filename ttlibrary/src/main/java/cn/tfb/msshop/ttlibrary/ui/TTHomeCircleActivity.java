package cn.tfb.msshop.ttlibrary.ui;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.ViewPager;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.fragment.TTHomeTownDynamicFragment;
import cn.tfb.msshop.ttlibrary.fragment.TTHomeTownPeopleFragment;
import cn.tfb.msshop.ttlibrary.ui.addressbook.TTInviteFriendsActivity;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.widget.ControlDrawableTextView;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.callback.OnGetIndicatorViewAdapter;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.IPagerTitleView;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.titles.TTCustomTitleView;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public class TTHomeCircleActivity extends BaseActivity {

    private static final String[] TAB_NAME = {"家乡人","家乡动态"};

    private View mStatusBar;
    private ImageView mIvBack;
    private ImageView mIvRight;
    private TextView mIvHomeName;
    private TextView mTvCountNum;
    private ControlDrawableTextView mTvHomeHotPeople;
    private TabIndicator mTabIndicator;
    private ViewPager mViewPager;

    private TTHomeTownPeopleFragment peopleFragment;
    private TTHomeTownDynamicFragment dynamicFragment;

    private int homeTownPeopleNum;


    public static void start(Context context) {
        Intent starter = new Intent(context, TTHomeCircleActivity.class);
        context.startActivity(starter);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_home_town_circle_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.setTranslucentBar(this,true,false);
        mStatusBar = findViewById(R.id.status_bar);
        StatusBarUtil.replaceStatusBarHeight(this,mStatusBar);
        mIvBack = findViewById(R.id.iv_back);
        mIvRight = findViewById(R.id.iv_right);
        mIvHomeName = findViewById(R.id.iv_home_name);
        mTvCountNum = findViewById(R.id.tv_count_num);
        mTvHomeHotPeople = findViewById(R.id.tv_home_hot_people);
        mTabIndicator = findViewById(R.id.tab_indicator);
        mViewPager = findViewById(R.id.view_pager);

        mIvBack.setOnClickListener(this);
        mIvRight.setOnClickListener(this);
        mTvHomeHotPeople.setOnClickListener(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof TTHomeTownPeopleFragment){
                peopleFragment = (TTHomeTownPeopleFragment) fragment;
            }
            if (fragment instanceof TTHomeTownDynamicFragment){
                dynamicFragment = (TTHomeTownDynamicFragment) fragment;
            }
        }

        if (peopleFragment == null) peopleFragment = new TTHomeTownPeopleFragment();
        if (dynamicFragment == null) dynamicFragment = new TTHomeTownDynamicFragment();
        List<Fragment> list = new ArrayList<>();
        list.add(peopleFragment);
        list.add(dynamicFragment);
        mViewPager.setAdapter(new CustomPagerAdapter(getSupportFragmentManager(),list, Arrays.<CharSequence>asList(TAB_NAME)));

        //自定义tab title
        mTabIndicator.setGetIndicatorViewAdapter(new OnGetIndicatorViewAdapter(){
            @Override
            public IPagerTitleView getTitleView(final Context context, final int index) {
                TTCustomTitleView view = new TTCustomTitleView(context);
                view.setLayout(R.layout.tt_custom_title_home_circle_layout);
                view.setTextId(R.id.title_tv);
                view.setText(TAB_NAME[index]);
                view.findViewById(R.id.title_label).setVisibility(index == 0?View.VISIBLE:View.GONE);
                view.setOnTitleSelectListener(new TTCustomTitleView.OnTitleSelectListener() {
                    @Override
                    public void onSelect(View view, boolean isSelect) {
                        TextView tv = view.findViewById(R.id.title_tv);
                        if (tv!=null){
                            tv.setTypeface(isSelect?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
                            tv.setTextColor(ContextCompat.getColor(context,isSelect?R.color.color_222222:R.color.color_666666));
                        }
                    }
                });
                view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mViewPager.setCurrentItem(index);
                    }
                });
                return view;
            }
        });
        if (TTConfig.userAccount!=null && TTConfig.userAccount.getHeadlineHomeAddress()!=null) {
            String address = TTConfig.userAccount.getHeadlineHomeAddress().city+""+TTConfig.userAccount.getHeadlineHomeAddress().town;
            if (TextUtils.isEmpty(address)) address = "";
            if (address.length()>12)
                address = address.substring(0,12)+"...";
            mIvHomeName.setText(address);
        }
        mTvCountNum.setText(String.format(getString(R.string.tt_string_town_people_num),0));

        mTabIndicator.setupWithViewPager(mViewPager);
        mTabIndicator.refresh();
    }

    @Override
    protected void registerListener() {
    }

    public void updatePeoPleNum(int num){
        homeTownPeopleNum = num;
        mTvCountNum.setText(String.format(getString(R.string.tt_string_town_people_num),homeTownPeopleNum));
    }


    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back){
            finish();
        }else if (id == R.id.iv_right){
            TTInviteFriendsActivity.gotoInviteFriendsAct(this,homeTownPeopleNum);
        }else if (id == R.id.tv_home_hot_people){
            HometownRedListActivity.intentStart(this);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }
}
