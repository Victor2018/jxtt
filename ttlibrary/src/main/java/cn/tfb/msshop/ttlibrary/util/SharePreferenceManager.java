package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.text.TextUtils;

import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import cn.tfb.msshop.ttlibrary.TTConfig;

/**
 * @author Bill xiang
 * @description 本地SharePreference管理類
 * @date 2019/3/8
 * @modify
 */

public class SharePreferenceManager {

    private static SharePreferenceManager instance;
    private SharedPreferences sharedPreferences;
    private final String name = "dg_share_data_v1";// 配置文件名
    private static final Object lock = new Object();
    private final int mode = Context.MODE_PRIVATE;// 读取模式，该为私有模式，只有本项目才能访问

    interface SharePreferenceInterface {
        String ADDRESS_BOOK = "address_book";
        String SEARCH_HISTORY = "search_history";
        String SEARCH_BGM_HISTORY = "search_bgm_history";
        String FIRST_LOOK = "first_look";
        String VIDEO_LISB_GUIDE = "video_lib_guide";
        String FIRST_READ_RECORD_GUIDE = "first_read_record_guide";
        String SEARCH_RESULT_TAB = "search_result_tab";
        String HOT_PAGE_NO = "hot_page_no";
        String RECOMMEND_PAGE_NO = "recommend_page_no";
        String RECOMMEND_LIMIT = "recommend_limit";
        String UUID = "phone_uuid";
        String FIRST_OPEN_CROP = "first_open_crop";
    }

    /**
     * 初始化文件名和读取模式
     */
    private SharePreferenceManager() {
        Context context = TTConfig.getApplication();
        if (null != context) {
            sharedPreferences = TTConfig.getApplication().getSharedPreferences(name, mode);
        } else {
            throw new IllegalArgumentException("context is null!");
        }
    }

    /**
     * 初始化工具
     *
     * @return
     */
    public static SharePreferenceManager getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (null == instance) {
                    instance = new SharePreferenceManager();
                }
            }
        }
        return instance;
    }

    /**
     * 移除某个字段
     */
    public void removeKey(String key) {
        sharedPreferences.edit().remove(key).apply();
    }

    /**
     * 清空配置文件
     */
    public void clearSharePreference() {
        sharedPreferences.edit().clear().apply();
    }

    /**
     * 注册配置文件改变监听器
     */
    public void registerOnSharePreferenceChangerListener(
            OnSharedPreferenceChangeListener listener) {
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener);
    }

    /**
     * 解除注册配置文件改变监听器
     */
    public void unregisterOnSharePreferenceChangerListener(
            OnSharedPreferenceChangeListener listener) {
        sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener);
    }

    /**
     * 得到联系人缓存json字符串
     */
    public String getAddressBook() {
        return sharedPreferences.getString(SharePreferenceInterface.ADDRESS_BOOK, "");
    }

    /**
     * 保存联系人缓存json字符串
     *
     * @param value
     */
    public void putAddressBook(String value) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString(SharePreferenceInterface.ADDRESS_BOOK, value);
        edit.apply();
    }

    /**
     * 得到搜索历史记录缓存
     */
    public String getSearchHistory() {
        return sharedPreferences.getString(SharePreferenceInterface.SEARCH_HISTORY, "");
    }

    /**
     * 保存搜素历史记录缓存
     *
     * @param value
     */
    public void putSearchHistory(String value) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString(SharePreferenceInterface.SEARCH_HISTORY, value);
        edit.apply();
    }

    /**
     * 清除搜素历史记录缓存
     */
    public void removeSearchHistory() {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.remove(SharePreferenceInterface.SEARCH_HISTORY);
        edit.apply();
    }

    /**
     * 得到音樂搜索历史记录缓存
     */
    public String getBgmSearchHistory() {
        return sharedPreferences.getString(SharePreferenceInterface.SEARCH_BGM_HISTORY, "");
    }

    /**
     * 清除搜素音樂历史记录缓存
     */
    public void removeSearchBgmHistory() {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.remove(SharePreferenceInterface.SEARCH_BGM_HISTORY);
        edit.apply();
    }


    /**
     * 保存音樂搜素历史记录缓存
     *
     * @param value
     */
    public void putBgmSearchHistory(String value) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString(SharePreferenceInterface.SEARCH_BGM_HISTORY, value);
        edit.apply();
    }

    public boolean getFirstLook() {
        return sharedPreferences.getBoolean(SharePreferenceInterface.FIRST_LOOK, true);
    }

    public void setHasLook() {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putBoolean(SharePreferenceInterface.FIRST_LOOK, false);
        edit.apply();
    }

    public boolean getFirstReadRecordGuide() {
        return sharedPreferences.getBoolean(SharePreferenceInterface.FIRST_READ_RECORD_GUIDE, true);
    }

    public void setReadRecordGuide() {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putBoolean(SharePreferenceInterface.FIRST_READ_RECORD_GUIDE, false);
        edit.apply();
    }

    /**
     * 得到视频库的引导
     */
    public boolean getVideoLibGuide() {
        return sharedPreferences.getBoolean(SharePreferenceInterface.VIDEO_LISB_GUIDE, true);
    }


    /**
     * 得到搜索结果页面 用户选中的tab
     */
    public int getSearchReusltTab() {
        return sharedPreferences.getInt(SharePreferenceInterface.SEARCH_RESULT_TAB, 0);
    }

    /**
     * 修改或新增视频库的引导
     *
     * @param value
     */
    public void putVideoLibGuide(boolean value) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putBoolean(SharePreferenceInterface.VIDEO_LISB_GUIDE, value);
        edit.apply();
    }

    /**
     * 记录搜索结果页面 用户选中的tab
     *
     * @param position
     */
    public void putSearchReusltTab(int position) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putInt(SharePreferenceInterface.SEARCH_RESULT_TAB, position);
        edit.apply();
    }


    public void setHotPageNo(int pageNo) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putInt(SharePreferenceInterface.HOT_PAGE_NO, pageNo);
        edit.apply();
    }

    public int getHotPageNo() {
        return sharedPreferences.getInt(SharePreferenceInterface.HOT_PAGE_NO, 1);
    }

    /**
     * 页码自增
     */
    public void pageNoInc() {
        setHotPageNo(getHotPageNo() + 1);
    }

    /**
     * 页码还原
     */
    public void pageNoRestore() {
        setHotPageNo(1);
    }


    public void setRecommendPageNo(int pageNo) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putInt(SharePreferenceInterface.RECOMMEND_PAGE_NO, pageNo);
        edit.apply();
    }

    public int getRecommendPageNo() {
        return sharedPreferences.getInt(SharePreferenceInterface.RECOMMEND_PAGE_NO, 1);
    }

    /**
     * 页码自增
     */
    public void recommendPageNoInc() {
        setRecommendPageNo(getRecommendPageNo() + 1);
    }

    /**
     * 页码还原
     */
    public void recommendPageNoRestore() {
        setRecommendPageNo(1);
    }

    public void setRecommendLimit(int limit) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putInt(SharePreferenceInterface.RECOMMEND_LIMIT, limit);
        edit.apply();
    }

    public int getRecommendLimit() {
        return sharedPreferences.getInt(SharePreferenceInterface.RECOMMEND_LIMIT, 0);
    }

    /**
     * 保存UUID
     *
     * @param uuid
     */
    public void setUUID(String uuid) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString(SharePreferenceInterface.UUID, uuid);
        edit.apply();
    }

    /**
     * 获取UUID
     *
     * @return
     */
    public String getUUID() {
        String uuid = sharedPreferences.getString(SharePreferenceInterface.UUID, "");
        if (TextUtils.isEmpty(uuid)) {
            uuid = UUID.randomUUID().toString();
            uuid = uuid.replace("-", "");
            setUUID(uuid);
        }
        return uuid;
    }

    /**
     * 是否第一次启动裁剪
     *
     * @return
     */
    public boolean getFirstOpenCropPage() {
        return sharedPreferences.getBoolean(SharePreferenceInterface.FIRST_OPEN_CROP, true);
    }

    /**
     * 保存已启动裁剪
     */
    public void setOpenCrop() {
        sharedPreferences.edit().putBoolean(SharePreferenceInterface.FIRST_OPEN_CROP, false).apply();
    }

    /**
     * 保存搜索记录到本地
     *
     * @param word
     */
    public List<String> saveSearchHistory(String word) {
        try {
            if (word == null || TextUtils.isEmpty(word)) {
                return null;
            }
            List<String> historyList = JSON.parseArray(SharePreferenceManager.getInstance().getSearchHistory(), String.class);
            if (historyList != null) {
                //超过八条就删除最后一条，并且插入到第一条
                for (int i = 0; i < historyList.size(); i++) {
                    if (historyList.get(i).equals(word)) {
                        historyList.add(0, historyList.remove(i));
                        SharePreferenceManager.getInstance().putSearchHistory(JSON.toJSONString(historyList));
                        return historyList;
                    }
                }
                if (historyList.size() == 10) {
                    historyList.remove(historyList.size() - 1);
                }
                historyList.add(0, word);
            } else {
                historyList = new ArrayList<>();
                historyList.add(word);
            }
            SharePreferenceManager.getInstance().putSearchHistory(JSON.toJSONString(historyList));
            return historyList;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
//    /**
//     * 保存集合
//     *
//     * @param value
//     */
//    public void putAdFailureList(ArrayList<String> value) {
//        SharedPreferences.Editor edit = sharedPreferences.edit();
//        edit.putInt(SharePreferenceInterface.AD_FAILURE_LIST_SIZE, value.size());
//        for (int i = 0; i < value.size(); i++) {
//            edit.putString(SharePreferenceInterface.AD_FAILURE_LIST + i, value.get(i));
//        }
//        edit.commit();
//    }
//
//    /**
//     * 获取集合
//     *
//     * @param
//     */
//    public ArrayList<String> getAdFailureList() {
//        int adSize = sharedPreferences.getInt(SharePreferenceInterface.AD_FAILURE_LIST_SIZE, 0);
//        ArrayList<String> adList = new ArrayList<>();
//        for (int i = 0; i < adSize; i++) {
//            adList.add(sharedPreferences.getString(SharePreferenceInterface.AD_FAILURE_LIST + i, ""));
//        }
//        return adList;
//    }
}
