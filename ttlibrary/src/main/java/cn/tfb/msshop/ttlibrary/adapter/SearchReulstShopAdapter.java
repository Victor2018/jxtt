package cn.tfb.msshop.ttlibrary.adapter;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.tencent.cos.xml.utils.StringUtils;

import java.text.DecimalFormat;
import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;

/**
 * @author XiangBill
 * @date 2019-11-18
 * @description 搜索结果页 门店的适配器
 * @params
 */

public class SearchReulstShopAdapter extends BaseQuickAdapter<ShopDetailData, BaseViewHolder> {

    private String content;

    public SearchReulstShopAdapter(String content) {
        super(R.layout.activity_search_list_result_shop);
        this.content = content;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final ShopDetailData item) {
        LinearLayout llDiscount = helper.getView(R.id.ll_searchResult_shopDiscount);
        ImageView ivShopImg = helper.getView(R.id.iv_searchResult_shopImg);
        TextView tvShopName = helper.getView(R.id.tv_searchResult_shopName);
        TextView tvDiscounts = helper.getView(R.id.tv_searchResult_shopDiscount);
        TextView tvShopType = helper.getView(R.id.tv_searchResult_shopType);
        GlideUtils.loadRound2(mContext, item.shopLogUrl, R.mipmap.ic_square_shop_marker,R.mipmap.ic_square_shop_marker, 4,ivShopImg);
        helper.setText(R.id.tv_searchResult_shopAddress, item.shopAddress);
        String discount = "";
        if (item.cutdownType == 1){
            DecimalFormat df = new DecimalFormat("0.#");
            discount = String.format(Locale.getDefault(),"进店%s折",df.format(item.discountValue));
        }else if (item.cutdownType == 2){
            DecimalFormat df = new DecimalFormat("0.##");
            discount = String.format(Locale.getDefault(),"立减%s元",df.format(item.cutdownAmt));
        }else{
        }
        llDiscount.setVisibility(item.hasDiscount ==1 ? View.VISIBLE :View.GONE);
        tvDiscounts.setText(discount);
        if(!TextUtils.isEmpty(item.businessTypeDesc)){
            tvShopType.setText(item.businessTypeDesc);
            tvShopType.setVisibility(View.VISIBLE);
        }else{
            tvShopType.setVisibility(View.GONE);
        }
        if (StringUtils.isEmpty(content)) {
            tvShopName.setText(item.shopName);
            tvShopName.setTextColor(mContext.getResources().getColor(R.color.color_FF282828));
        } else {
            try {
                int index = item.shopName.indexOf(content);
                //查找當前的主题和搜索的主题一样的地方并且进行变色
                SpannableString spannableString = new SpannableString(item.shopName);
                ForegroundColorSpan colorSpan = new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_f26624));
                spannableString.setSpan(colorSpan, index, index + content.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                tvShopName.setText(spannableString);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}