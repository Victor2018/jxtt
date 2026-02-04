package cn.tfb.msshop.ttlibrary.holder;

import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;

/**
 * Created by Victor on 2017/11/24.
 */

public class SquareBottomSheetStoreContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public RoundRectImageView mIvProductImg;
    public TextView mTvShopName,mTvDiscount,mTvShopType,mTvShopAddr;
    private ImageView mIvWatchShop;
    private int mFollowStatus;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }
    public void setFollowStatus(int followStatus) {
        mFollowStatus = followStatus;
    }

    public SquareBottomSheetStoreContentViewHolder(View view) {
        super(view);
        mIvProductImg = view.findViewById(R.id.iv_product_img);
        mTvShopName = view.findViewById(R.id.tv_shop_name);
        mTvDiscount = view.findViewById(R.id.tv_discount);
        mTvShopType = view.findViewById(R.id.tv_shop_type);
        mTvShopAddr = view.findViewById(R.id.tv_shop_addr);
        mIvWatchShop = view.findViewById(R.id.iv_watch_shop);

        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        Log.e(getClass().getSimpleName(),"onClick");
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), 0);
        }
    }


}
