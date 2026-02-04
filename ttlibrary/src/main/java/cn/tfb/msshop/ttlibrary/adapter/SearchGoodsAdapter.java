package cn.tfb.msshop.ttlibrary.adapter;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.tencent.cos.xml.utils.StringUtils;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;

/**
 * 搜索商品的适配器
 */
public class SearchGoodsAdapter extends BaseQuickAdapter<ProductInfo, BaseViewHolder> {

    private int type;
    private String searchContent;

    public SearchGoodsAdapter(int type, String searchContent) {
        super(R.layout.activity_search_goods_item);
        this.type = type;
        this.searchContent = searchContent;
    }

    @Override
    protected void convert(BaseViewHolder helper, ProductInfo item) {
        ImageView ivImg = helper.getView(R.id.tv_searchGoods_img);
//        ImageView ivType = helper.getView(R.id.iv_searchGoods_type);
        TextView tvContent = helper.getView(R.id.tv_searchGoods_content);
        TextView tvPrice = helper.getView(R.id.tv_searchGoods_price);
        TextView tvSellSum = helper.getView(R.id.tv_searchGoods_sellSum);
        TextView tvVote = helper.getView(R.id.iv_rankingMoreItem_vote);
        GlideUtils.loadRound2(mContext, item.productMainImgUrl, R.mipmap.ic_default_img, R.mipmap.ic_default_img, 4, ivImg);
        tvPrice.setText(item.sellPrice);
        tvSellSum.setText("已售" + item.salesVolume);
        SpanUtils spanUtils = new SpanUtils();
        if (type == SearchResultActivity.GOODS_TYPE_ICON_GONE) {
            tvSellSum.setVisibility(View.INVISIBLE);
//            ivType.setVisibility(View.GONE);
        } else {
            if (item.mproType.equals("2") || item.mproType.equals("10")) {
                spanUtils.appendImage(R.mipmap.tt_icon_search_goods_kj, SpanUtils.ALIGN_CENTER);
            } else if (item.mproType.equals("3")) {
                spanUtils.appendImage(R.mipmap.tt_icon_search_goods_jd, SpanUtils.ALIGN_CENTER);
            } else if (item.mproType.equals("4")) {
                spanUtils.appendImage(R.mipmap.tt_icon_search_goods_tc, SpanUtils.ALIGN_CENTER);
            } else if (item.mproType.equals("5")) {
                spanUtils.appendImage(R.mipmap.tt_icon_search_goods_db, SpanUtils.ALIGN_CENTER);
            } else if (item.mproType.equals("6") || item.mproType.equals("7")) {
                spanUtils.appendImage(R.mipmap.tt_icon_search_goods_zy, SpanUtils.ALIGN_CENTER);
            } else if (item.mproType.equals("8")) {
                spanUtils.appendImage(R.mipmap.tt_icon_search_goods_sn, SpanUtils.ALIGN_CENTER);
            }
            spanUtils.append("  ");
            tvSellSum.setVisibility(View.VISIBLE);
        }
        if (StringUtils.isEmpty(searchContent)) {
            spanUtils.append(item.productFullTitle);
            tvContent.setText(spanUtils.create());
        } else {
            try {
                int index = item.productFullTitle.indexOf(searchContent);
                //查找當前的主题和搜索的主题一样的地方并且进行变色
                if (index != -1) {
                    SpannableString spannableString = new SpannableString(item.productFullTitle);
                    ForegroundColorSpan colorSpan = new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_f26624));
                    spannableString.setSpan(colorSpan, index, index + searchContent.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                    spanUtils.append(spannableString);
                    tvContent.setText(spanUtils.create());
                } else {
                    spanUtils.append(item.productFullTitle);
                    tvContent.setText(spanUtils.create());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        final ProductInfo productInfo = item;
        tvVote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TTConfig.openProductDetailPage(mContext, productInfo.mprodId, productInfo.productId, null);
            }
        });
    }

    public String getSearchContent() {
        return searchContent;
    }

    public void setSearchContent(String searchContent) {
        this.searchContent = searchContent;
    }
}