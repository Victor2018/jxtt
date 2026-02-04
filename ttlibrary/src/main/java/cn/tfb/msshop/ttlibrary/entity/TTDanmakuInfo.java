package cn.tfb.msshop.ttlibrary.entity;

/**
 * @author AJY
 * @date 2019/12/10
 * @description
 */
public class TTDanmakuInfo {

    public int id;
    public int ownerId;     //弹幕所属用户ID
    public String ownerName;    //弹幕所属用户名
    public String headUrl;      //弹幕所属用户头像
    public String pasterUrl;    //弹幕所属用户头像装饰
    public String content;  //内容
    public String color;    //颜色
    public String font;     //字体
    public long sendTime;   //发送时间
    public int handle;      //handle
    public int upTimes;    //1:当前用户没处理，2:当前用户点赞了该弹幕，3:当前用户踩了该弹幕 ,
    public int downTimes;  // 弹幕被踩次数 ,
    public int pid;
    public int isValid;// 弹幕是否有需要和谐的内容（黄赌毒、广告等），0代表没有，1代表有 ,
}
