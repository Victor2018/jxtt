package cn.tfb.msshop.ttlibrary.util;

import android.app.Activity;

import java.util.ArrayList;
import java.util.List;

public class TTActivityManage {

    private static List<Activity> ucgActList = new ArrayList<>();

    public static void  add(Activity activity){
        if (!ucgActList.contains(activity))
            ucgActList.add(activity);
    }

    public static void remove(Activity activity){
        ucgActList.remove(activity);
    }

    public static void ext(){
        for (Activity activity : ucgActList) {
            activity.finish();
        }
        ucgActList.clear();
    }
}
