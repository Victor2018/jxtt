package cn.tfb.msshop.ttlibrary.util.square;
/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: RandomUtil
 * Author: Victor
 * Date: 2019/11/29 11:32
 * Description:
 * -----------------------------------------------------------------
 */

public class RandomUtil {

    /**
     * @param x
     * @param y
     * @param type
     * @return 获取一个[x,y)的double类型的随机数
     */
    public static double getDoubleRandom(double x,double y,int type) {
        double result = 0;
        switch (type) {
            case 0://左闭右开
                result = x + Math.random() * (y - x);
                break;
            case 1://左开右闭
                result = y - Math.random() * (y - x);
                break;
            case 2://左闭右闭
                result = x + Math.random() * y % (y - x + 1);
                break;
            case 3://左开右开
                result = (y - Math.random()) % y;
                break;
        }
        return result;
    }
    /**
     * @param x
     * @param y
     * @param type
     * @return 获取一个[x,y)的double类型的随机数
     */
    public static double getIntRandom(int x,int y,int type) {
        int result = 0;
        switch (type) {
            case 0://左闭右开
                result = x + (int)(Math.random() * (y - x));
                break;
            case 1://左开右闭
                result = y - (int)(Math.random() * (y - x));
                break;
            case 2://左闭右闭
                result = x + (int)(Math.random() * (y - x + 1));
                break;
            case 3://左开右开
                result = (int)((y - Math.random()) % y);
                break;
        }
        return result;
    }
}
