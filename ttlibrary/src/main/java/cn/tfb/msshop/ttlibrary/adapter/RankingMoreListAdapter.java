package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MoreRankingInfo;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

public class RankingMoreListAdapter extends BaseQuickAdapter<MoreRankingInfo, BaseViewHolder> {

    private Context context;
    private int type;// 0 默认榜单 1 我的参加的榜单

    public RankingMoreListAdapter(Context context, int type) {
        super(R.layout.activity_tt_ranking_more_item);
        this.context = context;
        this.type = type;
    }

    @Override
    protected void convert(BaseViewHolder helper, MoreRankingInfo item) {
        if (null == item) return;
        ImageView ivImg = helper.getView(R.id.iv_rankingMoreItem_bg);
        ImageView ivVote = helper.getView(R.id.iv_rankingMoreItem_vote);
        ImageView ivStatus = helper.getView(R.id.iv_rankingMoreItem_status);
        TextView tvNumber = helper.getView(R.id.tv_rankingMoreNumber);
        TextView tvContent = helper.getView(R.id.tv_rankingMoreItem_content);
        TextView tvTitle = helper.getView(R.id.tv_rankingMoreItem_title);
        TextView tvTicketSum = helper.getView(R.id.tv_rankingMoreItem_ticketSum);
        TextView tvMyTicketSum = helper.getView(R.id.tv_rankingMoreItem_myTicketSum);
        GlideUtils.load(mContext, item.getTopicUrl(), R.mipmap.ic_default_ranking_img, ivImg);
        int position;
        if (type == 1) {
            position = helper.getAdapterPosition() + 1;
            tvMyTicketSum.setText("我的票数" + SPUtils.toNumber(item.getMyVoteCount()));
        } else {
            position = helper.getAdapterPosition();
        }
        if (position == 1 || position == 2 || position == 3) {
            tvNumber.setTextColor(context.getResources().getColor(R.color.color_f71b78));
        } else {
            tvNumber.setTextColor(context.getResources().getColor(R.color.white));
        }
//        if (null == item.getTopicDesc() || StringUtils.isEmpty(item.getTopicDesc())) {
//            tvContent.setVisibility(View.GONE);
//        } else {
//            tvContent.setVisibility(View.VISIBLE);
//        }
        ivStatus.setVisibility(item.getEffective() == 0 ? View.GONE : View.VISIBLE);
        ivVote.setImageResource(item.getEffective() == 0 ? R.mipmap. more_finish_ranking_icon : R.mipmap.more_goto_ranking_icon);
        tvContent.setText(item.getTopicDesc());
        tvTitle.setText("# " + item.getTopicName());
        tvNumber.setText(String.valueOf(position));
        tvTicketSum.setText("总票数" + SPUtils.toNumber(item.getVoteCount()));
    }
}
