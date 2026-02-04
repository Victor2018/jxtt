package com.mvp.base.activity;

import android.app.Activity;

import java.util.Stack;

/**
 * @Title: ActivityManager.java
 * @Package com.inter.trade.logic.business
 * @Description: 通付宝应用程序
 * @author cjl
 * @date 2015年1月12日 下午9:45:15
 * @version V1.0
 */
public class ActivityManager {

	/**
	 * 页面的堆栈
	 */
	private static Stack<Activity> sActivityStack = null;

	/**
	 * 单例
	 */
	private static ActivityManager sActivityManager;

	// *************************************************************************
	/**
	 * 【】(初始化activity管理器)
	 */
	// *************************************************************************
	public static void initActivityManager() {
		if (sActivityManager == null) {
			sActivityManager = new ActivityManager();
		}
	}

	// *************************************************************************
	/**
	 * 【】(获取activity管理器的单例)
	 * 
	 * @return
	 */
	// *************************************************************************
	public static synchronized ActivityManager getActivityManager() {
		if (sActivityManager == null) {
			sActivityManager = new ActivityManager();
		}
		return sActivityManager;
	}

	// *************************************************************************
	/**
	 * 【】(activity出栈)
	 * 
	 * @param activity
	 */
	// *************************************************************************
	public void popActivity(Activity activity) {
		if (activity != null) {
			sActivityStack.remove(activity);
		}
	}

	// *************************************************************************
	/**
	 * 【】(结束activity)
	 * 
	 * @param activity
	 */
	// *************************************************************************
	public void endActivity(Activity activity) {
		if (activity != null) {
			activity.finish();
			sActivityStack.remove(activity);
			activity = null;
		}
	}

	// *************************************************************************
	/**
	 * 【】(获得当前显示的activity)
	 * 
	 * @return
	 */
	// *************************************************************************
	public Activity currentActivity() {
		Activity activity = null;
		if (!sActivityStack.empty())
			activity = sActivityStack.lastElement();
		return activity;
	}

	// *************************************************************************
	/**
	 * 【】(activity入栈)
	 * 
	 * @param activity
	 */
	// *************************************************************************
	public void pushActivity(Activity activity) {
		if (sActivityStack == null) {
			sActivityStack = new Stack<Activity>();
		}
		sActivityStack.add(activity);
	}

	// *************************************************************************
	/**
	 * 【】(将所有非指定activity类的activity移除堆栈)
	 * 
	 * @param cls
	 */
	// *************************************************************************
	public void popAllActivityExceptOne(Class<Activity> cls) {
		while (true) {
			Activity activity = currentActivity();
			if (activity == null) {
				break;
			}
			if (activity.getClass().equals(cls)) {
				break;
			}
			popActivity(activity);
		}
	}

	// *************************************************************************
	/**
	 * 【】(将所有非指定activity类的activity结束并将指定activity移除堆栈)
	 * 
	 * @param cls
	 */
	// *************************************************************************
	public void finishAllActivityExceptOne(Class<? extends Activity> cls) {
		while (!sActivityStack.empty()) {
			Activity activity = currentActivity();
			if (activity.getClass().equals(cls)) {
				popActivity(activity);
			} else {
				endActivity(activity);
			}
		}
	}

	/**
	 * 排除两个Activity
	 * @param cls1
	 * @param cls2
	 */
	public void finishAllActivityExceptTow(Class<? extends Activity> cls1,Class<? extends Activity> cls2) {
		while (!sActivityStack.empty()) {
			Activity activity = currentActivity();
			if (activity.getClass().equals(cls1)) {
				popActivity(activity);
			}else if(activity.getClass().equals(cls2)){
				popActivity(activity);
			} else {
				endActivity(activity);
			}
		}
	}

	// *************************************************************************
	/**
	 * 【】(结束所有的activity)
	 */
	// *************************************************************************
	public void finishAllActivity() {
		while (!sActivityStack.empty()) {
			Activity activity = currentActivity();
			endActivity(activity);
		}
	}

	// *************************************************************************
	/**
	 * 【】(获取activity堆栈的深度)
	 * 
	 * @return
	 */
	// *************************************************************************
	public int getActivitystacksize() {
		if (sActivityStack != null) {
			return sActivityStack.size();
		} else {
			return 0;
		}
	}
}
