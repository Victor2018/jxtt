package com.previewlibrary;

import android.content.Context;
import android.graphics.Color;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.OnOutsidePhotoTapListener;
import com.github.chrisbanes.photoview.OnViewTapListener;
import com.previewlibrary.enitity.ThumbViewInfo;
import com.previewlibrary.wight.SmoothImageView;

import java.util.ArrayList;
import java.util.List;


/**
 * @author AJY
 * @date 2019/9/19
 * @description
 */
public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.MPhotoViewHolder> {

    private List<ThumbViewInfo> list = new ArrayList<>();

    private SmoothImageView.onTransformListener listener;

    private Context mContext;

    private int firstIndex = 0;

    public PhotoAdapter(List<ThumbViewInfo> list) {
        super();
        setData(list);
    }

    public SmoothImageView.onTransformListener getListener() {
        return listener;
    }

    public void setListener(SmoothImageView.onTransformListener listener) {
        this.listener = listener;
    }

    public int getFirstIndex() {
        return firstIndex;
    }

    public void setFirstIndex(int firstIndex) {
        this.firstIndex = firstIndex;
    }

    public void setData(List<ThumbViewInfo> list){
        this.list = list;
        if (this.list == null){
            this.list = new ArrayList<>();
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }


    @Override
    public MPhotoViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        this.mContext = parent.getContext();
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_image_photo_item,parent,false);
        MPhotoViewHolder holder = new MPhotoViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(final MPhotoViewHolder holder, int position) {

        final SmoothImageView photoView = holder.imageView;
        Glide.with(mContext).load(list.get(position).getUrl()).placeholder(list.get(position).getBaseImg()).into(photoView);
// 非动画进入的Fragment，默认背景为黑色
        if (firstIndex == position) {
//            rootView.setBackgroundColor(Color.BLACK);
//        } else
            photoView.setMinimumScale(1f);
//        if (isSingleFling) {
            photoView.setOnViewTapListener(new OnViewTapListener() {
                @Override
                public void onViewTap(View view, float x, float y) {
                    if (photoView.checkMinScale()) {
                        transformOut(holder,listener);
                    }
                }
            });
//        }else {
//            photoView.setOnPhotoTapListener(new PhotoViewAttacher.OnPhotoTapListener() {
//                @Override
//                public void onPhotoTap(View view, float x, float y) {
//                    if (photoView.checkMinScale()) {
//                        ((GPreviewActivity) getActivity()).transformOut();
//                    }
//                }
//
//                @Override
//                public void onOutsidePhotoTap() {
//
//                }
//            });
//        }
            photoView.setAlphaChangeListener(new SmoothImageView.OnAlphaChangeListener() {
                @Override
                public void onAlphaChange(int alpha) {
//                    rootView.setBackgroundColor(getColorWithAlpha(alpha / 255f, Color.BLACK));
                }
            });

            photoView.setTransformOutListener(new SmoothImageView.OnTransformOutListener() {
                @Override
                public void onTransformOut() {
                    if (photoView.checkMinScale()) {
                        transformOut(holder,listener);
                    }
                }
            });
        }
    }

        public static int getColorWithAlpha(float alpha, int baseColor) {
            int a = Math.min(255, Math.max(0, (int) (alpha * 255))) << 24;
            int rgb = 0x00ffffff & baseColor;
            return a + rgb;
        }


        public void transformIn(MPhotoViewHolder holder) {
        holder.imageView.transformIn(new SmoothImageView.onTransformListener() {
                @Override
                public void onTransformCompleted(SmoothImageView.Status status) {
//                    rootView.setBackgroundColor(Color.BLACK);
                }
            });
        }

        public void transformOut(MPhotoViewHolder holder,SmoothImageView.onTransformListener listener) {
            holder.imageView.transformOut(listener);
        }

        public void changeBg(MPhotoViewHolder holder,int color) {
            holder.imageView.setBackgroundColor(color);
        }



    public class MPhotoViewHolder extends RecyclerView.ViewHolder{

        public SmoothImageView imageView;


        public MPhotoViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.photoView);
        }
    }

}
