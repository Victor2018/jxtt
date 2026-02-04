package cn.tfb.msshop.ttlibrary.adapter;

import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MoreRankingInfo;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * * @author XiangBill
 * * @date 2019-4-3
 * * @description 搜索家乡之最榜单的适配器
 * * @params
 */

public class SearchHomeTownAdapter extends BaseQuickAdapter<MoreRankingInfo, BaseViewHolder> {

    public SearchHomeTownAdapter() {
        super(R.layout.activity_search_list_ranking);
    }

    @Override
    protected void convert(BaseViewHolder helper, MoreRankingInfo item) {
        RelativeLayout rlRoot = helper.getView(R.id.rl_searchList_ranking_root);
        if (helper.getLayoutPosition() == 0) {
            rlRoot.setBackgroundResource(R.mipmap.search_list_ranking_two);
        } else {
            rlRoot.setBackgroundResource(R.mipmap.search_list_ranking_one);
        }
        int rlRootWidth = (ScreenUtil.getScreenWidth() - ScreenUtil.dp2px(mContext, 28)) / 2;
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(rlRootWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 0);
        rlRoot.setLayoutParams(params);

        GlideUtils.load(mContext, item.getTopicUrl(), R.mipmap.ic_default_ranking_img, (ImageView) helper.getView(R.id.iv_searchList_rankingImg));
        helper.setText(R.id.tv_searchList_rankingName, item.getTopicName());
        helper.setText(R.id.tv_searchList_rankingSum, "已获得" + SPUtils.toNumber(item.getVoteCount()) + "票");
    }
}