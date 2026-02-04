package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ScorerInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTScorerPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.view.ITTScorerView;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;
import cn.tfb.msshop.ttlibrary.widget.TTAddStationDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

public class TTScorerActivity extends BaseActivity<TTScorerPresenterImpl> implements ITTScorerView {

    private RecyclerView recyclerView;
    private SmartRefreshLayout refreshLayout;
    private ProgressActivity progressLayout;

    private MScorerAdapter mAdapter = new MScorerAdapter();

    public static void start(Context context) {
        Intent starter = new Intent(context, TTScorerActivity.class);
        context.startActivity(starter);
    }

    @Override
    protected TTScorerPresenterImpl createPresenter() {
        return new TTScorerPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_scorer_layout;
    }

    @Override
    protected void initView() {
        recyclerView =  findViewById(R.id.recycler_view);
        refreshLayout = findViewById(R.id.refresh_layout);
        progressLayout = findViewById(R.id.progress_layout);
        findViewById(R.id.add_layout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new TTAddStationDialog().setOnAddListener(new TTAddStationDialog.OnAddListener() {
                    @Override
                    public void addSuccess() {
                        if (mAdapter.getData().size()<1){
                            progressLayout.showLoading();
                        }
                        mBasePresenter.getScorerList(true);
                    }
                }).show(getSupportFragmentManager(),"addStationDialog");
            }
        });
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getScorerList(true);
            }
        });
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        RvUtils.with(this).adapter(mAdapter).into(recyclerView);
        progressLayout.showLoading();
        mBasePresenter.getScorerList(false);
    }

    @Override
    protected void registerListener() {
    }

    @Override
    public void getRegistrarListSuccess(List<ScorerInfo> list) {
        refreshLayout.finishRefresh(true);
        if (list == null || list.size()<1){
            progressLayout.showEmpty(null,"","暂无记录员");
        }else{
            progressLayout.showContent();
        }
        mAdapter.setNewData(list);
    }

    @Override
    public void getRegistrarListError() {
    }

    @Override
    public void delRegistrarSuccess(int id) {
        mAdapter.delForId(id);
        if (mAdapter.getData().size()<1){
            progressLayout.showEmpty(null,"","暂无记录员");
        }
        mBasePresenter.getScorerList(true);
    }

    public void showDelDialog(final int id){
        final TTMsgDialog delDialog = new TTMsgDialog();
        delDialog.setMsg("确定删除此记录员吗？");
        delDialog.setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                delDialog.dismiss();
                mBasePresenter.delRegistrar(id);
            }
        });
        delDialog.show(getSupportFragmentManager(),"delRegistrarDialog");
    }

    class MScorerAdapter extends BaseQuickAdapter<ScorerInfo,BaseViewHolder> {

        MScorerAdapter() {
            super(R.layout.tt_item_scorer_view);
            setOnItemChildClickListener(new OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                    showDelDialog(mAdapter.getData().get(position).id);
                }
            });
        }

        @Override
        protected void convert(BaseViewHolder helper, ScorerInfo item) {
            helper.setText(R.id.item_name,item.truename)
                    .setText(R.id.item_mobile,item.phone)
                    .setText(R.id.item_address,item.address)
                    .addOnClickListener(R.id.item_del_btn);
        }

        public void delForId(int id){
            for (int i = 0; i < getData().size(); i++) {
                if (getData().get(i).id == id){
                    remove(i);
                    return;
                }
            }
        }
    }

}
