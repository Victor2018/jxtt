package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MyFollowData;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.holder.MyFollowContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.ProductAdditionContentViewHolder;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class ProductAdditionAdapter extends BaseRecycleAdapter<ProductInfo, RecyclerView.ViewHolder> {
    public ProductAdditionAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, ProductInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new ProductAdditionContentViewHolder(mLayoutInflater.inflate(R.layout.rv_product_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, ProductInfo data, int position) {
        ProductAdditionContentViewHolder contentViewHolder = (ProductAdditionContentViewHolder) viewHolder;
        contentViewHolder.mTvProductTitle.setText(data.productFullTitle);
        contentViewHolder.mTvPrice.setText("¥" + data.sellPrice);
        contentViewHolder.mTvOrderEarn.setText("预计每单赚¥" + data.shareProfit);
        if (data.editAction == 1) {
            contentViewHolder.mTvAdd.setText("取消添加");
            contentViewHolder.mTvAdd.setPadding((int)mContext.getResources().getDimension(R.dimen.dp_23),0,
                    (int)mContext.getResources().getDimension(R.dimen.dp_23),0);
        } else {
            contentViewHolder.mTvAdd.setText("添加");
            contentViewHolder.mTvAdd.setPadding((int)mContext.getResources().getDimension(R.dimen.dp_35),0,
                    (int)mContext.getResources().getDimension(R.dimen.dp_35),0);
        }

        Glide.with(mContext).load(data.productMainImgUrl).placeholder(R.mipmap.ic_goods_place_holder).into(contentViewHolder.mIvProductImg);
        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
