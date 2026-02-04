package cn.tfb.msshop.ttlibrary.entity;

/**
 * @author AJY
 * @date 2019/4/18
 * @description
 */
public class VideoReplyEntity {


    /**
     * id : 36
     * videoId : 5731
     * fcommentId : 42636
     * fromUserId : 3092547
     * fromUserName : 183****0105
     * toUserId : 0
     * content : 摸腿痛等
     * likeNum : 0
     * createTime : 1555556970000
     * isDel : 0
     * isLike : 2
     * createTimeStr : 2019-04-18 11:09:30
     * fromUserLog : http://diangou.oss-cn-shenzhen.aliyuncs.com/mall/userhead/20190313/1552456161601.jpg
     */

    public int id;
    public int videoId;
    public int fcommentId;
    public int fromUserId;
    public String fromUserName;
    public int toUserId;
    public String content;
    public int likeNum;
    public long createTime;
    public int isDel;
    public int isLike;
    public String createTimeStr;
    public String fromUserLog;
    public String toUserName;
    public int fromUserSetPrivacy;          //回复用户是否开启隐私保护 0未开启 1开启
    public int toUserSetPrivacy;            //被回复用户是否开启隐私保护 0未开启 1开启

}
