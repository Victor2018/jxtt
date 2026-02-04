package cn.tfb.msshop.ttlibrary.util;

import android.app.Activity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


public class TTVideoActUtils {

    private static List<Activity> list = new ArrayList<>();

    public static void addTTActivity(Activity activity){
        if (!list.contains(activity))
            list.add(activity);
    }

    public static void removeActivity(Activity activity){
        list.remove(activity);
    }

    public static void exitAll(){
        for (Activity activity : list) {
            activity.finish();
        }
        list.clear();
    }

    public static void exitAllIgnore(Class clazz){
        Iterator<Activity> it = list.iterator();
        while (it.hasNext()){
            Activity ac = it.next();
            if (!ac.getClass().equals(clazz)){
                ac.finish();
                it.remove();
            }
        }
    }

    public static void exitForName(Class... clazzs){
        if (clazzs == null) return;
        for (Class clazz : clazzs) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getClass().equals(clazz)){
                    list.get(i).finish();
                    list.remove(i);
                    break;
                }
            }
        }
    }

    public static boolean haveActivityForClass(Class clazz){
        if (list ==null || clazz ==null) return false;
        for (Activity activity : list) {
            if (activity.getClass().equals(clazz)) {
                return true;
            }
        }
        return false;
    }
}
