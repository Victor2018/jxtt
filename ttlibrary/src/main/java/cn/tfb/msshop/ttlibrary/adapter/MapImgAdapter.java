package cn.tfb.msshop.ttlibrary.adapter;

import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * 镇集合下的图片
 */
public class MapImgAdapter extends BaseQuickAdapter<TTPhotoInfo, BaseViewHolder> {

    public MapImgAdapter() {
        super(R.layout.activity_map_video_item);
    }

    @Override
    protected void convert(BaseViewHolder helper, TTPhotoInfo item) {
        helper.setText(R.id.iv_mapVideo_playCount, SPUtils.toNumber(item.playNum));
        Glide.with(mContext).load(item.getFirstImgUrl()).placeholder(R.mipmap.img_place_holder).into((ImageView) helper.getView(R.id.iv_mapVideo_img));

    }
}
