package cn.tfb.msshop.ttlibrary.util;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.FilterInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoBeautyInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;

/**
 * @author AJY
 * @date 2019/11/8
 * @description 记录已拍摄的信息
 */
public class TTUCGRecodeHelper {

    private static class Holder{
        private static TTUCGRecodeHelper instance = new TTUCGRecodeHelper();
    }

    private TTUCGRecodeHelper(){}

    private static TTUCGRecodeHelper instance;

    public static TTUCGRecodeHelper getInstance(){
        if (instance == null){
            instance = Holder.instance;
        }
        return instance;
    }

    public List<Integer> videoPauseMake = new ArrayList<>();

    public FilterInfo filterInfo;

    public int beautyStyle = 1;

    public float beautyWhite = 3;   //美白
    public float beautyRuddy = 3;   //红润
    public float beautyBuffing = 3; //光滑


    public void resetBeauty(){
        beautyWhite = 3;
        beautyBuffing = 3;
        beautyRuddy = 3;
    }

    public void clear(){
        videoPauseMake.clear();
        filterInfo = null;
        resetBeauty();
    }
}
