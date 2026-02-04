package com.mvp.base.constant;

import android.os.Environment;

/**
 * @Title: SdcardConfig.java
 * @Package com.inter.trade.data.config
 * @Description: sd卡配置
 * @author cjl
 * @date 2015年1月12日 下午9:45:15
 * @version V1.0
 */

public class SdcardConfig {

	/**
	 * sdcard
	 */
	public static final String SDCARD_FOLDER = Environment
			.getExternalStorageDirectory().toString();

	/**
	 * 根目录
	 */
	public static final String ROOT_FOLDER = SDCARD_FOLDER + "/base/";

	/**
	 * 缓存目录
	 */
	public static final String CACHE_FOLDER = ROOT_FOLDER + "cache/";

	/**
	 * 网页缓存目录
	 */
	public static final String WEB_CACHE_FOLDER = ROOT_FOLDER + "webCache/";

	/**
	 * 数据库缓存目录
	 */
	public static final String DB_CACHE_FOLDER = ROOT_FOLDER + "dbCache/";

	/**
	 * 城市的数据库地址
	 */
	public static final String ADDRESS_DB_CACHE_FILE = ROOT_FOLDER
			+ "dbCache/address.db";

	/**
	 * 相片目录
	 */
	public static final String PHOTO_FOLDER = ROOT_FOLDER + "photo/";

	/**
	 * 日志目录
	 */
	public static final String LOG_FOLDER = ROOT_FOLDER + "log/";

	/**
	 * 用户目录
	 */
	public static final String USER_FOLDER = ROOT_FOLDER + "user/";

	/**
	 * 安装apk目录
	 */
	public static final String APK_FOLDER = ROOT_FOLDER + "apk/";

	private static SdcardConfig sSdcardConfig;

	public static synchronized SdcardConfig getInstance() {
		if (sSdcardConfig == null) {
			sSdcardConfig = new SdcardConfig();
		}
		return sSdcardConfig;
	}
}
