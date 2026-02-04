package cn.tfb.msshop.ttlibrary.adapter;


import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;


import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.CouponInfo;

public class CouponAdapter extends BaseQuickAdapter<CouponInfo, BaseViewHolder> {

    public CouponAdapter() {
        super(R.layout.dlg_square_store_info_coupon_item);
    }

    @Override
    protected void convert(BaseViewHolder helper, CouponInfo item) {
        LinearLayout llRoot = helper.getView(R.id.ll_couponRoot);
        TextView tvPrice = helper.getView(R.id.tv_couponPrice);
        TextView tvFullPrice = helper.getView(R.id.tv_couponFullPrice);
        TextView tvStatus = helper.getView(R.id.tv_couponStatus);
        tvPrice.setText(item.cutAmount);
        tvFullPrice.setText(item.couponContent);
        if (!item.isSuccess) {
            llRoot.setBackgroundResource(R.mipmap.tt_icon_coupon_receive);
            tvStatus.setText("领取");
            tvStatus.setTextColor(tvStatus.getContext().getResources().getColor(R.color.white));
            tvFullPrice.setTextColor(tvStatus.getContext().getResources().getColor(R.color.white));
            tvPrice.setTextColor(tvStatus.getContext().getResources().getColor(R.color.white));
        } else {
            llRoot.setBackgroundResource(R.mipmap.tt_icon_coupon_use);
            tvStatus.setText("去使用");
            tvStatus.setTextColor(tvStatus.getContext().getResources().getColor(R.color.color_FFFF6619));
            tvFullPrice.setTextColor(tvStatus.getContext().getResources().getColor(R.color.color_FF000000));
            tvPrice.setTextColor(tvStatus.getContext().getResources().getColor(R.color.color_FF000000));
        }
    }
}
