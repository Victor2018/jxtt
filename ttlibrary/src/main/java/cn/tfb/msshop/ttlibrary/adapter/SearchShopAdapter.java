package cn.tfb.msshop.ttlibrary.adapter;

import android.text.InputFilter;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.tencent.cos.xml.utils.StringUtils;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;

/**
 * 搜索门店的适配器
 */
public class SearchShopAdapter extends BaseQuickAdapter<ShopDetailData, BaseViewHolder> {

    private String content;

    public SearchShopAdapter(String content) {
        super(R.layout.activity_search_list2_user);
        this.content = content;
    }

    @Override
    protected void convert(BaseViewHolder helper, ShopDetailData item) {
        ImageView icHead = helper.getView(R.id.iv_search_userItemHead);
        TextView tvName = helper.getView(R.id.tv_search_userItemName);
        icHead.setBackgroundResource(R.drawable.shape_search_shop_item);
        GlideUtils.loadRound2(mContext, item.shopLogUrl, R.mipmap.ic_square_shop_marker, R.mipmap.ic_square_shop_marker, 6, icHead);
        tvName.setText(item.shopName);
//        tvName.setFilters(new InputFilter[] { new InputFilter.LengthFilter(5) });
//        tvName.setMaxEms(5);
//        tvName.setMaxLines(1);
        tvName.setEllipsize(TextUtils.TruncateAt.END);
        if (StringUtils.isEmpty(content)) {
            tvName.setText(item.shopName);
            tvName.setTextColor(mContext.getResources().getColor(R.color.color_FF989898));
        } else {
            try {
                int index = item.shopName.indexOf(content);
                //查找當前的主题和搜索的主题一样的地方并且进行变色
                SpannableString spannableString = new SpannableString(item.shopName);
                ForegroundColorSpan colorSpan = new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_f26624));
                spannableString.setSpan(colorSpan, index, index + content.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                tvName.setText(spannableString);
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
