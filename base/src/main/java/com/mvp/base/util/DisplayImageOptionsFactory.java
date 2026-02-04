///*
// * @Title:  DisplayImageOptionsFactory.java
// * @Copyright:  XXX Co., Ltd. Copyright YYYY-YYYY,  All rights reserved
// * @Description:  TODO<请描述此文件是做什么的>
// * @author:  ChenGuangChi
// * @data:  2015年6月18日 下午4:48:20
// * @version:  V1.0
// */
//package com.mvp.base.util;
//
//import android.graphics.Bitmap.Config;
//
//import com.mvp.base.R;
//
//import com.nostra13.universalimageloader.core.assist.ImageScaleType;
//import com.nostra13.universalimageloader.core.display.RoundedBitmapDisplayer;
//
///**
// * 图片显示选项的生成类
// *
// * @data: 2015年6月18日 下午4:48:20
// * @version: V1.0
// */
//public class DisplayImageOptionsFactory {
//
//	private static DisplayImageOptions sOperator;
//	private static int sResId;
//
//	/**
//	 * @Title: getInstance
//	 * @Description: 同步获取图片加载选项的单例
//	 * @return DisplayImageOptions
//	 */
//	public static synchronized DisplayImageOptions getInstance() {
//		return getInstance(R.mipmap.ic_default_img);
//	}
//
//	/**
//	 * @Title: getInstance
//	 * @Description: 同步获取图片加载选项的单例
//	 * @param resId
//	 * @return DisplayImageOptions
//	 */
//	public static synchronized DisplayImageOptions getInstance(int resId) {
//		if (sOperator == null || sResId != resId) {
//			sResId = resId;
//			sOperator = new DisplayImageOptions.Builder()
//					.showImageOnLoading(resId).showImageForEmptyUri(resId)
//					.showImageOnFail(resId).cacheInMemory(true)
//					.cacheOnDisk(true).build();
//		}
//		return sOperator;
//	}
//
//
//	public static DisplayImageOptions build() {
//		DisplayImageOptions options = new DisplayImageOptions.Builder()
//				// .showImageForEmptyUri(R.main.res.drawable.ad_unload)
//				.showImageOnFail(R.mipmap.ic_default_img)
//				.showImageOnLoading(R.mipmap.ic_default_img)
//				.showImageForEmptyUri(R.mipmap.ic_default_img)
//				// resource or main.res.drawable
//				// .showImageOnLoading(R.main.res.drawable.image).resetViewBeforeLoading(false)
//				// // default
//				.cacheInMemory(true)
//				// default
//				.cacheOnDisk(true)
//				// default
//				.considerExifParams(false)
//				// default
//				.imageScaleType(ImageScaleType.EXACTLY)
//				.bitmapConfig(Config.RGB_565)// default
//				.build();
//		return options;
//	}
//
//	public static DisplayImageOptions build(RoundedBitmapDisplayer roundedBitmapDisplayer) {
//		DisplayImageOptions options = new DisplayImageOptions.Builder()
//				// .showImageForEmptyUri(R.main.res.drawable.ad_unload)
//				.showImageOnFail(R.mipmap.ic_default_img)
//				.showImageOnLoading(R.mipmap.ic_default_img)
//				.showImageForEmptyUri(R.mipmap.ic_default_img)
//				// resource or main.res.drawable
//				// .showImageOnLoading(R.main.res.drawable.image).resetViewBeforeLoading(false)
//				// // default
//				.cacheInMemory(true)
//				// default
//				.cacheOnDisk(true)
//				// default
//				.considerExifParams(false)
//				// default
//				.imageScaleType(ImageScaleType.EXACTLY)
//				.bitmapConfig(Config.RGB_565)// default
//				.displayer(roundedBitmapDisplayer)//是否设置为圆角，弧度为多少
//				.build();
//		return options;
//	}
//
//	public static DisplayImageOptions build(int resId) {
//		DisplayImageOptions options = new DisplayImageOptions.Builder()
//				// .showImageForEmptyUri(R.main.res.drawable.ad_unload)
//				.showImageOnFail(resId)
//				.showImageOnLoading(resId)
//				.showImageForEmptyUri(resId)
//				// resource or main.res.drawable
//				// .showImageOnLoading(R.main.res.drawable.image).resetViewBeforeLoading(false)
//				// // default
//				.cacheInMemory(true)
//				// default
//				.cacheOnDisk(true)
//				// default
//				.considerExifParams(false)
//				// default
//				.imageScaleType(ImageScaleType.EXACTLY)
//				.bitmapConfig(Config.RGB_565)// default
//				.build();
//		return options;
//	}
//}
