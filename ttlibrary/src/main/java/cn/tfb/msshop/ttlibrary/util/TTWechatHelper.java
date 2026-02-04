package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextUtils;
import android.util.Log;

import com.tencent.mm.sdk.modelmsg.SendMessageToWX;
import com.tencent.mm.sdk.modelmsg.WXImageObject;
import com.tencent.mm.sdk.modelmsg.WXMediaMessage;
import com.tencent.mm.sdk.modelmsg.WXTextObject;
import com.tencent.mm.sdk.modelmsg.WXWebpageObject;
import com.tencent.mm.sdk.openapi.IWXAPI;
import com.tencent.mm.sdk.openapi.WXAPIFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;

/**
 * @author zouxin
 * @version V1.0
 * @Title: WechatHelper.java
 * @Package com.inter.trade.logic.business
 * @Description: 微信辅助类
 * @date 2016-2-28 下午2:37:45
 */

public class TTWechatHelper {

	private static final String APP_ID = "wx3eb0205626d5d7c5";

	/**
	 * 图片大小
	 */
	public static final int THUMB_SIZE = 150;

	public static final int SMALL_THUMB_SIZE = 100;

//	private static WechatHelper instance;

//	private Context context;

	private IWXAPI wxapi;

	private TTWechatHelper(Context con) {
		wxapi = WXAPIFactory.createWXAPI(con, APP_ID, true);
		wxapi.registerApp(APP_ID);
	}

	/**
	 * 获取微信服务的实例
	 * 
	 * @param context
	 * @return
	 */
	public static TTWechatHelper get(Context context) {
//		if (instance == null) {
			return new TTWechatHelper(context);
//		}
//		return instance;
	}

//	public static void onDestroy(Context context) {
//		get(context).destroy();
//	}
//
//	public void destroy() {
//		if (instance != null) {
//			wxapi = null;
//			instance = null;
//		}
//	}

	/**
	 * 获取微信API实例
	 * 
	 * @return
	 */
	public IWXAPI getWXAPI() {
		return this.wxapi;
	}

	/**
	 * 检查微信是否安装
	 * 
	 * @return boolean
	 * @throw
	 */
	public boolean checkWXAppISInstalled() {
		if (wxapi == null)
			return false;
		if (wxapi.isWXAppInstalled()) {
			return true;
		}
		return false;
	}

	/**
	 * @Title: sendImageReq
	 * @Description: TODO(分享图片到微信)
	 * @param title
	 * @param imgfile
	 * @param isSendToWX
	 * @return void
	 */
	public void sendImageReq(String title, File imgfile, boolean isSendToWX) {

		WXImageObject imgObj = new WXImageObject();
		imgObj.setImagePath(imgfile.getAbsolutePath());

		WXMediaMessage msg = new WXMediaMessage();
		msg.mediaObject = imgObj;
		msg.title = title;
		msg.description = title;

		Bitmap bmp = BitmapFactory.decodeFile(imgfile.getAbsolutePath());

		Bitmap thumbBmp = Bitmap.createScaledBitmap(bmp, THUMB_SIZE,
				THUMB_SIZE, true);
		bmp.recycle();
		msg.thumbData = BitmapUtils.bmpToByteArray(thumbBmp, true);

		SendMessageToWX.Req req = new SendMessageToWX.Req();
		req.transaction = buildTransaction("img");
		req.message = msg;
		req.scene = isSendToWX ? SendMessageToWX.Req.WXSceneSession
				: SendMessageToWX.Req.WXSceneTimeline;
		wxapi.sendReq(req);
	}

	/**
	 * @Title: sendCustomImageReq
	 * @Description: TODO(分享自定义大小图片到微信)
	 * @param title
	 * @param imgfile
	 * @param isSendToWX
	 * @return void
	 */
	public void sendCustomImageReq(String title, File imgfile,
			boolean isSendToWX) {

		WXImageObject imgObj = new WXImageObject();
		imgObj.setImagePath(imgfile.getAbsolutePath());

		WXMediaMessage msg = new WXMediaMessage();
		msg.mediaObject = imgObj;
		msg.title = title;
		msg.description = title;

		Bitmap bmp = BitmapFactory.decodeFile(imgfile.getAbsolutePath());
		Bitmap thumbBmp = Bitmap.createScaledBitmap(bmp, SMALL_THUMB_SIZE,
				SMALL_THUMB_SIZE * bmp.getHeight() / bmp.getWidth(), true);
		bmp.recycle();
		msg.thumbData = BitmapUtils.bmpToByteArray(thumbBmp, true);

		SendMessageToWX.Req req = new SendMessageToWX.Req();
		req.transaction = buildTransaction("img");
		req.message = msg;
		req.scene = isSendToWX ? SendMessageToWX.Req.WXSceneSession
				: SendMessageToWX.Req.WXSceneTimeline;
		wxapi.sendReq(req);
	}

	/**
	 * @Title: sendwebpage
	 * @Description: TODO(分享图文连接到微信)
	 * @param titletext
	 * @param destext
	 * @param url
	 * @param picUrl
	 * @param isSendToWX
	 *            true:发送到微信朋友，false:发送到朋友圈
	 * @return void
	 */
	public void sendwebpage(String titletext, String destext, String url,
			String picUrl,int defaultPicRes, boolean isSendToWX) {
		try {
			WXWebpageObject webpage = new WXWebpageObject();
			webpage.webpageUrl = url;
			WXMediaMessage msg = new WXMediaMessage(webpage);
			if(isSendToWX){
				msg.title = titletext;// 标题会显示
			}else{
				msg.title = destext ;// 标题会显示
			}
			if (TextUtils.isEmpty(msg.title)) {
				msg.title = "家乡头条";
			}
			msg.description = destext;// 简介也会显示
			try {
				Bitmap bmp = BitmapFactory.decodeStream(new URL(picUrl)
						.openStream());
				msg.thumbData = BitmapUtils.bmpToByteArray32k(centerSquareScaleBitmap(bmp,TTWechatHelper.THUMB_SIZE), true, 32);
			} catch (Exception ee) {
				ee.printStackTrace();
				if (defaultPicRes!=0) {
                    Bitmap logo = BitmapFactory.decodeResource(TTConfig.getApplication().getResources(),
                            defaultPicRes);
                    msg.thumbData = BitmapUtils.bmpToByteArray32k(centerSquareScaleBitmap(logo,TTWechatHelper.THUMB_SIZE), true, 32);
                }
			}
			SendMessageToWX.Req req = new SendMessageToWX.Req();
			req.transaction = buildTransaction("webpage");
			req.message = msg;
			req.scene = isSendToWX ? SendMessageToWX.Req.WXSceneSession
					: SendMessageToWX.Req.WXSceneTimeline;
			wxapi.sendReq(req);
		} catch (Exception e) {
			e.printStackTrace();
			Log.e("tag", e.getMessage());
		}
	}


	/**
	 * @Title: sendwebpage
	 * @Description: TODO(分享图文连接到微信)
	 * @param titletext
	 * @param destext
	 * @param url
	 * @param isSendToWX
	 *            true:发送到微信朋友，false:发送到朋友圈
	 * @return void
	 */
	public void sendTTVideoWebPage(String titletext, String destext, String url,
							byte[] pic, boolean isSendToWX) {
		try {
			WXWebpageObject webpage = new WXWebpageObject();
			webpage.webpageUrl = url;
			WXMediaMessage msg = new WXMediaMessage(webpage);
			if(isSendToWX){
				msg.title = titletext;// 标题会显示
			}else{
				msg.title = destext ;// 标题会显示
			}
			msg.description = destext;// 简介也会显示

			msg.thumbData = pic;
			SendMessageToWX.Req req = new SendMessageToWX.Req();
			req.transaction = buildTransaction("webpage");
			req.message = msg;
			req.scene = isSendToWX ? SendMessageToWX.Req.WXSceneSession
					: SendMessageToWX.Req.WXSceneTimeline;
			wxapi.sendReq(req);
		} catch (Exception e) {
			e.printStackTrace();
			Log.e("tag", e.getMessage());
		}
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


	/**
	 * 分享文本至微信
	 * @param s
	 * @param isSendToWX
	 */
	public void sendText(String s,boolean isSendToWX){
		WXTextObject object = new WXTextObject(s);
		SendMessageToWX.Req req = new SendMessageToWX.Req();
		WXMediaMessage msg = new WXMediaMessage(object);
//                设置描述
		msg.description = s;
		req.transaction = buildTransaction("text");
		req.scene = isSendToWX ? SendMessageToWX.Req.WXSceneSession
				: SendMessageToWX.Req.WXSceneTimeline;
		req.message = msg;
		wxapi.sendReq(req);
	}


	private String buildTransaction(final String type) {
		return (type == null) ? String.valueOf(System.currentTimeMillis())
				: type + System.currentTimeMillis();
	}

}
