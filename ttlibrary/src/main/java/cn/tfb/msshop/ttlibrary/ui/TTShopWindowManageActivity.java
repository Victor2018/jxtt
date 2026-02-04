package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.ui.BaseView;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;
import java.util.Locale;
import java.util.Observable;
import java.util.Observer;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTProductAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TTShopWindowProductAdapter;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTShopWindowPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTShopWindowView;
import cn.tfb.msshop.ttlibrary.widget.ControlDrawableTextView;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

/**
 * @author AJY
 * @date 2019/11/13
 * @description
 */
public class TTShopWindowManageActivity extends BaseActivity<TTShopWindowPresenterImpl> implements ITTShopWindowView,Observer {
    private ImageView mIvBack;
    private TextView mTvRight;
    private SmartRefreshLayout mSmartRefresh;
    private StatusLayout mStatusLayout;
    private RecyclerView mRecyclerView;

    private TTShopWindowProductAdapter mAdapter;
    private RelativeLayout mRlEditBottom;
    private ControlDrawableTextView mTvSelectCount;
    private Button mBtnDel;
    private LoadMoreView mLoadMoreView;
    private Button mBtnAdd;


    public static void start(Context context) {
        Intent starter = new Intent(context, TTShopWindowManageActivity.class);
        context.startActivity(starter);
    }


    @Override
    protected TTShopWindowPresenterImpl createPresenter() {
        return new TTShopWindowPresenterImpl(this);

    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_shop_window_manage_layout;
    }

    @Override
    protected void initView() {
        DataObservable.getInstance().addObserver(this);
        TTVideoActUtils.addTTActivity(this);
        mIvBack = findViewById(R.id.iv_back);
        mTvRight = findViewById(R.id.tv_right);
        mSmartRefresh = findViewById(R.id.smart_refresh);
        mStatusLayout = findViewById(R.id.status_layout);
        mRecyclerView = findViewById(R.id.recycler_view);

        mRlEditBottom = findViewById(R.id.rl_edit_bottom);
        mTvSelectCount = findViewById(R.id.tv_select_count);
        mBtnDel = findViewById(R.id.btn_del);
        mBtnAdd = findViewById(R.id.btn_add);

        mTvSelectCount.setOnClickListener(this);
        mIvBack.setOnClickListener(this);
        mTvRight.setOnClickListener(this);
        mBtnDel.setOnClickListener(this);
        mBtnAdd.setOnClickListener(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mStatusLayout.setStatus(StatusLayout.LOADING);
        mAdapter = new TTShopWindowProductAdapter(mRecyclerView);
        mAdapter.setEnableLoadMore(true);
        RvUtils.with(this).adapter(mAdapter).into(mRecyclerView);
//        mAdapter.setEmptyView(R.layout.tt_base_view_empty_layout,mRecyclerView);
        ((SimpleItemAnimator) mRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        mBasePresenter.getShopWindowProductList(TTConfig.getUserId(),false);
    }

    private void showEmptyLayout(){
        mBtnAdd.setVisibility(View.GONE);
        if (mStatusLayout == null) return;
        ImageView iv = mStatusLayout.getEmptyView().findViewById(R.id.empty_img);
        TextView tv = mStatusLayout.getEmptyView().findViewById(R.id.empty_tv);
        Button btn = mStatusLayout.getEmptyView().findViewById(R.id.empty_btn);

        iv.setImageResource(R.mipmap.tt_img_empty_shop_window);
        tv.setText("橱窗还没有商品/服务，快去添加吧");
        btn.setText("去添加");
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ProductAdditionActivity.intentStart(TTShopWindowManageActivity.this,ProductAdditionActivity.TYPE_SOURCE_SHOW_WINDOW);
            }
        });
        mStatusLayout.setStatus(StatusLayout.EMPTY);
    }

    @Override
    protected void registerListener() {
        mRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE){
                    if (!mAdapter.isEdit())
                    mBtnAdd.setVisibility(View.VISIBLE);
                }else{
                    mBtnAdd.setVisibility(View.GONE);
                }
            }
        });

        if (mAdapter!=null) {
            mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                @Override
                public void onLoadMoreRequested() {
                    mBasePresenter.getShopWindowProductList(TTConfig.getUserId(),true);
                }
            },mRecyclerView);

            mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    if (mAdapter.isEdit()){
                        mAdapter.selectItem(position);
                        setAllSelect(mAdapter.isSelectAll());
                    }else{
                        TTShopWindowProductInfo info = mAdapter.getData().get(position);
                        if (info.relResTyp == 1){
                            TTConfig.openWebView(TTShopWindowManageActivity.this,TTNetWork.urlAddUserLoginInfo(info.relResUrl));
                        }else {
                            TTConfig.openProductDetailPage(TTShopWindowManageActivity.this,info.mproId,info.relResId ,"6_"+info.id);
                        }
                    }
                }
            });
            mLoadMoreView = new LoadMoreView() {
                @Override
                public int getLayoutId() {
                    return R.layout.tt_shop_window_product_load_more_layout;
                }

                @Override
                protected int getLoadingViewId() {
                    return R.id.load_more_loading_view;
                }

                @Override
                protected int getLoadFailViewId() {
                    return R.id.load_more_load_fail_view;
                }

                @Override
                protected int getLoadEndViewId() {
                    return R.id.load_more_load_end_view;
                }
            };
            mAdapter.setLoadMoreView(mLoadMoreView);
        }
        mSmartRefresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getShopWindowProductList(TTConfig.getUserId(),false);
            }
        });
        mStatusLayout.setLoadingViewClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEmptyLayout();
            }
        });

    }


    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back){
            finish();
        }else if (id == R.id.tv_right){
            toggleEdit();
        }else if (id == R.id.btn_del){
            if (mAdapter.getSelectCount() == 0){
                toast("请选择商品/服务");
                return;
            }
            if (mAdapter != null && mAdapter.getSelectCount()>0) {
//                mBasePresenter.delProduct(mAdapter.getSelectListId());
                showDelDialog();
            }
        }else if (id == R.id.tv_select_count){
            if (mAdapter!=null){
                if (mTvSelectCount.isSelected()){
                    mAdapter.clearAll();
                }else{
                    mAdapter.selectAll();
                }
                setAllSelect(mAdapter.isSelectAll());
            }
        }else if (id == R.id.btn_add){
            ProductAdditionActivity.intentStart(TTShopWindowManageActivity.this,ProductAdditionActivity.TYPE_SOURCE_SHOW_WINDOW);
        }
    }

    private void toggleEdit(){
        if (mAdapter!=null){
            mAdapter.toggleEdit();
            mTvRight.setText(mAdapter.isEdit()?"确定":"编辑");
            mTvRight.setTextColor(ContextCompat.getColor(this,mAdapter.isEdit()?R.color.color_FF513A:R.color.black));
            mRlEditBottom.setVisibility(mAdapter.isEdit()?View.VISIBLE:View.GONE);
            mSmartRefresh.setEnableRefresh(!mAdapter.isEdit());
            mBtnAdd.setVisibility(mAdapter.isEdit()?View.GONE:View.VISIBLE);
            setAllSelect(mAdapter.isSelectAll());
//                mAdapter.setEnableLoadMore(!mAdapter.isEdit());
        }
    }

    private void showDelDialog(){
        final TTMsgDialog msgDialog = new TTMsgDialog();
        msgDialog.setMsg("是否确定删除").setConfirmClick("确定", new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                mBasePresenter.delProduct(mAdapter.getSelectListId());
                msgDialog.dismiss();
            }
        });
        msgDialog.show(getSupportFragmentManager(),"TTMsgDialog");
    }

    private void setAllSelect(boolean allSelect){
        mTvSelectCount.setText(String.format(getString(R.string.tt_string_shop_window_select_all),mAdapter.getSelectCount()));
        mTvSelectCount.setSelected(allSelect);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        DataObservable.getInstance().deleteObserver(this);
    }

    @Override
    public void onShopWindowInfo(TTShopWindowInfo info) {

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
            mSmartRefresh.finishRefresh();
            if (entity == null || entity.data == null || entity.data.size()<1){
                showEmptyLayout();
                mSmartRefresh.setEnableRefresh(false);
                mTvRight.setVisibility(View.GONE);
            }else{
                mAdapter.setNewData(entity.data);
                mStatusLayout.setStatus(StatusLayout.CONTENT);
                if (entity.data.size()<20){
                    mAdapter.loadMoreEnd();
                }else{
                    mAdapter.disableLoadMoreIfNotFullPage();
                }
                mBtnAdd.setVisibility(View.VISIBLE);
                mTvRight.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onProductListFail(boolean isMore) {
        if (isMore){
            mAdapter.loadMoreFail();
        }else{
            mSmartRefresh.finishRefresh();
            mAdapter.setNewData(null);
            mStatusLayout.setStatus(StatusLayout.NET_ERROR);
            mTvRight.setVisibility(View.GONE);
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
        if (mStatusLayout.getStatus() !=StatusLayout.CONTENT) {
            mStatusLayout.setStatus(StatusLayout.CONTENT);
        }
        mBtnAdd.setVisibility(View.VISIBLE);
        mTvRight.setVisibility(View.VISIBLE);
        mAdapter.addData(0,info);
        mRecyclerView.scrollToPosition(0);
    }

    @Override
    public void onDelProduct() {
        mAdapter.delSelect();
        setAllSelect(mAdapter.isSelectAll());
        if (mAdapter.getData().size() == 0){
            if (mLoadMoreView!=null && mLoadMoreView.getLoadMoreStatus() == LoadMoreView.STATUS_END){
                mTvRight.setVisibility(View.GONE);
                toggleEdit();
                showEmptyLayout();
            }else {
                mBasePresenter.getShopWindowProductList(TTConfig.getUserId(), false);
            }
        }
    }

    @Override
    public void update(Observable o, Object data) {
        if (data instanceof ProductInfo) {
            ProductInfo product = (ProductInfo) data;
            TTShopWindowProductInfo info = new TTShopWindowProductInfo();
            info.mproId = product.mprodId;
            info.relResUrl = product.viewProductUrl;
            info.relResShortTitle = product.productShortTitle;
            info.pmdAmount = product.shareProfit;
            info.mproMallPrice = product.sellPrice;
            info.relMainPic = product.productMainImgUrl;
            info.relResIsShelf = product.isInShelf;
            info.relResTitle = product.productFullTitle;
            info.isDel = 0;
            info.userId = TTConfig.getUserIdInt();
            info.relResId = product.productId;
            info.relResTyp = 0;
            if (mBasePresenter!=null)
                mBasePresenter.addProduct(info);
        }
        if (data instanceof ServiceInfo){
            ServiceInfo service = (ServiceInfo) data;
            TTShopWindowProductInfo info = new TTShopWindowProductInfo();
            info.mproId = service.id;
            info.relResUrl = service.serviceUrl;
            info.relResShortTitle = service.productShortTitle;
            info.pmdAmount = service.pmdAmount;
            info.mproMallPrice = service.price;
            info.relMainPic = service.goodsImage;
            info.relResIsShelf = service.marketStatus == 0?1:0;
            info.relResTitle = service.goodsName;
            info.isDel = 0;
            info.userId = TTConfig.getUserIdInt();
            info.relResId = service.id;
            info.relResTyp = 1;
            if (mBasePresenter!=null)
                mBasePresenter.addProduct(info);
        }
    }
}
