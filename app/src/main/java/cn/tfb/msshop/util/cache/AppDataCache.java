package cn.tfb.msshop.util.cache;

import android.content.Context;
import android.text.TextUtils;

import cn.tfb.msshop.app.MallApplication;
import cn.tfb.msshop.util.LoginHelper;

/**
 * @author cjl
 * @version V1.0
 * @Title: AppDataCache.java
 * @Package cn.tfb.msshop.data.cache
 * @Description: 应用程序数据缓存
 * @date 2015年1月1日 上午9:47:09
 */

public class AppDataCache extends BaseDataCache {

    private static AppDataCache sDataCache;
    private final static String CACHE_NAME = "AppDataCache";

    public final static String LOGIN_NAME = "login_name";
    public final static String LOGIN_PWD = "login_pwd";
    public final static String LOGO = "logo";
    public final static String REAL_NAME = "real_name";
    public final static String MESSAGE = "message";
    public final static String RESULT = "result";
    public final static String USERID = "userId";
    public final static String IS_PAY_PWD = "ispaypwd";
    public final static String AU_TOKEN = "au_token";
    public final static String LOGIN_TOKEN = "login_token";
    public final static String AGENT_ID = "agentid";
    public final static String AGENT_LEVEL = "agentLevel";
    public final static String AGENT_NO = "agentNo";
    public final static String AGENT_TYPE_ID = "agenttypeid";
    public final static String RELATE_AGENT = "relateAgent";
    public final static String REQTOKEN = "reqtoken";
    public final static String RONGIMTOKEN = "rongim_token";
    // 捉红包分享地址
    public final static String RED_PACKET_SHARE_URL = "red_packet_share_url";
    // 是否首次进入应用
    private final static String IS_WELCOME = "is_welcome";
    // 微信支付类型--一元点购和商品支付
    private final static String WXPAY_TYPE = "wxpay_type";
    // 城市数据库是否复制成功
    public final static String IS_ADDRESS_DB_COPY_SUCCESS = "is_address_db_copy_success";
    public final static String JD_ADDRESS = "jd_address";
    public final static String MAIN_GUIDE = "main_guide";
    public final static String TC_GUIDE = "tc_guide";
    private static final String SP_EMPTY_TAG = "<empty>";               // 空白记录标识
    private static final String SP_SEPARATOR = ":-P";                   // 分隔每条历史记录"/-_0_-\\\\"
    private final static String AUTO_TEXT_HISTORY = "auto_text_history";
    private static final int MAX_HISTORY_COUNT = 50;                    // 最大的历史记录数

    public static synchronized AppDataCache getInstance() {
        Context context = MallApplication.getInstance();
        if (sDataCache == null) {
            if (context == null) {
                throw new IllegalArgumentException("context is null!");
            }
            sDataCache = new AppDataCache(context, CACHE_NAME);
        }
        return sDataCache;
    }

    /**
     * @param appContext
     */
    public AppDataCache(Context appContext) {
        super(appContext);

    }

    /**
     * @param appContext
     * @param cacheName
     */
    public AppDataCache(Context appContext, String cacheName) {
        super(appContext, cacheName);

    }

    public void setRedPacketShareUrl(String redPacketShareUrl) {
        super.putString(RED_PACKET_SHARE_URL, redPacketShareUrl);
    }

    public String getRedPacketShareUrl() {
        return super.getString(RED_PACKET_SHARE_URL);
    }

    public void setIsWelcome(boolean isWelcome) {
        super.putBoolean(IS_WELCOME, isWelcome);
    }

    public boolean getIsWelcome() {
        return super.getBoolean(IS_WELCOME);
    }

    public void setIsAddressDbCopySuccess(boolean success) {
        super.putBoolean(IS_ADDRESS_DB_COPY_SUCCESS, success);
    }

    public boolean getIsAddressDbCopySuccess() {
        return super.getBoolean(IS_ADDRESS_DB_COPY_SUCCESS);
    }

    public void setLoginname(String loginname) {
        super.putString(LOGIN_NAME, loginname);
    }

    public String getLoginname() {
        return super.getString(LOGIN_NAME);
    }

    public void setLoginpwd(String loginpwd) {
        super.putString(LOGIN_PWD, loginpwd);
    }

    public String getLoginpwd() {
        return super.getString(LOGIN_PWD);
    }

    public void setLogo(String logo) {
        super.putString(LOGO, logo);
    }

    public String getLogo() {
        return super.getString(LOGO);
    }

    public void setRealname(String realname) {
        super.putString(REAL_NAME, realname);
    }

    public String getRealname() {
        return super.getString(REAL_NAME);
    }

    public void setMessage(String message) {
        super.putString(MESSAGE, message);
    }

    public String getMessage() {
        return super.getString(MESSAGE);
    }

    public void setResult(String result) {
        super.putString(RESULT, result);
    }

    public String getResult() {
        return super.getString(RESULT);
    }

    public void setWXPayType(String WXPayType) {
        super.putString(WXPAY_TYPE, WXPayType);
    }

    public String getWXPayType() {
        return super.getString(WXPAY_TYPE);
    }

    public void setUserId(String userId) {
        super.putString(USERID, userId);
    }

    public String getUserId() {
        return super.getString(USERID);
    }

    public void setIspaypwd(String ispaypwd) {
        super.putString(IS_PAY_PWD, ispaypwd);
    }

    public String getIspaypwd() {
        return super.getString(IS_PAY_PWD);
    }

    public void setAu_token(String au_token) {
        super.putString(AU_TOKEN, au_token);
    }

    public String getAu_token() {
        return super.getString(AU_TOKEN);
    }

    public void setLoginToken(String loginToken) {
        super.putString(LOGIN_TOKEN, loginToken);
    }

    public String getLoginToken() {
        return getString(LOGIN_TOKEN);
    }

    public void setAgentid(String agentid) {
        super.putString(AGENT_ID, agentid);
    }

    public String getAgentid() {
        return super.getString(AGENT_ID);
    }

    public void setAgentLevel(String agentLevel) {
        super.putString(AGENT_LEVEL, agentLevel);
    }

    public String getAgentLevel() {
        return getString(AGENT_LEVEL);
    }

    public void setAgentNo(String agentNo) {
        super.putString(AGENT_NO, agentNo);
    }

    public String getAgentNo() {
        return getString(AGENT_NO);
    }

    public void setAgenttypeid(String agenttypeid) {
        super.putString(AGENT_TYPE_ID, agenttypeid);
    }

    public String getAgenttypeid() {
        return super.getString(AGENT_TYPE_ID);
    }

    public void setRelateAgent(String relateAgent) {
        super.putString(RELATE_AGENT, relateAgent);
    }

    public String getRelateAgent() {
        return super.getString(RELATE_AGENT);
    }

    public void setReqToken(String relateagent) {
        super.putString(REQTOKEN, relateagent);
    }

    public String getReqToken() {
        return super.getString(REQTOKEN);
    }

    public void setRongIMToken(String RONGIMTOKEN) {
        super.putString(RONGIMTOKEN, RONGIMTOKEN);
    }

    public String getRongIMToken() {
        return super.getString(RONGIMTOKEN);
    }

    /**
     * TODO<清除登录信息>
     *
     * @return void
     * @throw
     */
    public void clearLoginStatus() {
        // setLoginname("");
        setAu_token("");
        setMessage("");
        setReqToken("");
        setLoginpwd("");
        setUserId("");
        setAgentid("");
        setAgentLevel("");
        setAgentNo("");
        setRealname("");
        setLogo("");
        setRongIMToken("");
        setLoginToken("");
        LoginHelper.setLoginEntity(null);
    }

}
