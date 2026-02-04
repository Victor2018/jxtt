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

public class ProductAdditionContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_ADD_CLICK = 1;
    private AdapterView.OnItemClickListener mOnItemClickListener;

    public RoundRectImageView mIvProductImg;
    public TextView mTvProductTitle,mTvPrice,mTvOrderEarn,mTvAdd;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public ProductAdditionContentViewHolder(View view) {
        super(view);
        mIvProductImg = view.findViewById(R.id.iv_product_img);
        mTvProductTitle = view.findViewById(R.id.tv_product_title);
        mTvPrice = view.findViewById(R.id.tv_price);
        mTvOrderEarn = view.findViewById(R.id.tv_order_earn);
        mTvAdd = view.findViewById(R.id.tv_add);

        mTvAdd.setOnClickListener(this);
        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        Log.e(getClass().getSimpleName(),"onClick");
        int id = view.getId();
        if (id == R.id.tv_add) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null,view,getAdapterPosition(),ONITEM_ADD_CLICK);
            }
        } else {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_CLICK);
            }
        }
    }


}
