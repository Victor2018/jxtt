package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.fragment.TTAddProductFragment;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;

public class ProductAdditionActivity extends BaseActivity<BasePresenter> {
    private String TAG = "ProductAdditionActivity";
    private final static int TITLE_EDIT_REQUEST_CODE = 66;
    public final static int TYPE_SOURCE_SHOW_WINDOW = 1;
    public final static int TYPE_SOURCE_PUBLISH_VIDEO = 2;

    private TabIndicator mTabIndicator;
    private ViewPager mViewPager;
    private TTAddProductFragment hotFragment;
    private TTAddProductFragment serviceFragment;
    private TTAddProductFragment collectFragemnt;
    private View mAddLayout;
    private View layout2;
    private RoundRectImageView mIvProductImg;
    private TextView mTvProductTitle;
    private TextView mTvPrice;
    private TextView mTvOrderEarn;
    private TextView mTvAdd;
    private ImageView mIvFollowStatus;
    private ImageView mIvServiceLabel;
    private DecimalFormat df;

    private int type;

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, ProductAdditionActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    public static void intentStart(Activity act, ProductInfo info) {
        if (act == null) return;
        Intent intent = new Intent(act, ProductAdditionActivity.class);
        intent.putExtra(Constant.INTENT_DATA_KEY, info);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    public static void intentStart(Activity act, ServiceInfo info) {
        if (act == null) return;
        Intent intent = new Intent(act, ProductAdditionActivity.class);
        intent.putExtra(Constant.INTENT_DATA_KEY, info);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    public static void intentStart(Activity act, int type) {
        if (act == null) return;
        Intent intent = new Intent(act, ProductAdditionActivity.class);
        intent.putExtra(Constant.INTENT_TYPE_KEY, type);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    public static void intentStart(Activity act, ProductInfo info, ServiceInfo serviceInfo,int type) {
        if (act == null) return;
        Intent intent = new Intent(act, ProductAdditionActivity.class);
        if (info!=null) {
            intent.putExtra(Constant.INTENT_DATA_KEY, info);
        }else if (serviceInfo!=null){
            intent.putExtra(Constant.INTENT_DATA_KEY, serviceInfo);
        }
        intent.putExtra(Constant.INTENT_TYPE_KEY, type);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }


    @Override
    protected int getLayoutId() {
        return R.layout.activity_product_addition;
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        findViewById(R.id.iv_back).setOnClickListener(this);
        mTabIndicator = findViewById(R.id.tab_indicator);
        mViewPager = findViewById(R.id.viewPager);
        mAddLayout = findViewById(R.id.add_layout);
        layout2 = findViewById(R.id.layout2);

        mIvProductImg = findViewById(R.id.iv_product_img);
        mTvProductTitle = findViewById(R.id.tv_product_title);
        mTvPrice = findViewById(R.id.tv_price);
        mTvOrderEarn = findViewById(R.id.tv_order_earn);
        mTvAdd = findViewById(R.id.tv_add);
        mIvFollowStatus = findViewById(R.id.iv_follow_status);
        mIvServiceLabel = findViewById(R.id.iv_server_label);
        mViewPager.setOffscreenPageLimit(3);
        df = new DecimalFormat("0.00");
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        Serializable data = getIntent().getSerializableExtra(Constant.INTENT_DATA_KEY);
        type = getIntent().getIntExtra(Constant.INTENT_TYPE_KEY,0);
        if (data == null) {
            mAddLayout.setVisibility(View.VISIBLE);
            layout2.setVisibility(View.GONE);
            //防止重复加载
            if (getSupportFragmentManager().getFragments() != null) {
                for (Fragment fragment : getSupportFragmentManager().getFragments()) {
                    if (fragment instanceof TTAddProductFragment) {
                        if (((TTAddProductFragment) fragment).getType() == TTAddProductFragment.TYPE_COLLECT) {
                            collectFragemnt = (TTAddProductFragment) fragment;
                        } else {
                            hotFragment = (TTAddProductFragment) fragment;
                        }
                    }
                }
            }
            if (hotFragment == null)
                hotFragment = TTAddProductFragment.newInstance(TTAddProductFragment.TYPE_HOT,type);
            if(serviceFragment == null)
                serviceFragment =  TTAddProductFragment.newInstance(TTAddProductFragment.TYPE_SERVICE,type);
            if (collectFragemnt == null)
                collectFragemnt = TTAddProductFragment.newInstance(TTAddProductFragment.TYPE_COLLECT,type);
            List<Fragment> list = new ArrayList<>();
            list.add(hotFragment);
            list.add(serviceFragment);
            list.add(collectFragemnt);

            List<CharSequence> tab_list = new ArrayList<>();
            tab_list.add("精选商品");
            tab_list.add("精选服务");
            tab_list.add("我收藏的");

            mViewPager.setAdapter(new CustomPagerAdapter(getSupportFragmentManager(), list, tab_list));
            mTabIndicator.setupWithViewPager(mViewPager);
        } else {
            mAddLayout.setVisibility(View.GONE);
            layout2.setVisibility(View.VISIBLE);
            if (data instanceof ProductInfo){
                ProductInfo info = (ProductInfo) data;
                mTvProductTitle.setText(info.productFullTitle);
                mTvPrice.setText(String.format("¥%s", df.format(TextUtils.isEmpty(info.sellPrice) ? 0.0 : Double.parseDouble(info.sellPrice))));
                mTvOrderEarn.setText(String.format("预计每单赚¥%s", df.format(info.shareProfit)));
                Glide.with(mContext).load(info.productMainImgUrl).placeholder(R.mipmap.ic_goods_place_holder).into(mIvProductImg);
            }else if (data instanceof ServiceInfo){
                ServiceInfo info = (ServiceInfo) data;
                mTvProductTitle.setText(info.goodsName);
                mTvPrice.setVisibility(!TextUtils.isEmpty(info.price) && Double.parseDouble(info.price) != 0?View.VISIBLE:View.GONE);
                mTvPrice.setText(String.format("¥%s", df.format(TextUtils.isEmpty(info.price) ? 0.0 : Double.parseDouble(info.price))));
                mTvOrderEarn.setVisibility(info.pmdAmount != 0?View.VISIBLE:View.GONE);
                mTvOrderEarn.setText(String.format("预计每单赚¥%s", df.format(info.pmdAmount)));
                mIvServiceLabel.setVisibility(View.VISIBLE);
                Glide.with(mContext).load(info.goodsImage).placeholder(R.mipmap.ic_goods_place_holder).into(mIvProductImg);
            }
            mTvAdd.setText("取消添加");
            mTvAdd.setOnClickListener(this);
            mTvAdd.setPadding((int) mContext.getResources().getDimension(R.dimen.dp_35), 0,
                    (int) mContext.getResources().getDimension(R.dimen.dp_35), 0);
        }
    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back) {
            finish();
        }else if (id == R.id.tv_add){
                DataObservable.getInstance().setData(TTPublishActivity.REMOVE_PRODUCT);
                finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }
}
