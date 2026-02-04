package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.GlideRoundCenterTransform;

/**
 * @author AJY
 * @date 2019/11/20
 * @description
 */
public class TTTownDyNamicImageAdapter extends BaseQuickAdapter<String,BaseViewHolder>{

    public TTTownDyNamicImageAdapter(@Nullable List<String> data) {
        super(R.layout.tt_item_dynamic_image_layout,data);
    }

    @Override
    protected void convert(BaseViewHolder helper, String item) {
        if ("空".equals(item)) return;
        Glide.with(mContext).load(item).placeholder(R.color.color_f4f4f4)
                .crossFade()
                .override(400,400)
                .transform(new GlideRoundCenterTransform(mContext))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into((ImageView) helper.getView(R.id.iv_img));
    }
}