package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.text.TextUtils;

import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;

/**
 * @author AJY
 * @date 2019/12/6
 * @description
 */
public class TTPasterManager {

    private SharedPreferences spf;

    private static class TPMHolder{
        private static TTPasterManager instance = new TTPasterManager();
    }

    public static TTPasterManager getInstance() {
        return TPMHolder.instance;
    }

    private TTPasterManager(){
        spf = TTConfig.getApplication().getSharedPreferences("sp_paster",Context.MODE_PRIVATE);
    }

    public void getLocalPath(List<TTVideoPasterInfo> list){
        if (list == null|| list.size()<1 || spf == null) return;
        for (TTVideoPasterInfo info : list) {
            info.localPath = spf.getString(info.pasterUrl,"");
            if (!TextUtils.isEmpty(info.localPath)){
                info.hasDownload = true;
            }
        }
    }

    public void saveLocal(TTVideoPasterInfo info){
        if (spf == null || info == null) return;
        spf.edit().putString(info.pasterUrl,info.localPath).apply();
    }

}
