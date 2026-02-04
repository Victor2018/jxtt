package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: UserVoteInfo.java
 * Author: Victor
 * Date: 2019/3/23 11:31
 * Description:
 * -----------------------------------------------------------------
 */
public class UserVoteInfo {
    public int id;
    public int userId;
    public int remainingVotes;//剩余票数
    public int watch;//观看视频剩余次数
    public int share;//分享视频剩余次数
    public int comment;//评论剩余次数
    public int praise;//点赞剩余次数
    public int login;
}
