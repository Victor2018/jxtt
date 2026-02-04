package cn.tfb.msshop.ttlibrary.widget;

import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/11/18
 * @description
 */
public class TTHomeTownCirclePublishDialog extends BaseDialog implements View.OnClickListener {
    private ControlDrawableTextView mBtnVideo;
    private ControlDrawableTextView mBtnPhoto;
    private ImageView mBtnClose;

    private View.OnClickListener videoListener;
    private View.OnClickListener photoListener;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_home_town_circle_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setGravity(Gravity.BOTTOM);
        setAnimations(R.style.BottomDialog_Animation);
        mBtnVideo = view.findViewById(R.id.btn_video);
        mBtnPhoto = view.findViewById(R.id.btn_photo);
        mBtnClose = view.findViewById(R.id.btn_close);

        mBtnVideo.setOnClickListener(videoListener);
        mBtnPhoto.setOnClickListener(photoListener);

        mBtnClose.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
         if (id == R.id.btn_close){
            dismiss();
        }
    }

    public void setVideoClickListener(View.OnClickListener listener){
        this.videoListener = listener;
        if (mBtnVideo != null){
            mBtnClose.setOnClickListener(listener);
        }
    }

    public void setPhotoClickListener(View.OnClickListener listener){
        this.photoListener = listener;
        if (mBtnPhoto != null){
            mBtnPhoto.setOnClickListener(listener);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        videoListener = null;
        photoListener = null;
    }
}
