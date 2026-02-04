package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.entity.MyFollowData;
import cn.tfb.msshop.ttlibrary.holder.MyFollowContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.SquareBottomSheetStoreContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.ResUtils;
import cn.tfb.msshop.ttlibrary.util.square.Cluster;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class SquareBottomSheetStoreAdapter extends BaseRecycleAdapter<DistributionPointInfo, RecyclerView.ViewHolder> {
    private String mSearchStr = "";

    private int mSearchCount = 0;

    private int mColorBase;

    public SquareBottomSheetStoreAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
        this.mColorBase = ResUtils.getColorRes(context,R.color.color_FF6619);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, DistributionPointInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new SquareBottomSheetStoreContentViewHolder(mLayoutInflater.inflate(R.layout.rv_square_bottom_sheet_store_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, DistributionPointInfo data, int position) {
        SquareBottomSheetStoreContentViewHolder contentViewHolder = (SquareBottomSheetStoreContentViewHolder) viewHolder;

        //显示颜色
        setSpannable(contentViewHolder.mTvShopName, data.shopName);
        contentViewHolder.mTvDiscount.setText(String.format("进店%s折",data.discountValue));
        contentViewHolder.mTvShopType.setText(data.businessTypeDesc);
        contentViewHolder.mTvShopAddr.setText(data.shopAddress);

        Glide.with(mContext).load(data.shopPhoto).placeholder(R.mipmap.ic_goods_place_holder).into(contentViewHolder.mIvProductImg);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

    private void setSpannable(TextView textView, String nickname) {
        SpannableString spannableString = new SpannableString(nickname);
        int index = 0;
        while (index != -1) {
            index = nickname.indexOf(mSearchStr, index);
            if (index == -1)
                break;
            spannableString.setSpan(new ForegroundColorSpan(mColorBase), index, index = (index + mSearchCount), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        }
        textView.setText(spannableString);
    }

    public void setSearchStr(String str) {
        if (TextUtils.isEmpty(str))
            return;
        mSearchStr = str;
        mSearchCount = getWordCount(str);
    }

    public int getWordCount(String s) {
        s = s.replaceAll("[\\u4e00-\\u9fa5]", "*");
        int length = s.length();
        return length;
    }

}
