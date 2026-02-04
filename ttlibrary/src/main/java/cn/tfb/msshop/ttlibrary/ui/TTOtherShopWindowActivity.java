package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTOtherShopWindowAdapter;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTShopWindowPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTShopWindowView;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author AJY
 * @date 2019/11/13
 * @description
 */
public class TTOtherShopWindowActivity extends BaseActivity<TTShopWindowPresenterImpl> implements ITTShopWindowView {
    private RelativeLayout mTitleLayout;
    private ImageView mIvBack;
    private TextView mTvRight;
    private ImageView mIvPic;
    private TextView mTvName;
    private TextView mTvShopNum;
    private RecyclerView mShopRecycler;
    private StatusLayout mStatusLayout;

    private TTOtherShopWindowAdapter mAdapter;

    private TTShopWindowInfo info;

    private int followUserId;

    public static void start(Context context,int userId) {
        Intent starter = new Intent(context, TTOtherShopWindowActivity.class);
        starter.putExtra("data",userId);
        context.startActivity(starter);
    }

    public static void start(Context context,int userId,TTShopWindowInfo info){
        Intent starter = new Intent(context, TTOtherShopWindowActivity.class);
        starter.putExtra("data",userId);
        starter.putExtra("data1",info);
        context.startActivity(starter);
    }


    @Override
    protected TTShopWindowPresenterImpl createPresenter() {
        return new TTShopWindowPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_other_shop_window_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.setTranslucentBar(this,true,false);
        StatusBarUtil.replaceStatusBarHeight(this,findViewById(R.id.status_bar));
        mTitleLayout = findViewById(R.id.title_layout);
        mIvBack = findViewById(R.id.iv_back);
        mTvRight = findViewById(R.id.tv_right);
        mIvPic = findViewById(R.id.iv_pic);
        mTvName = findViewById(R.id.tv_name);
        mTvShopNum = findViewById(R.id.tv_shop_num);
        mShopRecycler = findViewById(R.id.shop_recycler);
        mStatusLayout = findViewById(R.id.status_layout);

        mIvBack.setOnClickListener(this);
        mTvRight.setOnClickListener(this);
        mIvPic.setOnClickListener(this);

        followUserId = getIntent().getIntExtra("data",0);
        info = getIntent().getParcelableExtra("data1");
        if (followUserId == 0){
            finish();
        }
        if (info!=null){
            setUserData();
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mTvShopNum.setText(String.format(getString(R.string.tt_string_shop_window_goods_num),0));
        mAdapter = new TTOtherShopWindowAdapter();
        mAdapter.setEnableLoadMore(true);
        RvUtils.with(this).adapter(mAdapter).into(mShopRecycler);
        if (followUserId != 0) {
            mStatusLayout.setStatus(StatusLayout.LOADING);
            if (info == null) {
                mBasePresenter.getShopWindowInfo(followUserId + "", false);
            }
            mBasePresenter.getShopWindowProductList(followUserId+"",false);
        }

    }

    @Override
    protected void registerListener() {
        if (mAdapter!=null) {
            mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                @Override
                public void onLoadMoreRequested() {
                    mBasePresenter.getShopWindowProductList(followUserId+"",false);
                }
            }, mShopRecycler);
            mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    TTShopWindowProductInfo info = mAdapter.getData().get(position);
                    clickProduct(info);
                }
            });

            mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                    int id = view.getId();
                    TTShopWindowProductInfo info = mAdapter.getData().get(position);
                    if (id == R.id.btn_buy){
                       clickProduct(info);
                    }
                }
            });
        }
    }

    private void clickProduct(TTShopWindowProductInfo info){
        if (info == null) return;
        if (info.relResTyp == 0) {
            TTConfig.openProductDetailPage(TTOtherShopWindowActivity.this, info.mproId, info.relResId, "6_" + info.id);
        }else if (info.relResTyp == 1){
            TTConfig.openWebView(TTOtherShopWindowActivity.this,TTNetWork.urlAddUserLoginInfo(info.relResUrl));
        }
    }


    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back){
            finish();
        }else if (id == R.id.tv_right){
            TopicShareDialog dialog = new TopicShareDialog();
            dialog.setUserId(followUserId+"");
            dialog.setShopWindowInfo(info);
            dialog.show(getSupportFragmentManager(),TopicShareDialog.SHARE_SHOP_WINDOW);
        }
    }

    private void showNetError(){
        if (mStatusLayout == null) return;
        TextView tv = mStatusLayout.getNetErrorView().findViewById(R.id.error_msg);
        tv.setText("网络开小差了，请点击刷新重试！");
        mStatusLayout.setNetErrorViewClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mBasePresenter.getShopWindowProductList(followUserId+"",false);
            }
        });
    }

    private void showEmpty(){
        if (mStatusLayout == null) return;
        mStatusLayout.setEmptyViewClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mBasePresenter.getShopWindowProductList(followUserId+"",false);
            }
        });
        mStatusLayout.setStatus(StatusLayout.EMPTY);
    }


    private void setUserData(){
        Glide.with(this).load(info.logo)
                .placeholder(R.mipmap.tt_icon_base_user_pic)
                .transform(new GlideCircleTransform(this))
                .crossFade().into(mIvPic);
        String userName = info.windowNickName;
        if (!TextUtils.isEmpty(userName)) {
            userName = userName.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            if (userName.length()>12){
                userName = userName.substring(0,12)+"...";
            }
        }
        mTvName.setText(userName);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    public void onShopWindowInfo(TTShopWindowInfo info) {
        if (info != null){
            this.info = info;
            setUserData();
        }
    }

    @Override
    public void onShopWindowInfoFail() {

    }

    @Override
    public void onProductList(ListEntity<TTShopWindowProductInfo> entity, boolean isMore) {
        if (isMore){
            if (entity == null || entity.data == null || entity.data.size()<20){
                mAdapter.loadMoreEnd();
            }else{
                mAdapter.loadMoreComplete();
            }
            if (entity!=null && entity.data!=null && entity.data.size()>0) {
                mAdapter.addData(entity.data);
            }
        }else{
            if (entity!=null){
                mTvShopNum.setText(String.format(getString(R.string.tt_string_shop_window_goods_num),entity.countNum));
            }
            if (entity == null || entity.data == null || entity.data.size()<1){
                showEmpty();
            }else{
                mAdapter.setNewData(entity.data);
                mStatusLayout.setStatus(StatusLayout.CONTENT);
                if (entity.data.size()<20){
                    mAdapter.loadMoreEnd();
                }else{
                    mAdapter.disableLoadMoreIfNotFullPage();
                }
            }
        }
    }

    @Override
    public void onProductListFail(boolean isMore) {
        if (isMore){
            mAdapter.loadMoreFail();
        }else{
            showNetError();
        }
    }


    @Override
    public void onModifyName() {

    }

    @Override
    public void onModifyNameFail() {

    }

    @Override
    public void onAddProduct(TTShopWindowProductInfo info) {

    }

    @Override
    public void onDelProduct() {

    }
}
