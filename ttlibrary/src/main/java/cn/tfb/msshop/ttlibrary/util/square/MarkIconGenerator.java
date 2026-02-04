package cn.tfb.msshop.ttlibrary.util.square;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.Marker;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;

import java.util.ArrayList;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.MarkerInfo;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/**
 * Created by Administrator on 2016/7/9.
 */
public class MarkIconGenerator extends SimpleTarget<Bitmap> {
    public Marker marker;
    private Context context;
    public Drawable drawable;
    private MarkerInfo markerInfo;
    private int num = 1;

    public int getNum() {
        return num;
    }

    public MarkIconGenerator(Context context, Marker marker,
                             int number,
                             MarkerInfo markerInfo) {
        this.marker = marker;
        this.context = context;
        this.markerInfo = markerInfo;
        this.num = number;
    }


    public synchronized void setNumAndRefresh(int num) {
        this.num = num;
        refreshIcon(drawable);
    }

    public void destoryMarker() {
        //销毁应用的逻辑
        if (marker != null) {
            marker.destroy();
            marker = null;
        }
        drawable = null;
    }

    private void refreshIcon(Drawable drawable) {
        if (drawable == null) {
            drawable = context.getResources().getDrawable(getDefaultIconResId());

        }
//        BitmapDescriptor bitmapDescriptor =
//                BitmapDescriptorFactory
//                        .fromView(render.getClusterView(num, bitmap));
        BitmapDescriptor bitmapDescriptor = BitmapDescriptorFactory
                .fromView(MarkerViewUtil.inflateViewByDrawable(context,drawable,markerInfo,num,0));

        if (marker != null && bitmapDescriptor != null
                && bitmapDescriptor.getWidth() > 0
                && bitmapDescriptor.getHeight() > 0) {

            if (markerInfo.markerType != Constant.MarkerType.DISTRIBUTION_POINT &&
                    markerInfo.markerType != Constant.MarkerType.MINE_DISTRIBUTION_POINT) {
                marker.setIcon(bitmapDescriptor);
            }
        }
    }

    public void refreshIcon(int infoWindowShowType) {
        if (drawable == null) {
            drawable = context.getResources().getDrawable(getDefaultIconResId());
        }
//        BitmapDescriptor bitmapDescriptor =
//                BitmapDescriptorFactory
//                        .fromView(render.getClusterView(num, bitmap));
        BitmapDescriptor bitmapDescriptor = BitmapDescriptorFactory
                .fromView(MarkerViewUtil.inflateViewByDrawable(context,drawable,markerInfo,num,infoWindowShowType));

//        bitmapDescriptor = BitmapDescriptorFactory.fromResource(R.mipmap.ic_square_gift);

        if (marker != null && bitmapDescriptor != null
                && bitmapDescriptor.getWidth() > 0
                && bitmapDescriptor.getHeight() > 0) {
            if (infoWindowShowType == 1) {
                marker.setIcon(bitmapDescriptor);
            } else if (infoWindowShowType == 2) {
                marker.setIcon(bitmapDescriptor);
            } else {
                if (markerInfo.markerType != Constant.MarkerType.DISTRIBUTION_POINT &&
                        markerInfo.markerType != Constant.MarkerType.MINE_DISTRIBUTION_POINT) {
                    marker.setIcon(bitmapDescriptor);
                }
            }
        }
    }

    @Override
    public void onResourceReady(Bitmap resource, GlideAnimation glideAnimation) {
//        Bitmap circleBitmap = BitmapUtils.toRoundBitmap(resource);
        drawable = new BitmapDrawable(context.getResources(), resource);

        refreshIcon(drawable);
//        refreshIcon(resource);
    }

    public int getDefaultDistributionIcon(DistributionPointInfo info){
        int iconResId = R.mipmap.ic_square_distribution_point_gray;
        if (info == null) return iconResId;

        boolean isLight = info.squareLightFlg == 1 && info.infocompleted;

        String imgName = "tt_ic_square_distribution_" + (isLight ? info.businessType : ("1_" + info.businessType));
        iconResId = context.getResources().getIdentifier(imgName, "mipmap", context.getPackageName());
        //如果没有在"mipmap"下找到imageName,将会返回0
        if (iconResId == 0){
            if (isLight) {
                iconResId = R.mipmap.ic_square_distribution_point;
            } else {
                iconResId = R.mipmap.ic_square_distribution_point_gray;
            }
        }

        return iconResId;
    }

    private int getDefaultIconResId () {
        int iconResId = R.mipmap.ic_avatar_place_holder;
        if (markerInfo == null) return iconResId;
        switch (markerInfo.markerType) {
            case Constant.MarkerType.DISTRIBUTION_POINT:
                iconResId = getDefaultDistributionIcon(markerInfo.distributionPointInfo);
                break;
            case Constant.MarkerType.MINE_DISTRIBUTION_POINT:
                iconResId = getDefaultDistributionIcon(markerInfo.mineDistributionPointInfo);
                break;
        }
        return iconResId;
    }
}
