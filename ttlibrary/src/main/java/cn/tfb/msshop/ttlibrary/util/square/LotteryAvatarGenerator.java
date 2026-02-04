package cn.tfb.msshop.ttlibrary.util.square;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.opensource.svgaplayer.SVGADynamicEntity;
import com.opensource.svgaplayer.SVGAImageView;
import cn.tfb.msshop.ttlibrary.util.BitmapUtils;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteFrameEntity;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.Loger;

/**
 * Created by Administrator on 2016/7/9.
 */
public class LotteryAvatarGenerator extends SimpleTarget<Bitmap> {
    private String TAG = "LotteryAvatarGenerator";
    private Context mContext;
    private SVGAImageView mSVGAImageView;
    private OnLotteryAvatarModifyListener mOnLotteryAvatarModifyListener;

    public LotteryAvatarGenerator(Context context, SVGAImageView svgaImageView,
                                  OnLotteryAvatarModifyListener listener) {
        mContext = context;
        mSVGAImageView = svgaImageView;
        mOnLotteryAvatarModifyListener = listener;
    }


    private void refreshAvatar(Bitmap bitmap) {
        Loger.e(TAG,"LotteryAnimationHelper-refreshAvatar()......" );
        if (bitmap == null) {
            bitmap = BitmapUtils.getCircleBitmap(BitmapFactory.decodeResource(mContext.getResources(),R.mipmap.ic_avatar_place_holder));
        }
        bitmap = BitmapUtils.getCircleBitmap(bitmap);

//        Bitmap oldBm = mSVGAVideoEntity.getImages$library_release().get("touxiang");
        SVGADynamicEntity mDynamicEntity = new SVGADynamicEntity();
        mDynamicEntity.setDynamicImage(bitmap,"touxiang");
//        mSVGAImageView.setVideoItem(mSVGAVideoEntity,mDynamicEntity);


       /* List<SVGAVideoSpriteEntity> list = mSVGAVideoEntity.getSprites$library_release();
        for (SVGAVideoSpriteEntity it : list) {
            if (it.getImageKey().equals("touxiang")) {
                for (SVGAVideoSpriteFrameEntity svgFrame : it.getFrames()) {
                    svgFrame.setLayout(new SVGARect(svgFrame.getLayout().getX(), svgFrame.getLayout().getY(), oldBm.getWidth(), oldBm.getHeight()));
                }
            }
        }*/
        Loger.e(TAG,"LotteryAnimationHelper-refreshAvatar()-complete......" );
        if (mOnLotteryAvatarModifyListener != null) {
            mOnLotteryAvatarModifyListener.OnLotteryAvatarModify(mDynamicEntity);
        }

    }

    @Override
    public void onResourceReady(Bitmap resource, GlideAnimation glideAnimation) {
        refreshAvatar(resource);
    }

    public interface OnLotteryAvatarModifyListener {
        void OnLotteryAvatarModify(SVGADynamicEntity entity);
    }
}
