package cn.tfb.msshop.ttlibrary.util.points;

import android.app.Activity;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import cn.tfb.msshop.ttlibrary.util.points.entity.PointPathBean;

/**
 * @author AJY
 * @date 2019/9/26
 * @description
 */
public class PointPathListManage {

    private static ArrayList<PointPathBean> pathBeans = new ArrayList<>();


    public static void savePath(Object obj,String page){
        if (pathBeans.size()<1){
            addPath(obj,page);
        }else{
            for (PointPathBean pathBean : pathBeans) {
                if (pathBean.name.equals(obj.getClass().getName()) && pathBean.hashCode == obj.hashCode()){
                    pathBean.Page = page;
                    return;
                }
            }
        }
    }


    public static void addPath(Object obj,String page){
        if (obj!=null){
            PointPathBean pathBean = new PointPathBean();
            pathBean.Page = page;
            pathBean.name = obj.getClass().getName();
            pathBean.hashCode = obj.hashCode();
            pathBeans.add(pathBean);
        }
    }

    public static void removePath(Object obj){
        if (obj==null) return;
        Iterator<PointPathBean> it = pathBeans.iterator();
        while (it.hasNext()){
            PointPathBean bean = it.next();
            if (bean.name.equals(obj.getClass().getName()) && bean.hashCode == obj.hashCode()) {
                it.remove();
            }
        }
    }

    public static void removePath(Object... objects){
        if (objects==null) return;
        for (Object object : objects) {
            removePath(object);
        }
    }

    public static void removePathForName(Object obj){
        if (obj==null) return;
        Iterator<PointPathBean> it = pathBeans.iterator();
        while (it.hasNext()){
            PointPathBean bean = it.next();
            if (bean.name.equals(obj.getClass().getName())) {
                it.remove();
            }
        }
    }

    public static void removeAll(){
        if (pathBeans.size()<1) return;
        PointPathBean bean = pathBeans.get(0);
        pathBeans.clear();
        pathBeans.add(bean);
    }


    public static void setClickName(Object obj,String clickName){
        if (pathBeans.size()<1) return;
        for (PointPathBean pathBean : pathBeans) {
            if (pathBean.name.equals(obj.getClass().getName()) && pathBean.hashCode == obj.hashCode()){
                pathBean.Click = clickName;
                return;
            }
        }
    }

    public static void setClickName(String clickName){
        if (pathBeans.size()<1) return;
        pathBeans.get(pathBeans.size()-1).Click = clickName;
    }

    public static void addIgnoreInTop(Object obj,String page){
        if (pathBeans.size()<1){
            addPath(obj,page);
        }else{
            if (!pathBeans.get(pathBeans.size() - 1).name.equals(obj.getClass().getName())) {
                addPath(obj,page);
            }
        }
    }

    public static List<PointPathBean> getPathList(){
        return new ArrayList<>(pathBeans);
    }
}
