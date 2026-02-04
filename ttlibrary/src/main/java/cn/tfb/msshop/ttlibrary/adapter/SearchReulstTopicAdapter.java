package cn.tfb.msshop.ttlibrary.adapter;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.tencent.cos.xml.utils.StringUtils;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @author XiangBill
 * @date 2019-4-3
 * @description 搜索结果页 話題的适配器
 * @params
 */

public class SearchReulstTopicAdapter extends BaseQuickAdapter<TopicInfo, BaseViewHolder> {

    private String content;

    public SearchReulstTopicAdapter(String content) {
        super(R.layout.activity_search_list_result_topic);
        this.content = content;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final TopicInfo item) {
        ImageView imageView = helper.getView(R.id.circleImageView_searchResult_topic);
        GlideUtils.loadRound2(mContext, item.getPicUrl(), R.mipmap.topic_icon,R.mipmap.topic_icon, 4,imageView);
        final TextView tvTopicName = helper.getView(R.id.tv_searchResult_topicName);
        final TextView tvPlaySum = helper.getView(R.id.tv_searchResult_topicPlaySum);
        tvPlaySum.setText(SPUtils.toNumber(item.getPlayNum()) + "次播放");
        if (StringUtils.isEmpty(content)) {
            tvTopicName.setText(item.getTopicName());
            tvTopicName.setTextColor(mContext.getResources().getColor(R.color.color_333333));
        } else {
            try {
                int index = item.getTopicName().indexOf(content);
                SpannableString spannableString = new SpannableString(item.getTopicName());
                ForegroundColorSpan colorSpan = new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_f26624));
                spannableString.setSpan(colorSpan, index, index + content.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                tvTopicName.setText(spannableString);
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