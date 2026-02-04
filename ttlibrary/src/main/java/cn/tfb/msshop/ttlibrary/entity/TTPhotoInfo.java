package cn.tfb.msshop.ttlibrary.entity;

import android.text.TextUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author AJY
 * @date 2019/10/15
 * @description
 */
public class TTPhotoInfo implements Serializable {

    public String address;                      //发布地址
    public int cityId;                          //城市ID
    public int countyId;                        //县编码
    public int delAdminId;
    public String delTime;                      //删除时间
    public String height;                       //图片高度,顺序对应imagesUrl字段,多个用逗号隔开
    public int id;
    public int imagesCount;                     // 图片张数
    public String imagesExplain;                //图片说明
    public String imagesUrl;                    //图片地址,多个图片地址用逗号分隔开
    public int isAdmin;                         // 是否为管理员发布:1=是,0=否 ,
    public int isCheck;                         // 是否审核（0.未审核 1.已经审核 2.审核不通过）
    public int isDel;                           //是否删除（0.正常 1已删除）
    public int isShelf;                         //是否上下架 0下架 1上架
    public String issueTime;                    //发布时间
    public String label;                        //标签
    public int lastOperatAdminid;               //
    public double latitude;                        //纬度
    public double longitude;                       //经度
    public String name;                         //发布者姓名
    public String phone;                        //发布者手机号码
    public int proId;                           //省编码
    public String remark;                       //备注
    public int streetId;                        //街道编码(即：乡镇编码)
    public String updateTime;                   //
    public int userId;                          //
    public int userType;                        //发布者类型:1、表示站长2、表示记录员0、表示普通用户,3表示店长,5表示管理员,4预备站长 ,
    public String width;                        //图片宽度,顺序对应imagesUrl字段,多个用逗号隔开

    public int isFollow;                        //是否关注

    public String city;                         //城市名
    public int commentNum;
    public String county;                       //县(区)名
    public int isLike;                          //是否点赞
    public int likeCount;                       //点赞数量
    public int playNum;                         //播放量
    public String province;                     //省名
    public int shareNum;                        //分享数
    public String town;                         //镇（街道）名
    public String userLogo;                     //用户头像
    public String userName;                     //用户昵称
    public int setPrivacy;                      //是否开启隐私 0-关闭   1-开启


    public List<String> getImageUrlList(){
        if (TextUtils.isEmpty(imagesUrl)) return null;
        List<String> list = new ArrayList<>();
        String[] imgs = imagesUrl.split(",");
        for (String img : imgs) {
            if (!"".equals(img)){
                list.add(img);
            }
        }
        return list;
    }

    public String getFirstImgUrl(){
        List<String> list = getImageUrlList();
        if (list!=null && list.size()>0){
            return list.get(0);
        }
        return "";
    }


    @Override
    public boolean equals(Object obj) {
        if (obj instanceof TTPhotoInfo){
            return this.id == ((TTPhotoInfo) obj).id;
        }
        return super.equals(obj);
    }
}
