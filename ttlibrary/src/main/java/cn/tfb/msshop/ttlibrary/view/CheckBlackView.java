package cn.tfb.msshop.ttlibrary.view;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicDetailView.java
 * Author: Victor
 * Date: 2019/3/22 11:21
 * Description:
 * -----------------------------------------------------------------
 */
public interface CheckBlackView<T> {
    void OnCheckBlack(T data, String msg,int type);
}
