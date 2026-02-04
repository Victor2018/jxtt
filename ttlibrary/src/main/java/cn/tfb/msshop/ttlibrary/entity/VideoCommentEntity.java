package cn.tfb.msshop.ttlibrary.entity;

import java.util.List;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public class VideoCommentEntity {


    /**
     * id : 4681
     * delFlag : 0
     * isNewRecord : false
     * videoId : 495
     * content : 哦哦哦哦哦哦哦
     * likeNum : 4
     * userId : 184976
     * contentTime : 2019-01-04 17:19:44
     * operationTime : 2019-01-04 17:19:44
     * isShow : 0
     * isDel : 0
     * username : 13420065848
     * userLog : https://dgtest.oss-cn-shenzhen.aliyuncs.com/mall/userhead/20181221/1545357445943.jpg
     * isLike : 1
     */

    public int id;
    public int delFlag;
    public boolean isNewRecord;
    public int videoId;
    public String content;
    public int likeNum;
    public int userId;
    public String contentTime;
    public String operationTime;
    public int isShow;
    public int isDel;
    public String username;
    public String userLog;
    public int isLike;
    public int isYy;        		// 是否是运营数据  0-不是  1-是
    public int subCommentCount;
    public List<VideoReplyEntity> clist;
    public int  setPrivacy;         //是否开启隐私保护 0未开启 1开启
    public int videoType;           //评论类型
    public int voiceLength;         //语音评论长度（S）
    public int businessType;        //业务类型:0、视频评论 1、图片评论



    public boolean isOpen;          //是否展开

    public int loadStatus = 0;      //加载状态  0无状态  1加载中 2加载成功  3 加载失败 4有更多 5无更多

    public int pageSize = 10;       //每页加载数量

    public int pageNo = 1;          //当前加载页码
}
