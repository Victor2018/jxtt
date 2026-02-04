package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import com.youth.banner.loader.ImageLoader;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author XiangBill
 * @date 2019-5-7
 * @description banner图片加载器
 * @params
 */
public class GlideImageLoader extends ImageLoader {
    @Override
    public void displayImage(Context context, Object path, ImageView imageView) {
//        imageView.setImageURI(uri);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Uri uri = Uri.parse((String) path);
        GlideUtils.loadUri(context, uri, R.mipmap.ic_default_img, imageView);
    }

    //提供createImageView 方法，如果不用可以不重写这个方法，主要是方便自定义ImageView的创建
//    @Override
//    public ImageView createImageView(Context context) {
//        //使用fresco，需要创建它提供的ImageView，当然你也可以用自己自定义的具有图片加载功能的ImageView
//        SimpleDraweeView simpleDraweeView=new SimpleDraweeView(context);
//        return simpleDraweeView;
//    }
}
