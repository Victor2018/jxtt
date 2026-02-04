package cn.tfb.msshop.ttlibrary.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mvp.base.activity.ActivityManager;
import com.mvp.base.util.ActivityUtil;

import java.lang.ref.SoftReference;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;

/**
 * @author AJY
 * @date 2019/3/25
 * @description
 */
public class ActManager {

    private static class Holder{
        private static ActManager instance = new ActManager();
    }

    public static ActManager getInstance(){
        return Holder.instance;
    }

    private ActManager(){

    }

    private Stack<Activity> activityStack;


    /**
     * 关闭除了mainAct以外的页面
     */
    public void finishMainOtherThan() {
        try {
            Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
            ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            TTVideoActUtils.exitAll();
        }
    }
    /**
     * 添加Activity到堆栈
     */
    public void addActivity(Activity activity) {
        if (activityStack == null) {
            activityStack = new Stack<>();
        }
        activityStack.add(activity);
    }

    /**
     * 移除Activity
     */
    public void removeActivity(Activity activity){
        if (activityStack != null) {
            activityStack.remove(activity);
        }
    }


    /**
     * 获取栈顶Activity（堆栈中最后一个压入的）
     */
    public Activity getTopActivity() {
        return activityStack.lastElement();
    }

    /**
     * 结束栈顶Activity（堆栈中最后一个压入的）
     */
    public void finishTopActivity() {
        Activity activity = activityStack.lastElement();
        finishActivity(activity);
    }

    /**
     * 结束指定类名的Activity
     *
     * @param cls
     */
    public void finishActivity(Class<?> cls) {
        Iterator iterator = activityStack.iterator();
        while (iterator.hasNext()) {
            Activity activity = (Activity) iterator.next();
            if (activity.getClass().equals(cls)) {
                iterator.remove();
                activity.finish();
            }
        }
    }

    /**
     * 结束所有Activity
     */
    @SuppressWarnings("WeakerAccess")
    public void finishAllActivity() {
        for (int i = 0, size = activityStack.size(); i < size; i++) {
            if (null != activityStack.get(i)) {
                activityStack.get(i).finish();
            }
        }
        activityStack.clear();
    }

    /**
     * 退出应用程序
     */
    public void appExit() {
        try {
            finishAllActivity();
            System.exit(0);
            android.os.Process.killProcess(android.os.Process.myPid());

        } catch (Exception e) {
        }
    }

    /**
     * 结束指定的Activity
     */
    public void finishActivity(Activity activity) {
        if (activity != null) {
            activityStack.remove(activity);
            activity.finish();
            activity = null;
        }
    }

    /**
     * 得到指定类名的Activity
     */
    public Activity getActivity(Class<?> cls) {
        for (Activity activity : activityStack) {
            if (activity.getClass().equals(cls)) {
                return activity;
            }
        }
        return null;
    }

}
