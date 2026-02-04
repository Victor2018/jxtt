package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.GlideRoundCenterTransform;
import me.nereo.multi_image_selector.bean.Image;

/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public class TTPublishImgRVAdapter extends BaseQuickAdapter<Image,BaseViewHolder> {
    public static final Image ADD_PIC_TAG = new Image("add_pic_tag","add_pic_tag",0L);


    public TTPublishImgRVAdapter() {
        super(R.layout.tt_item_publish_img_layout);
        addData(ADD_PIC_TAG);
    }

    @Override
    protected void convert(BaseViewHolder helper, Image item) {
        boolean isBasePic = item.equals(ADD_PIC_TAG);
        helper.setGone(R.id.del_iv,!isBasePic);
        if (isBasePic){
            helper.setImageResource(R.id.photo_iv,R.drawable.tt_img_publish_img_add_bg);
        }else{
            helper.getView(R.id.photo_iv).setBackground(null);
            Glide.with(mContext).load(item.path)
                    .transform(new GlideRoundCenterTransform(mContext,5))
                    .placeholder(R.mipmap.tt_my_video_base_bg)
                    .into((ImageView) helper.getView(R.id.photo_iv));
        }
        helper.addOnClickListener(R.id.photo_iv)
                .addOnClickListener(R.id.del_iv);
    }


    @Override
    public void setNewData(@Nullable List<Image> data) {
//        if (data.size()<9){
        if (data == null) data = new ArrayList<>();
            data.add(ADD_PIC_TAG);
//        }
        super.setNewData(data);
    }

    @Override
    public void addData(@NonNull Image data) {
        if (getData().size()<1){
            super.addData(data);
        }else{
            super.addData(getData().size()-1,data);
        }
    }

    @Override
    public void addData(@NonNull Collection<? extends Image> newData) {
        if (newData.size() < 1) return;
        if (getData().size()<1) {
            super.addData(newData);
        }else{
            super.addData(getData().size()-1,newData);
        }
    }

    public void delItem(int position){
        if (!ADD_PIC_TAG.equals(getData().get(position))) {
            remove(position);
        }
    }

    public List<Image> getPhotoList(){
        List<Image> list = new ArrayList<>(getData());
        if (list.get(list.size()-1).equals(ADD_PIC_TAG)) {
            list.remove(list.size() - 1);
        }
        return list;
    }

    public List<String> getPhotoPathList(){
        List<String> list = new ArrayList<>();
        for (Image image : getPhotoList()) {
            list.add(image.path);
        }
        return list;
    }

    @Override
    public int getItemCount() {
        return getData().size()>9?9:getData().size();
    }
}
