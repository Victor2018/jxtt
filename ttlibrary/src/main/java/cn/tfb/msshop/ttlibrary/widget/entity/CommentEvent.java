package cn.tfb.msshop.ttlibrary.widget.entity;

import cn.tfb.msshop.ttlibrary.entity.VideoCommentEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoReplyEntity;

public class CommentEvent {
    public static final int TYPE_GET_NUM = 1;
    public static final int TYPE_ADD_COMMENT = 0;
    public static final int TYPE_ADD_REPLY = 2;
    public static final int TYPE_ADD_REPLY_SECOND = 3;
    public static final int TYPE_LIKE_REPLY = 4;

    public int videoId;
    public int type;
    public int commentNum;
    public int position;

    public int businessType = 0;

    public int childPosition;

    public int like;

    public int toUserId;
    public String toUserName;
    public int fromCommentId;
    public int toCommentId;

    public String contextString;

    public VideoReplyEntity entity;

    public VideoCommentEntity commentEntity;

    public CommentEvent(int videoId,int position,int businessType) {
        this.videoId = videoId;
        this.position = position;
        this.type = TYPE_ADD_COMMENT;
        this.businessType = businessType;
    }

    public CommentEvent(int type,String contextString) {
        this.type = type;
        this.contextString = contextString;

    }

    public CommentEvent(int videoId, int type, int commentNum,int position,int businessType) {
        this.videoId = videoId;
        this.type = type;
        this.commentNum = commentNum;
        this.position = position;
        this.businessType = businessType;

    }

    public CommentEvent(int videoId, int type, int position, int toUserId, int fromCommentId, int toCommentId, String toUserName,String contextString,int businessType) {
        this.videoId = videoId;
        this.type = type;
        this.commentNum = commentNum;
        this.position = position;
        this.toUserId = toUserId;
        this.toUserName = toUserName;
        this.fromCommentId = fromCommentId;
        this.toCommentId = toCommentId;
        this.contextString = contextString;
        this.businessType = businessType;
    }


    public CommentEvent(int videoId, int type, int position, int childPosition, int fromCommentId, int toCommentId,int like,int businessType) {
        this.videoId = videoId;
        this.type = type;
        this.position = position;
        this.childPosition = childPosition;
        this.fromCommentId = fromCommentId;
        this.toCommentId = toCommentId;
        this.like = like;
        this.businessType = businessType;
    }
}
