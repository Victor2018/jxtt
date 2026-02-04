package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;

import java.util.List;
import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTShopLabelInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTShopLabelSetPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.view.ITTShopLabelSetView;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;

/**
 * @author AJY
 * @date 2019/10/21
 * @description
 */
public class TTShopLabelSetActivity extends BaseActivity<TTShopLabelSetPresenterImpl> implements ITTShopLabelSetView {
    private ImageView mIvBack;
    private TextView mTvLabelTitle;
    private RecyclerView mRecyclerView;
    private Button mBtnSave;
    private StatusLayout mStatusLayout;
    private LabelAdapter mAdapter;

    private static final int MAX_SELECT_LABEL_SIZE = 3;

    public static void start(Context context) {
        Intent starter = new Intent(context, TTShopLabelSetActivity.class);
        context.startActivity(starter);
    }

    @Override
    protected TTShopLabelSetPresenterImpl createPresenter() {
        return new TTShopLabelSetPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_shop_label_set_layout;
    }

    @Override
    protected void initView() {
        mIvBack = findViewById(R.id.iv_back);
        mTvLabelTitle = findViewById(R.id.tv_label_title);
        mRecyclerView = findViewById(R.id.recycler_view);
        mBtnSave = findViewById(R.id.btn_save);
        mStatusLayout = findViewById(R.id.status_layout);
        mIvBack.setOnClickListener(this);
        mBtnSave.setOnClickListener(this);
        mStatusLayout.setStatus(StatusLayout.LOADING);
//        mBtnSave.setEnabled(false);
        mTvLabelTitle.setText(String.format(Locale.getDefault(),getString(R.string.tt_string_shop_label_title_select_size),0,3));
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mAdapter = new LabelAdapter(MAX_SELECT_LABEL_SIZE);
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    mAdapter.select(position);
//                    mBtnSave.setEnabled(mAdapter.getSelectSize() != 0);
                    mTvLabelTitle.setText(String.format(Locale.getDefault(),getString(R.string.tt_string_shop_label_title_select_size),mAdapter.getSelectSize(),3));
            }
        });
        RvUtils.with(this).adapter(mAdapter)
                .gridLayout(4).itemDecoration(new GridSpacingItemDecoration(4,ScreenUtil.dip2px(15),true))
                .into(mRecyclerView);
        mBasePresenter.getLabelList();
    }

    @Override
    protected void registerListener() {

    }


    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back){
            finish();
        }else if (id == R.id.btn_save){
            mBasePresenter.saveLabel(mAdapter.getSelectLabelId());
        }
    }

    @Override
    public void getShopLabelListSuccess(List<TTShopLabelInfo> list) {
        if (list!=null && list.size()>0){
            if (mAdapter!=null) {
                mAdapter.setNewData(list);
//                mBtnSave.setEnabled(mAdapter.getSelectSize() != 0);
                mTvLabelTitle.setText(String.format(Locale.getDefault(),getString(R.string.tt_string_shop_label_title_select_size),mAdapter.getSelectSize(),3));
            }
            mStatusLayout.setStatus(StatusLayout.CONTENT);
        }else{
            mStatusLayout.setStatus(StatusLayout.EMPTY);
        }
    }

    @Override
    public void getShopLabelListFail() {
        mStatusLayout.setStatus(StatusLayout.NET_ERROR);
    }

    @Override
    public void saveShopLabelSuccess() {
        toast("保存成功");
        finish();
    }

    private static class LabelAdapter extends BaseQuickAdapter<TTShopLabelInfo,BaseViewHolder>{

        private int maxSize = 3;

        public LabelAdapter(int maxSize) {
            super(R.layout.tt_item_shop_label_layout);
            this.maxSize = maxSize;
        }

        @Override
        protected void convert(BaseViewHolder helper, TTShopLabelInfo item) {
            helper.setText(R.id.tv_label,item.lableName);
            helper.getView(R.id.tv_label).setSelected(item.hasSetLabel);
        }

        public void select(int position){
            if (getData().size()>position){
                TTShopLabelInfo info = getData().get(position);
                if (!info.hasSetLabel && getSelectSize()>=maxSize){
                    PromptHelper.showToast(mContext,"最多选择"+maxSize+"个标签");
                    return;
                }
                info.hasSetLabel = !info.hasSetLabel;
                notifyItemChanged(position);
            }
        }

        public String getSelectLabelId(){
            StringBuilder builder = new StringBuilder("");
            for (TTShopLabelInfo ttShopLabelInfo : getData()) {
                if (ttShopLabelInfo.hasSetLabel) {
                    if (builder.length() != 0) {
                        builder.append(",");
                    }
                    builder.append(ttShopLabelInfo.id);
                }
            }
            return builder.toString();
        }

        public int getSelectSize(){
            int i = 0;
            for (TTShopLabelInfo ttShopLabelInfo : getData()) {
                if (ttShopLabelInfo.hasSetLabel) {
                   i++;
                }
            }
            return i;
        }

    }


}
