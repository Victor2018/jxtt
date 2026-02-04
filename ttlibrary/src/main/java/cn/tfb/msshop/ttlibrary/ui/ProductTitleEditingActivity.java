package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import java.text.DecimalFormat;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.ProductAdditionAdapter;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ProductListParm;
import cn.tfb.msshop.ttlibrary.entity.ProductListReq;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.ProductListPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.ProductListView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;

public class ProductTitleEditingActivity extends BaseActivity<BasePresenter> implements TextWatcher {
    private String TAG = "ProductTitleEditingActivity";
    private ImageView mIvBack;
    private EditText mEtShortTitle;
    private static final int SERVICE_TYPE = 1;
    private TextView tvTitle;
    private TextView mTvFullTitle, mTvTitleCount, mTvEditComplete;
    private TextView tvShort;
    private TextView tvOriginal;
    private TextView tvOriginalPrompt;
    private ProductInfo mProductInfo;
    private ServiceInfo serviceInfo;
    private int type;// 1 服务 默认 0 = 商品

    public static void intentStart(Activity act, ProductInfo info) {
        if (act == null) return;
        Intent intent = new Intent(act, ProductTitleEditingActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable(Constant.INTENT_DATA_KEY, info);
        intent.putExtras(bundle);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    public static void intentStart(Activity act, ServiceInfo info) {
        if (act == null) return;
        Intent intent = new Intent(act, ProductTitleEditingActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable(Constant.INTENT_DATA_KEY, info);
        bundle.putInt(Constant.INTENT_TYPE_KEY, SERVICE_TYPE);
        intent.putExtras(bundle);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_product_title_editing;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_my_follow);
        initialize();
    }

    @Override
    protected void onResume() {
        super.onResume();
        initDatas();
    }

    private void initialize() {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this, true, true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mIvBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_productTitle);
        mTvFullTitle = findViewById(R.id.tv_full_title);
        mEtShortTitle = findViewById(R.id.et_short_title);
        mTvTitleCount = findViewById(R.id.tv_title_count);
        mTvEditComplete = findViewById(R.id.tv_edit_complete);
        tvOriginal = findViewById(R.id.tv_productTitle_original);
        tvShort = findViewById(R.id.tv_productTitle_short);
        tvOriginalPrompt= findViewById(R.id.tv_productTitle_originalPrompt);
        mIvBack.setOnClickListener(this);
        mTvEditComplete.setOnClickListener(this);

        mEtShortTitle.addTextChangedListener(this);
    }

    private void initDatas() {
        Intent intent = getIntent();
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                type = bundle.getInt(Constant.INTENT_TYPE_KEY);
                //精選服務
                if (type == SERVICE_TYPE) {
                    tvTitle.setText("编辑服务标题");
                    tvOriginal.setText("服务原标题");
                    tvShort.setText("服务短标题");
                    mEtShortTitle.setHint("请输入服务短标题");
                    tvOriginalPrompt.setText("（不可编辑：此标题将用于服务详情及订单等页面展示）");
                    serviceInfo = (ServiceInfo) bundle.getSerializable(Constant.INTENT_DATA_KEY);
                    if (serviceInfo != null) {
                        mTvFullTitle.setText(serviceInfo.goodsName);
                        String shortTitle = serviceInfo.productShortTitle;
                        if (TextUtils.isEmpty(serviceInfo.productShortTitle)) {
                            if (!TextUtils.isEmpty(serviceInfo.goodsName)) {
                                shortTitle = serviceInfo.goodsName.length() > 10 ?
                                        serviceInfo.goodsName.substring(0, 10) : serviceInfo.goodsName;
                            }
                        }
                        mEtShortTitle.setText(shortTitle);
                    }
                } else {//默认是商品
                    tvTitle.setText("编辑商品标题");
                    tvOriginal.setText("商品原标题");
                    mEtShortTitle.setHint("请输入商品短标题");
                    tvShort.setText("商品短标题");
                    tvOriginalPrompt.setText("(不可编辑：此标题将用于商品详情及订单等页面展示)");
//                    if (bundle.containsKey(Constant.INTENT_DATA_KEY)) {
                    mProductInfo = (ProductInfo) bundle.getSerializable(Constant.INTENT_DATA_KEY);
                    if (mProductInfo != null) {
                        mTvFullTitle.setText(mProductInfo.productFullTitle);
                        String shortTitle = mProductInfo.productShortTitle;
                        if (TextUtils.isEmpty(mProductInfo.productShortTitle)) {
                            if (!TextUtils.isEmpty(mProductInfo.productFullTitle)) {
                                shortTitle = mProductInfo.productFullTitle.length() > 10 ? mProductInfo.productFullTitle.substring(0, 10) : mProductInfo.productFullTitle;
                            }
                        }
                        mEtShortTitle.setText(shortTitle);
                    }
                }
//                }
            }
        }
    }


    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected void initView() {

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

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back) {
            finish();
        } else if (id == R.id.tv_edit_complete) {
            String shortTitle = mEtShortTitle.getText().toString();
            if (TextUtils.isEmpty(shortTitle)) {
                ToastUtils.show(this, "请输入短标题！");
                return;
            }
            Intent intent = new Intent();
            Bundle bundle = new Bundle();
            try {
                if (type == 1) {
                    if (serviceInfo != null) {
                        serviceInfo.productShortTitle = shortTitle;
                        bundle.putSerializable(Constant.INTENT_DATA_KEY, serviceInfo);
                        intent.putExtras(bundle);
                        setResult(RESULT_OK, intent);
                        TTVideoActUtils.exitForName(ProductAdditionActivity.class);
                        finish();
                        DataObservable.getInstance().setData(serviceInfo);
                    }
                } else {
                    if (mProductInfo != null) {
                        mProductInfo.productShortTitle = shortTitle;
                        DecimalFormat df = new DecimalFormat("0.00");
                        mProductInfo.sellPrice = df.format(Double.parseDouble(mProductInfo.sellPrice));
                        bundle.putSerializable(Constant.INTENT_DATA_KEY, mProductInfo);
                        intent.putExtras(bundle);
                        setResult(RESULT_OK, intent);
                        TTVideoActUtils.exitForName(ProductAdditionActivity.class);
                        finish();
                        DataObservable.getInstance().setData(mProductInfo);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        if (s != null) {
            int titleLength = s.length();
            mTvTitleCount.setText(String.format("%d/10", titleLength));
            mTvEditComplete.setEnabled(titleLength > 0);
            mTvEditComplete.setBackgroundResource(titleLength > 0 ? R.drawable.btn_editing_title_focused : R.drawable.btn_editing_title_normal);
        }
    }

    @Override
    public void afterTextChanged(Editable s) {

    }
}
