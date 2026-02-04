package cn.tfb.msshop.ttlibrary;

import android.content.Context;

import com.amap.api.location.AMapLocation;

public interface UserDataHelper {
    //返回用户ID
    String getUserId();

    //返回是否登陆
    boolean isLogin();

    //返回用户昵称
    String getUserName();

    //返回用户Token
    String getUserLoginToken();

    //返回用户头像地址
    String getUserHeadPic();

    //返回代理ID
    String getAgentId();

    //返回代理等级
    String getAgentLevel();

    //获取用户缓存的定位位置
    String getLocation();

    //缓存用户定位信息
    void saveLocation(AMapLocation location);

    //用户未登录时调用
    void noUserLoginDo(Context context);

    //获取用户手机号码
    String getUserPhone();

    //是否绑定手机号码
    void isBindPhone(Context context,TTBindPhoneStatusListener listener);

    //获取用户是否实名
    boolean getUserReal();

    //跳转到聊天功能页面
    void intentImAct(Context context, String phone, String userName, String logo);

    //跳转到聊天列表功能页面
    void intentImListAct(Context context);

    //获取未读消息
    void getMsgCount();

    //url拼接用户信息
    String encryptUserInfoIntoURL(Context context, String url);

    //获取此用户与登录用户是否是好友关系。
    void judgeFriend(int userId, String phone, TTIMListener listener);

    //添加好友
    void addFriends(int userId, String phone, TTIMListener listener);

    //修改用户头像
    void updateUserHead(String sdCardPath, TTUpdateHeadListener listener);
}
