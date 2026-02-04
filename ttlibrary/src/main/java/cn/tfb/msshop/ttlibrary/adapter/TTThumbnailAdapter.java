package cn.tfb.msshop.ttlibrary.adapter;

import android.graphics.Bitmap;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;

import cn.tfb.msshop.ttlibrary.R;

public class TTThumbnailAdapter extends BaseQuickAdapter<TCVideoEditerWrapper.ThumbnailBitmapInfo,BaseViewHolder> {

    private int index;

    public TTThumbnailAdapter() {
        super(R.layout.tt_item_thumbnail_view);
    }

    @Override
    protected void convert(BaseViewHolder helper, TCVideoEditerWrapper.ThumbnailBitmapInfo item) {
        helper.setImageBitmap(R.id.iv_cover,item.bitmap);
        helper.getView(R.id.top_iv).setSelected(helper.getLayoutPosition()==index);
    }

    public void setSelector(int index){
        this.index = index;
        notifyDataSetChanged();
    }

}
