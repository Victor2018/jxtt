package cn.tfb.msshop.ttlibrary.util.square;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;

import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.opensource.svgaplayer.SVGADynamicEntity;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteFrameEntity;
import com.opensource.svgaplayer.utils.SVGARect;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.BitmapUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;

/**
 * Created by Administrator on 2016/7/9.
 */
public class LotteryImageGenerator extends SimpleTarget<Bitmap> {
    private String TAG = "LotteryImageGenerator";
    private Context mContext;
    private SVGAImageView mSVGAImageView;
    private SVGADynamicEntity mSVGADynamicEntity;
    private OnLotteryImageModifyListener mOnLotteryImageModifyListener;

    public LotteryImageGenerator(Context context, SVGAImageView svgaImageView,
                                 SVGADynamicEntity svgaDynamicEntity,OnLotteryImageModifyListener listener) {
        mContext = context;
        mSVGAImageView = svgaImageView;
        mSVGADynamicEntity = svgaDynamicEntity;
        mOnLotteryImageModifyListener = listener;
    }


    private void refreshImage(Bitmap bitmap) {
        Loger.e(TAG,"LotteryAnimationHelper-refreshImage()......" );
        if (bitmap == null) {
            bitmap = getRoundedCornerBitmap(BitmapFactory.decodeResource(mContext.getResources(),
                    R.mipmap.ic_avatar_place_holder),50);
        }
        bitmap = getRoundedCornerBitmap(bitmap,50f);

//        Bitmap oldBm = mSVGAVideoEntity.getImages$library_release().get("shop-img");

        if (mSVGADynamicEntity == null) {
            mSVGADynamicEntity = new SVGADynamicEntity();
        }
        mSVGADynamicEntity.setDynamicImage(bitmap,"shop-img");
//        mSVGAImageView.setVideoItem(mSVGAVideoEntity,mSVGADynamicEntity);


      /*  List<SVGAVideoSpriteEntity> list = mSVGAVideoEntity.getSprites$library_release();
        for (SVGAVideoSpriteEntity it : list) {
            if (it.getImageKey().equals("shop-img")) {
                for (SVGAVideoSpriteFrameEntity svgFrame : it.getFrames()) {
                    svgFrame.setLayout(new SVGARect(svgFrame.getLayout().getX(), svgFrame.getLayout().getY(), oldBm.getWidth(), oldBm.getHeight()));
                }
            }
        }*/
        Loger.e(TAG,"LotteryAnimationHelper-refreshImage()-complete......" );
        if (mOnLotteryImageModifyListener != null) {
            mOnLotteryImageModifyListener.OnLotteryImageModify(mSVGADynamicEntity);
        }

    }

    @Override
    public void onResourceReady(Bitmap resource, GlideAnimation glideAnimation) {
        refreshImage(resource);
    }

    public interface OnLotteryImageModifyListener {
        void OnLotteryImageModify(SVGADynamicEntity entity);
    }

    public Bitmap getRoundedCornerBitmap(Bitmap bitmap,float roundPx){

        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(), bitmap
                .getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final int color = 0xff424242;
        final Paint paint = new Paint();
        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        final RectF rectF = new RectF(rect);

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        canvas.drawRoundRect(rectF, roundPx, roundPx, paint);

        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);

        return output;
    }
}
