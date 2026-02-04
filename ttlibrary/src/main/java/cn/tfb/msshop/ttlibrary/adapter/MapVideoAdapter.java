package cn.tfb.msshop.ttlibrary.adapter;

import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * 镇集合下的视频
 */
public class MapVideoAdapter extends BaseQuickAdapter<TTVideoInfo, BaseViewHolder> {

    public MapVideoAdapter() {
        super(R.layout.activity_map_video_item);
    }

    @Override
    protected void convert(BaseViewHolder helper, TTVideoInfo item) {
        helper.setText(R.id.iv_mapVideo_playCount, SPUtils.toNumber(item.getPlayNum()));
        Glide.with(mContext).load(item.getVideoLogo()).placeholder(R.mipmap.img_place_holder).into((ImageView) helper.getView(R.id.iv_mapVideo_img));
        String ranking = item.getRanking();
        ImageView mIvRanking = helper.getView(R.id.iv_ranking);
        if ("1".equals(ranking)) {
            mIvRanking.setVisibility(View.VISIBLE);
        } else {
            mIvRanking.setVisibility(View.GONE);
        }
    }
}
