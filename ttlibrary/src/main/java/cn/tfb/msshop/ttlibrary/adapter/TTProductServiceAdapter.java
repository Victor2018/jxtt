package cn.tfb.msshop.ttlibrary.adapter;

import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.text.DecimalFormat;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;

/**
 * @author BILL XIANG
 * @date 2019/11/13
 * @description
 */
public class TTProductServiceAdapter extends BaseQuickAdapter<ServiceInfo,BaseViewHolder> {
    private DecimalFormat df;

    public TTProductServiceAdapter(RecyclerView recyclerView) {
        super(R.layout.rv_product_cell);
        bindToRecyclerView(recyclerView);
        df = new DecimalFormat("0.00");
    }

    @Override
    protected void convert(BaseViewHolder helper, ServiceInfo item) {
        helper.setText(R.id.tv_product_title,item.goodsName)
                .setGone(R.id.tv_order_earn,item.pmdAmount != 0)
                .setGone(R.id.tv_price,!TextUtils.isEmpty(item.price) && Double.parseDouble(item.price) != 0)
                .setText(R.id.tv_price,"¥" + df.format(TextUtils.isEmpty(item.price)?0.0:Double.parseDouble(item.price)))
                .setText(R.id.tv_order_earn,"预计每单赚¥" + df.format(item.pmdAmount))
                .setText(R.id.tv_add,"添加")
                .addOnClickListener(R.id.tv_add);
        helper.getView(R.id.tv_add).setPadding((int)mContext.getResources().getDimension(R.dimen.dp_35),0,
                (int)mContext.getResources().getDimension(R.dimen.dp_35),0);
        Glide.with(mContext).load(item.goodsImage).placeholder(R.mipmap.ic_goods_place_holder).into((ImageView) helper.getView(R.id.iv_product_img));
    }
}
