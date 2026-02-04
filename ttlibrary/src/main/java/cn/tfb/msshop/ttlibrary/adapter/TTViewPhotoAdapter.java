package cn.tfb.msshop.ttlibrary.adapter;

import android.widget.ImageView;
import android.widget.ProgressBar;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.GlideDrawable;
import com.bumptech.glide.module.GlideModule;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public class TTViewPhotoAdapter extends BaseQuickAdapter<String,BaseViewHolder> {
    public TTViewPhotoAdapter() {
        super(R.layout.tt_item_view_photo_layout);
    }

    @Override
    protected void convert(BaseViewHolder helper, String item) {
//        ProgressBar bar = helper.getView(R.id.progress_bar);
        Glide.with(mContext)
                .load(item)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .crossFade()
                .fitCenter()
                .into((ImageView) helper.getView(R.id.photo_iv));
    }
}
