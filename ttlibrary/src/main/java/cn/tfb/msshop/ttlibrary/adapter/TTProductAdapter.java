package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.text.DecimalFormat;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;

/**
 * @author AJY
 * @date 2019/10/18
 * @description
 */
public class TTProductAdapter extends BaseQuickAdapter<ProductInfo,BaseViewHolder> {
    private DecimalFormat df;

    private boolean showButtom = true;

    public TTProductAdapter(RecyclerView recyclerView) {
        super(R.layout.rv_product_cell);
        bindToRecyclerView(recyclerView);
        df = new DecimalFormat("0.00");
    }

    @Override
    protected void convert(BaseViewHolder helper, ProductInfo item) {
        helper.setText(R.id.tv_product_title,item.productFullTitle)
                .setText(R.id.tv_price,"¥" + df.format(Double.parseDouble(item.sellPrice)))
                .setText(R.id.tv_order_earn,"预计每单赚¥" + df.format(item.shareProfit))
                .setText(R.id.tv_add,"添加")
                .addOnClickListener(R.id.tv_add)
                .setGone(R.id.tv_add,showButtom)
                .setGone(R.id.iv_my_shop,item.woDian == 1);
        helper.getView(R.id.tv_add).setPadding((int)mContext.getResources().getDimension(R.dimen.dp_35),0,
                (int)mContext.getResources().getDimension(R.dimen.dp_35),0);
        Glide.with(mContext).load(item.productMainImgUrl).placeholder(R.mipmap.ic_goods_place_holder).into((ImageView) helper.getView(R.id.iv_product_img));
    }

    public void setShowButtom(boolean showButtom) {
        this.showButtom = showButtom;
    }
}
