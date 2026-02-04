package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.GlideRoundCenterTransform;
import cn.tfb.msshop.ttlibrary.util.GlideRoundTransform;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.TimeUtils;

/**
 * @author AJY
 * @date 2019/11/16
 * @description
 */
public class TTHomeTownDynamicAdapter extends BaseMultiItemQuickAdapter<TTTownDynamicInfo,BaseViewHolder> {

    public TTHomeTownDynamicAdapter() {
        super(null);
        addItemType(TTTownDynamicInfo.TYPE_VIDEO, R.layout.tt_item_dynamic_video_layout);
        addItemType(TTTownDynamicInfo.TYPE_SINGLE_IMAGE,R.layout.tt_item_dynamic_single_image_layout);
        addItemType(TTTownDynamicInfo.TYPE_MULTI_IMAGE,R.layout.tt_item_dynamic_mulit_image_layout);
    }

    @Override
    protected void convert(final BaseViewHolder helper, final TTTownDynamicInfo item) {
        helper.setText(R.id.tv_nike_name,item.userName)
                .setText(R.id.tv_context,item.explain)
                .setText(R.id.tv_time,TimeUtils.getFriendlyTimeSpanByNow(item.issueTime))
                .setGone(R.id.iv_primary_agent,item.headPicType == 4)
                .setGone(R.id.iv_pic_role,item.headPicType == 2 || item.headPicType == 3 || item.headPicType == 5)
                .setImageResource(R.id.iv_pic_role,item.headPicType == 2?R.mipmap.ic_square_user_marker_village_representative:(item.headPicType == 3?R.mipmap.ic_square_user_marker_webmaster:R.mipmap.ic_square_user_marker_store_manager))
                .addOnClickListener(R.id.tv_context)
                .addOnClickListener(R.id.tv_nike_name)
                .addOnClickListener(R.id.iv_pic);
        Glide.with(mContext).load(item.headportrait).placeholder(R.mipmap.tt_icon_base_user_pic)
                .override(400,400)
                .transform(new GlideCircleTransform(mContext))
                .crossFade()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into((ImageView) helper.getView(R.id.iv_pic));

        if (item.getItemType() == TTTownDynamicInfo.TYPE_VIDEO){        //视频
            Glide.with(mContext).load(item.resourceLogo).asBitmap().placeholder(R.color.color_f4f4f4)
                    .transform(new GlideRoundTransform(mContext))
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into((ImageView) helper.getView(R.id.iv_thumb));
            helper.addOnClickListener(R.id.iv_thumb);
        }else if (item.getItemType() == TTTownDynamicInfo.TYPE_SINGLE_IMAGE){   //单张图片
            String img = (item.getImagesList() !=null && item.getImagesList().size()>0)?item.getImagesList().get(0):null;
            Glide.with(mContext).load(img).asBitmap().placeholder(R.color.color_f4f4f4)
                    .transform(new GlideRoundTransform(mContext))
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into((ImageView) helper.getView(R.id.iv_thumb));
            helper.addOnClickListener(R.id.iv_thumb);
        }else if (item.getItemType() == TTTownDynamicInfo.TYPE_MULTI_IMAGE){    //多张图片
            RecyclerView imgRv = helper.getView(R.id.rv_image);
            List<String> list = item.getImagesList();
            if (list!=null && list.size() == 4){
                list.add(2,"空");
            }
            TTTownDyNamicImageAdapter imageAdapter = new TTTownDyNamicImageAdapter(list);
            RecyclerView.ItemDecoration td = null;
            try {
                td = imgRv.getItemDecorationAt(0);
            }catch (Exception e){
                e.printStackTrace();
            }
            RvUtils rvUtils = RvUtils.with(mContext).gridLayout(3);
            if (td == null) {
                rvUtils.itemDecoration(new GridSpacingItemDecoration(3,ScreenUtil.dip2px(5),false));
            }
            rvUtils.adapter(imageAdapter).into(imgRv);
            imageAdapter.setOnItemClickListener(new OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    String s = (String) adapter.getData().get(position);
                    int i = position;
                    if (!"空".equals(s) && item.getImagesList()!=null){
                        if (item.getImagesList().size() == 4) {
                            if (i>2) i = i-1;
                        }
                        if (onImageItemClickListener!=null){
                            onImageItemClickListener.onClickImage(item,i);
                        }
                    }
                }
            });
        }
    }

    private OnImageItemClickListener onImageItemClickListener;

    public void setOnImageItemClickListener(OnImageItemClickListener onImageItemClickListener) {
        this.onImageItemClickListener = onImageItemClickListener;
    }

    public interface OnImageItemClickListener{
        void onClickImage(TTTownDynamicInfo item,int imagePosition);
    }
}
