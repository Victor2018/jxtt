package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.mvp.base.listener.ISelectItemListener;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;

/**
 * @author AJY
 * @date 2019/3/20
 * @description
 */
public class TTShareUtil {

    public static void shareToWeChat(final Context context, final boolean isToWechat, final String title, final String desc, final String url, final String pic, final int defaultPicRes) {

        if (TTWechatHelper.get(context).checkWXAppISInstalled()) {
            new Thread(new Runnable() {

                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    TTWechatHelper.get(context).sendwebpage(
                            title,
                            desc,
                            url,
                            pic,
                            defaultPicRes,
                            isToWechat);
                }
            }).start();
        } else {
            List<String> items = new ArrayList<String>();
            items.add("立即前往下载");
            PromptHelper.showSelectItemDialog(context,
                    "检测到你的手机还没有安装微信,是否现在安装?", items, true,
                    new ISelectItemListener() {

                        @Override
                        public void onSelectItem(String value, int position) {
                            // TODO Auto-generated method stub
                            Uri uri = Uri
                                    .parse("market://details?provinceid=com.tencent.mm");
                            Intent it = new Intent(Intent.ACTION_VIEW, uri);
                            context.startActivity(it);
                        }
                    });
        }
    }

    public static void shareImage2WeChat(final Context context, final String title, final String imgUrl,final boolean isToWechat) {

        if (TTWechatHelper.get(context).checkWXAppISInstalled()) {
            new Thread(new Runnable() {

                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    if (TextUtils.isEmpty(imgUrl)) return;
                    String filePath = imgUrl;
                    if (imgUrl.endsWith("http")) {
                        filePath = downloadImg(imgUrl);
                    }
                    File file = new File(filePath);
                    if (file == null) {
                        showShareErrorTip(context,"分享失败，文件不存在");
                        return;
                    }
                    Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
                    if (bmp == null) {
                        showShareErrorTip(context,"分享失败，文件不存在");
                        return;
                    }
                    TTWechatHelper.get(context).sendImageReq(
                            title,file,
                            isToWechat);
                }
            }).start();
        } else {
            List<String> items = new ArrayList<String>();
            items.add("立即前往下载");
            PromptHelper.showSelectItemDialog(context,
                    "检测到你的手机还没有安装微信,是否现在安装?", items, true,
                    new ISelectItemListener() {

                        @Override
                        public void onSelectItem(String value, int position) {
                            // TODO Auto-generated method stub
                            Uri uri = Uri
                                    .parse("market://details?provinceid=com.tencent.mm");
                            Intent it = new Intent(Intent.ACTION_VIEW, uri);
                            context.startActivity(it);
                        }
                    });
        }
    }


    public static void shareTTVideToWeChat(final Context context, final boolean isToWechat, final String title, final String desc, final String url, final String pic){
        if (TTWechatHelper.get(context).checkWXAppISInstalled()) {
            new Thread(new Runnable() {

                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    byte[] picBytes;
                    try {
                        Bitmap bmp = BitmapFactory.decodeStream(new URL(pic)
                                .openStream());
                            picBytes = BitmapUtils.bmpToByteArray32k(compositeBitmap(bmp,TTWechatHelper.THUMB_SIZE), true, 32);
                    } catch (Exception ee) {
                        ee.printStackTrace();
                        Bitmap logo =  BitmapFactory.decodeResource(TTConfig.getApplication().getResources(),
                                R.mipmap.tt_img_share_logo);
                        picBytes = BitmapUtils.bmpToByteArray32k(logo,true,32);
                        logo.recycle();
                    }

                    TTWechatHelper.get(context).sendTTVideoWebPage(
                            title,
                            desc,
                            url,
                            picBytes,
                            isToWechat);
                }
            }).start();
        } else {
            List<String> items = new ArrayList<String>();
            items.add("立即前往下载");
            PromptHelper.showSelectItemDialog(context,
                    "检测到你的手机还没有安装微信,是否现在安装?", items, true,
                    new ISelectItemListener() {

                        @Override
                        public void onSelectItem(String value, int position) {
                            // TODO Auto-generated method stub
                            Uri uri = Uri
                                    .parse("market://details?provinceid=com.tencent.mm");
                            Intent it = new Intent(Intent.ACTION_VIEW, uri);
                            context.startActivity(it);
                        }
                    });
        }
    }


    public static void shareToQQ(final Context context, final String title, final String desc, final String url, final String pic, final int defaultPicRes) {
        if (TTQQHelper.getInstance(context).isQQClientAvailable(context)) {
            new Thread(new Runnable() {

                @Override
                public void run() {
                    //title 为空会导致qqsdk直接crash这里给个默认值
                    String shareTitle = title;
                    if (TextUtils.isEmpty(shareTitle)) {
                        shareTitle = AppUtil.getAppName(context);
                    }

                    String sharePicUrl = pic;
                    if (TextUtils.isEmpty(sharePicUrl)) {
                        if (defaultPicRes !=0)
                        sharePicUrl = saveLogo(defaultPicRes);
                    }

                    TTQQHelper.getInstance(context).share(
                            url,
                            shareTitle,
                            sharePicUrl,
                            desc, null);
                }
            }).start();
        } else {
            PromptHelper.showTipDialog(context, "", "您没有安装QQ客户端", "前往下载", "取消", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (view.getId() == R.id.dialog_btn_sure) {
                        // TODO Auto-generated method stub
                        Uri uri = Uri.parse("market://details?id=com.tencent.qq");
                        Intent it = new Intent(Intent.ACTION_VIEW, uri);
                        context.startActivity(it);
                    }
                }
            });
        }
    }
    public static void shareImageToQQ(final Context context,final String url) {
        if (TTQQHelper.getInstance(context).isQQClientAvailable(context)) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    if (TextUtils.isEmpty(url)) return;
                    String filePath = url;
                    if (url.startsWith("http")) {
                        filePath = downloadImg(url);
                    }

                    File file = new File(filePath);
                    if (!file.exists()) {
                        showShareErrorTip(context,"分享失败，文件不存在");
                        return;
                    }
                    Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
                    if (bmp == null) {
                        showShareErrorTip(context,"分享失败，文件不存在");
                        return;
                    }
                    TTQQHelper.getInstance(context).shareImg(filePath, null);
                }
            }).start();
        } else {
            PromptHelper.showTipDialog(context, "", "您没有安装QQ客户端", "前往下载", "取消", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (view.getId() == R.id.dialog_btn_sure) {
                        // TODO Auto-generated method stub
                        Uri uri = Uri.parse("market://details?id=com.tencent.qq");
                        Intent it = new Intent(Intent.ACTION_VIEW, uri);
                        context.startActivity(it);
                    }
                }
            });
        }
    }


    public static void shareTTVideoToQQ(final Context context, final String title, final String desc, final String url, final String pic) {

        if (TTQQHelper.getInstance(context).isQQClientAvailable(context)) {
            new Thread(new Runnable() {

                @Override
                public void run() {
                    String sharePicUrl = pic;
                    try {
                        if (TextUtils.isEmpty(sharePicUrl)) {
                            File file = new File(getLogoPath());
                            if (!file.exists()) {
                                FileUtils.CopyAssets(TTConfig.getApplication(), "tt_file/tt_img_share_logo.png", getLogoPath());
                            }
                            sharePicUrl = getLogoPath();
                        } else {
                            Bitmap bmp = BitmapFactory.decodeStream(new URL(pic)
                                    .openStream());
                            sharePicUrl = saveBitmap(compositeBitmap(bmp,TTWechatHelper.THUMB_SIZE), getLogoPath());
                            bmp.recycle();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    TTQQHelper.getInstance(context).share(
                            url,
                            title,
                            sharePicUrl,
                            desc, null);
                }
            }).start();
        } else {
            PromptHelper.showTipDialog(context, "", "您没有安装QQ客户端", "前往下载", "取消", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (view.getId() == R.id.dialog_btn_sure) {
                        // TODO Auto-generated method stub
                        Uri uri = Uri.parse("market://details?id=com.tencent.qq");
                        Intent it = new Intent(Intent.ACTION_VIEW, uri);
                        context.startActivity(it);
                    }
                }
            });
        }
    }


    private static Bitmap compositeBitmap(Bitmap bitmap, int edgeLength){
        // 图片合成-画布 先去画A 再去画B
        Bitmap bit = centerSquareScaleBitmap(bitmap,edgeLength);

        Bitmap alterBitmap = Bitmap.createBitmap(bit.getWidth(),
                bit.getHeight(), bit.getConfig());
        Canvas canvas = new Canvas(alterBitmap);
        Paint paint = new Paint();
        paint.setColor(Color.BLACK);

        canvas.drawBitmap(bit, 0,0, paint);

        Bitmap ic_luncher = BitmapFactory.decodeResource(TTConfig.getApplication().getResources(),
                R.mipmap.tt_icon_share_play);
        int h = 42;
        int w = (int) (((double)ic_luncher.getWidth()/ic_luncher.getHeight())*h);


        Rect r1 = new Rect(0,0,ic_luncher.getWidth(),ic_luncher.getHeight());

        Rect r2 = new Rect((canvas.getWidth()-w)/2,(canvas.getHeight()-h)/2,(canvas.getWidth()+w)/2,(canvas.getHeight()+h)/2);

//		canvas.drawBitmap(ic_luncher, (bitmap.getWidth()-ic_luncher.getWidth())/2,(bitmap.getHeight()-ic_luncher.getHeight())/2, paint);
        canvas.drawBitmap(ic_luncher,r1,r2,paint);
        return alterBitmap;
    }

    /**

     * @param bitmap      原图
     * @param edgeLength  希望得到的正方形部分的边长
     * @return  缩放截取正中部分后的位图。
     */
    public static Bitmap centerSquareScaleBitmap(Bitmap bitmap, int edgeLength)
    {
        if(null == bitmap || edgeLength <= 0)
        {
            return  null;
        }
        int widthOrg = bitmap.getWidth();
        int heightOrg = bitmap.getHeight();
        int minSize = widthOrg>heightOrg?heightOrg:widthOrg;

        if (widthOrg == edgeLength && heightOrg == edgeLength) return bitmap;
        if (widthOrg == heightOrg){
            return Bitmap.createScaledBitmap(bitmap,edgeLength,edgeLength,true);
        }else {
            Bitmap nBit = Bitmap.createBitmap(bitmap, (widthOrg - minSize) / 2, (heightOrg - minSize) / 2, minSize, minSize);
            bitmap.recycle();
            if (nBit.getHeight()!=edgeLength || nBit.getWidth()!=edgeLength){
                Bitmap newBit = Bitmap.createScaledBitmap(nBit,edgeLength,edgeLength,true);
                nBit.recycle();
                return newBit;
            }else{
                return nBit;
            }
        }
    }

    private static String saveBitmap(Bitmap bitmap, String path) {
        File filePic;
        try {
            filePic = new File(path);
            if (!filePic.exists()) {
                filePic.getParentFile().mkdirs();
                filePic.createNewFile();
            }
            FileOutputStream fos = new FileOutputStream(filePic);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
            bitmap.recycle();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            bitmap.recycle();
            return null;
        }
        Log.e("saveImg",path);
        return filePic.getPath();
    }

    private static String saveLogo(int resId){
        File file = new File(getShareLogo(resId));
        if (!file.exists()) {
           return saveDrawable(resId);
        }
        if (file.exists() && file.length()>0) {
            return file.getAbsolutePath();
        }
        return null;
    }

    private static String saveDrawable(int resId){
        BitmapDrawable d = (BitmapDrawable) TTConfig.getApplication().getResources().getDrawable(resId);
        Bitmap img = d.getBitmap();
        String path = getShareLogo(resId);
        try{
            OutputStream os = new FileOutputStream(path);
            img.compress(Bitmap.CompressFormat.PNG, 100, os);
            os.close();
            return path;
        }catch(Exception e) {
            Log.e("TAG", "", e);
        }
        return "";
    }

    private static String getShareLogo(int resId){
        return getFileDir() +resId +".png";
    }

    private static String getFileDir(){
        return TTConfig.getApplication().getExternalFilesDir("dir") + File.separator;
    }

    private static String getLogoPath() {
        return TTConfig.SHARE_PIC_SAVE_FOLDER + File.separator + "share_logo.png";
    }


    /**
     * 下载图片到本地
     * @param imgUrl
     * @return
     */
    private static String downloadImg(String imgUrl) {
        String filePath = Environment.getExternalStorageDirectory() + "/jxtt/" + System.currentTimeMillis() + ".png";
        URL url = null;
        try {
            url = new URL(imgUrl);
            URLConnection con = url.openConnection();
            InputStream is = con.getInputStream();
            File file = new File(filePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            FileOutputStream fos = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int size = is.read(buffer);
            while (size != -1) {
                fos.write(buffer, 0, size);
                size = is.read(buffer);
            }
            fos.close();
            is.close();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return filePath;
    }

    private static void showShareErrorTip (final Context context,final String message) {
        MainHandler.get().runMainThread(new Runnable() {
            @Override
            public void run() {
                PromptHelper.showToast(context,message);
            }
        });
    }


}
