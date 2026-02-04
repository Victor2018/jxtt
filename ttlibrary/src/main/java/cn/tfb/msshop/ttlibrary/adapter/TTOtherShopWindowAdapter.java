package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.text.DecimalFormat;
import java.util.List;
import java.util.TreeMap;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;

import static com.iflytek.cloud.resource.Resource.setText;

/**
 * @author AJY
 * @date 2019/11/13
 * @description
 */
public class TTOtherShopWindowAdapter extends BaseQuickAdapter<TTShopWindowProductInfo,BaseViewHolder> {
    DecimalFormat df;
    public TTOtherShopWindowAdapter() {
        super(R.layout.tt_item_other_shop_window_layout);
        df = new DecimalFormat("0.00");
    }

    @Override
    protected void convert(BaseViewHolder helper, TTShopWindowProductInfo item) {
        helper.setVisible(R.id.iv_label,item.relResTyp == 1)
                .addOnClickListener(R.id.btn_buy)
                .setText(R.id.tv_good_name,item.relResTitle)
                .setVisible(R.id.tv_price, !TextUtils.isEmpty(item.mproMallPrice) && !(Double.parseDouble(item.mproMallPrice) == 0))
                .setText(R.id.tv_price,"¥" + df.format(TextUtils.isEmpty(item.mproMallPrice)?0:Double.parseDouble(item.mproMallPrice)));
        Glide.with(mContext).load(item.relMainPic)
                .placeholder(R.mipmap.ic_goods_place_holder)
                .centerCrop().crossFade()
                .into((ImageView) helper.getView(R.id.iv_good_pic));
    }
}
