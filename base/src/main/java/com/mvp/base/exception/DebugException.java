package com.mvp.base.exception;/**
 * Created by fengyin on 7/11/16.
 */

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-11 10:33
 * @package com.ccb.svca.base.exception
 * @description DebugException
 * @params
 */
public class DebugException extends RuntimeException {
    public DebugException() {

    }
    public DebugException(String msg){
        super(msg);
    }
}

