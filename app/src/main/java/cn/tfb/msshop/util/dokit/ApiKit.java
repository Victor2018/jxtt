package cn.tfb.msshop.util.dokit;

import android.content.Context;
import android.content.Intent;
import android.telecom.GatewayInfo;

import com.didichuxing.doraemonkit.kit.Category;
import com.didichuxing.doraemonkit.kit.IKit;

import cn.tfb.msshop.R;
import cn.tfb.msshop.net.netWork.Network;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.util.cache.AppDataCache;

/**
 * @author AJY
 * @date 2019/8/5
 * @description
 */
public class ApiKit implements IKit {

    private TTConstant.NetType netType;

    public ApiKit(TTConstant.NetType type){
        netType = type;
    }


    @Override
    public int getCategory() {
        return Category.BIZ;
    }

    @Override
    public int getName() {
        int strRes;
        if (netType == null){
            return R.string.tt_logout_string;
        }
        switch (netType){
            case DEV:
                 strRes = R.string.tt_dokit_api_dev;
                break;
            case TEST:
                strRes = R.string.tt_dokit_api_test;
                break;
            case TEST_NET:
                strRes = R.string.tt_dokit_api_net_test;
                break;
            case UAT:
                strRes = R.string.tt_dokit_api_uat;
                break;
            case RELEASE:
                strRes = R.string.tt_dokit_api_release;
                break;
            default:
                strRes = R.string.tt_logout_string;
                break;
        }
        return strRes;
    }

    @Override
    public int getIcon() {
        return R.mipmap.ic_launcher;
    }

    @Override
    public void onClick(Context context) {
        if (netType == TTConfig.netType) return;
        if (netType != null){
            TTConfig.useJenkinsConfig = false;
            switch (netType){
                case UAT:
                case RELEASE:
                    Network.isRelease = true;
                    break;
                case DEV:
                case TEST:
                case TEST_NET:
                default:
                    Network.isRelease = false;
                    break;
            }
        }

        AppDataCache.getInstance().clearLoginStatus();
        TTConfig.userAccount = null;
        TTConfig.setUserHomeTown(null);
        TTConfig.setHomeNumber(null);

        if (netType != null && netType != TTConfig.netType) {
            Network.refreshRetrofit = true;
            TTNetWork.refreshRetrofit = true;
            TTConfig.setNetType(netType);
        }
        TTVideoActUtils.exitAll();
        context.sendBroadcast(new Intent(BroadcastAction.ACTION_LOGIN_OUT_ACTION));
    }

    @Override
    public void onAppInit(Context context) {

    }
}
