package cn.tfb.msshop.util;

import android.text.TextUtils;

import cn.tfb.msshop.module.login.entity.LoginEntity;
import cn.tfb.msshop.util.cache.AppDataCache;

/**
 * 登录相关逻辑
 *
 * @author ChenGuangChi
 * @data: 2015年6月18日 上午9:45:00
 * @version: V1.0
 */
public class LoginHelper {

    private static LoginEntity sLoginEntitiy;

    public static LoginEntity getLoginEntity() {
        if (null == sLoginEntitiy) {
            synchronized (LoginHelper.class) {
                if (null == sLoginEntitiy) {
                    AppDataCache cache = AppDataCache.getInstance();
                    LoginEntity entitiy = new LoginEntity();
                    entitiy.setLoginToken(cache.getLoginToken());
                    entitiy.setAgentId(cache.getAgentid());
                    entitiy.setUserId(cache.getUserId());
                    entitiy.setRealname(cache.getRealname());
                    entitiy.setUserName(cache.getLoginname());
                    entitiy.setAgentLevel(cache.getAgentLevel());
                    entitiy.setAgentNo(cache.getAgentNo());
                    setLoginEntity(entitiy);
                } else {
                    // 防止报错，空对象，判断用户id是否为空
                    LoginEntity entitiy = new LoginEntity();
                    setLoginEntity(entitiy);
                }
            }
        }
        return sLoginEntitiy;
    }

    public static void setLoginEntity(LoginEntity sLoginEntitiy) {
        LoginHelper.sLoginEntitiy = sLoginEntitiy;
    }

    /**
     * @return boolean
     * @Title: isLogin
     * @Description: TODO(判断当前是否已经登录)
     */
    public static boolean isLogin() {
        AppDataCache cache = AppDataCache.getInstance();
        return !TextUtils.isEmpty(cache.getLoginToken())
                && !TextUtils.isEmpty(cache.getLoginname())
                && !TextUtils.isEmpty(cache.getUserId());
    }
}
