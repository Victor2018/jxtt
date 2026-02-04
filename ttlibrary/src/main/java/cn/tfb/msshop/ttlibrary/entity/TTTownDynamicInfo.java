package cn.tfb.msshop.ttlibrary.entity;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author AJY
 * @date 2019/11/16
 * @description
 */
public class TTTownDynamicInfo  implements MultiItemEntity {
    //多Item适配器需要 类型
    public static final int TYPE_VIDEO = 0;             //短视频
    public static final int TYPE_SINGLE_IMAGE = 1;      //单张图片图文
    public static final int TYPE_MULTI_IMAGE = 2;       //多张图片图文


    public int agentLevel;          //代理商等级
    public String explain;          //文字描述
    public String headportrait;     //头像
    public int id;                  //内容ID （视频、图文ID）
    public long issueTime;        //发布时间
    public int resourceType;        //内容类型（ 0、视频 1、图片 ）
    public String resourceUrl;      //内容地址 （视频为视频地址，图文为图片地址集合）
    public int userId;              //发布用户ID
    public String userName;         //发布用户名
    public String resourceLogo;     //视频封面图  仅内容为视频（0）时才有值
    public int setPrivacy;  //是否开启隐私 0-关闭   1-开启
    public int headPicType;

    @Override
    public int getItemType() {
        if (resourceType == 0){
            return TYPE_VIDEO;
        }else{
            String[] imgs = resourceUrl.split(",");
            if (imgs.length==1){
                return TYPE_SINGLE_IMAGE;
            }else{
                return TYPE_MULTI_IMAGE;
            }
        }
    }

    public List<String> getImagesList(){
        if (resourceType == 0) return null;
        return new ArrayList<>(Arrays.asList(resourceUrl.split(",")));
    }
}

