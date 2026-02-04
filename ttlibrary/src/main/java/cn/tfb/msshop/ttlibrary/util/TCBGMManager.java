package cn.tfb.msshop.ttlibrary.util;

import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.tencent.liteav.basic.log.TXCLog;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;

/**
 * Created by vinsonswang on 2017/12/8.
 */

public class TCBGMManager {
    private static final String TAG = "TCBgmManager";
    private boolean isLoading;
    private SharedPreferences mPrefs = PreferenceManager.getDefaultSharedPreferences(TTConfig.getApplication());
    private List<LoadBgmListener> list;

    private static class TCBgmMgrHolder {
        private static TCBGMManager instance = new TCBGMManager();
    }

    public static TCBGMManager getInstance() {
        return TCBgmMgrHolder.instance;
    }

    /**
     * 根据bgmList，获取本地已保存过的路径
     *
     * @param bgmInfoList
     */
    public void getLocalPath(List<MusicEntity> bgmInfoList) {
        if (bgmInfoList == null || bgmInfoList.size() == 0) {
            return;
        }
        for (MusicEntity tcbgmInfo : bgmInfoList) {
            tcbgmInfo.setLocalPath(mPrefs.getString(tcbgmInfo.getId() + "", ""));
            if (!tcbgmInfo.getLocalPath().equals("")) {
                tcbgmInfo.status = MusicEntity.STATE_DOWNLOADED;
            }
        }
    }

    public void downloadBgmInfo(final String bgmName, final int bgmId, final int position, String url, final int type) {
        TCBGMDownloadProgress tcbgmDownloadProgress = new TCBGMDownloadProgress(bgmName, position, url);
        tcbgmDownloadProgress.start(new TCBGMDownloadProgress.Downloadlistener() {
            @Override
            public void onDownloadFail(String errorMsg) {
                List<LoadBgmListener> loadBgmListenerList = null;
                synchronized (TCBGMManager.this) {
                    loadBgmListenerList = list;
                }
                for (LoadBgmListener loadBgmListener : loadBgmListenerList) {
                    loadBgmListener.onDownloadFail(position, errorMsg, type);
                }
            }

            @Override
            public void onDownloadProgress(int progress) {
                TXCLog.i(TAG, "downloadBgmInfo, progress = " + progress);
                List<LoadBgmListener> loadBgmListenerList = null;
                synchronized (TCBGMManager.this) {
                    loadBgmListenerList = list;
                }
                if (loadBgmListenerList != null) {
                    for (LoadBgmListener loadBgmListener : loadBgmListenerList) {
                        loadBgmListener.onDownloadProgress(position, progress, type);
                    }
                }
            }

            @Override
            public void onDownloadSuccess(String filePath) {
                TXCLog.i(TAG, "onDownloadSuccess, filePath = " + filePath);
                List<LoadBgmListener> loadBgmListenerList = null;
                synchronized (TCBGMManager.this) {
                    loadBgmListenerList = list;
                }
                if (loadBgmListenerList != null) {
                    for (LoadBgmListener loadBgmListener : loadBgmListenerList) {
                        loadBgmListener.onBgmDownloadSuccess(position, filePath, type);
                    }
                }
                // 本地保存，防止重复下载
                synchronized (TCBGMManager.this) {
                    mPrefs.edit().putString(bgmId + "", filePath).apply();
                }
            }
        });

    }

    public void addOnLoadBgmListener(LoadBgmListener loadBgmListener) {
        synchronized (this) {
            if (list == null) list = new ArrayList<>();
            list.add(loadBgmListener);
        }
    }

    public void removeListener(LoadBgmListener loadBgmListener) {
        if (list != null) {
            list.remove(loadBgmListener);
        }
    }

    public void removeListener() {
        list = null;
    }

    public interface LoadBgmListener {
        void onBgmDownloadSuccess(int position, String filePath, int type);

        void onDownloadFail(int position, String errorMsg, int type);

        void onDownloadProgress(int position, int progress, int type);
    }
}
