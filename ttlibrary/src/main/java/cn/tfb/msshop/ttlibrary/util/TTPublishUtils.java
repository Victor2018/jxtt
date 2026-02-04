package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.fragment.TouTiaoFragment;
import cn.tfb.msshop.ttlibrary.net.listener.IBeanResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.videoUpload.TXUGCPublish;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PPublishVideoBean;
import tv.danmaku.ijk.media.player.pragma.Pragma;

public class TTPublishUtils {
    private TXUGCPublishTypeDef.TXPublishParam param;

    public TTPublishUtils(TXUGCPublishTypeDef.TXPublishParam param){
        this.param = param;
    }

    public void startPublish(){
        if (param == null) return;
        TTConfig.TTPublishing = true;
        startUploadVideo(param);
        TTConfig.publishIdList.add(param.publishId);
        TXUGCPublish mTXugcPublish = new TXUGCPublish(TTConfig.getApplication(), "publish");
        mTXugcPublish.setListener(new TXUGCPublishTypeDef.ITXVideoPublishListener() {
            @Override
            public void onPublishProgress(long uploadBytes, long totalBytes,int id) {
                int progress = (int) ((uploadBytes * 100) / totalBytes);
                LogUtils.e("上传百分比：" + progress,"id:"+id);
                if (listener!=null)
                    listener.onPublishProgress(id,progress);
            }

            @Override
            public void onPublishComplete(TXUGCPublishTypeDef.TXPublishResult result,int id) {
                if (result.retCode == TXUGCPublishTypeDef.PUBLISH_RESULT_OK) {
                    LogUtils.e("update","上传完成,publishId:"+id +" result:" + new Gson().toJson(result));
                    TTConfig.publishIdList.remove(Integer.valueOf(id));
                    if (!TTConfig.saveId.contains(param.publishId)) {
                        FileUtils.del(param.videoPath);
                        LogUtils.e("delFile","publish--删除视频成功");
                    }
                    FileUtils.del(param.coverPath);
                    param.publishId = id;
                    param.cloudVideoUrl = result.videoURL;
                    param.cloudCoverUrl = result.coverURL;
                    param.fileId = result.videoId;
                    TTConfig.TTPublishing = false;
                    if (listener!=null) {
                        listener.onPublishComplete(param);
                    }
                    addVideo(param);
                } else {
                    TTConfig.TTPublishing = false;
                    LogUtils.e("update","上传失败,publishId:"+id +" result:" + new Gson().toJson(result));
                    PromptHelper.showToast(TTConfig.getApplication(), "上传失败：" + result.descMsg);
                    if (listener!=null)
                        listener.onPublishError(id,result.descMsg);
                }
            }
        });
        mTXugcPublish.publishVideo(param);
    }


    /**
     * 送礼说的上传 防止上传失败以后删除文件无法继续上传
     */
    public void startPublishGiftGiving(){
        if (param == null) return;
        TTConfig.publishIdList.add(param.publishId);
        TXUGCPublish mTXugcPublish = new TXUGCPublish(TTConfig.getApplication(), "publish");
        mTXugcPublish.setListener(new TXUGCPublishTypeDef.ITXVideoPublishListener() {
            @Override
            public void onPublishProgress(long uploadBytes, long totalBytes,int id) {
                int progress = (int) ((uploadBytes * 100) / totalBytes);
                LogUtils.e("上传百分比：" + progress,"id:"+id);
                if (listener!=null)
                    listener.onPublishProgress(id,progress);
            }

            @Override
            public void onPublishComplete(TXUGCPublishTypeDef.TXPublishResult result,int id) {
                if (result.retCode == TXUGCPublishTypeDef.PUBLISH_RESULT_OK) {
                    LogUtils.e("update","上传完成,publishId:"+id +" result:" + new Gson().toJson(result));
                    param.publishId = id;
                    param.cloudVideoUrl = result.videoURL;
                    param.cloudCoverUrl = result.coverURL;
                    param.fileId = result.videoId;
                    addVideo(param);
                    if (listener!=null)
                        listener.onPublishComplete(param);
                } else {
                    LogUtils.e("update","上传失败,publishId:"+id +" result:" + new Gson().toJson(result));
                    PromptHelper.showToast(TTConfig.getApplication(), "上传失败：" + result.descMsg);
                    if (listener!=null)
                        listener.onPublishError(id,result.descMsg);
                }
            }
        });
        mTXugcPublish.publishVideo(param);
    }


    private void startUploadVideo(TXUGCPublishTypeDef.TXPublishParam param) {
        Log.e("uploadVideo", "准备上传");
        TTVideoInfo ttVideoInfo = new TTVideoInfo();
        ttVideoInfo.setId(param.publishId);
        ttVideoInfo.setUserLogo(TTConfig.userAccount.getUserLog());
        ttVideoInfo.setUserName(TTConfig.userAccount.getUsername());
        ttVideoInfo.setUserId(Integer.parseInt(TTConfig.getUserId()));
        ttVideoInfo.setVideoExplain(param.fileName);
        ttVideoInfo.setVideoUrl(param.videoPath);
        ttVideoInfo.setVideoLogo(param.coverPath);
        ttVideoInfo.setTopicId(param.topicId);
        ttVideoInfo.setTopicName(param.topicName);
        ttVideoInfo.setPublish(true);
        ttVideoInfo.setTown(TTConfig.getUserHomeTown().town);
        ttVideoInfo.setCity(TTConfig.getUserHomeTown().city);
        ttVideoInfo.setHometownNum(TTConfig.getHomeNumber());
        if (param.musicInfo != null) {
            ttVideoInfo.setMusicName(param.musicInfo.getName());
        }
        if (param.productInfo != null) {
            ttVideoInfo.setRelResTyp(2);
            ttVideoInfo.setRelResId(param.productInfo.productId);
            ttVideoInfo.setRelResShortTitle(param.productInfo.productShortTitle);
            ttVideoInfo.setRelResTitle(param.productInfo.productFullTitle);
            ttVideoInfo.setRelMainPic(param.productInfo.productMainImgUrl);
            ttVideoInfo.setRelResUrl(param.productInfo.viewProductUrl);
            ttVideoInfo.setRelResIsShelf(1);
        }else if (param.serviceInfo!=null){
            ttVideoInfo.setRelResTyp(3);
            ttVideoInfo.setRelResId(param.serviceInfo.id);
            ttVideoInfo.setRelResShortTitle(param.serviceInfo.productShortTitle);
            ttVideoInfo.setRelResTitle(param.serviceInfo.goodsName);
            ttVideoInfo.setRelMainPic(param.serviceInfo.goodsImage);
            ttVideoInfo.setRelResUrl(param.serviceInfo.serviceUrl);
            ttVideoInfo.setRelResIsShelf(1);
        }
        ttVideoInfo.setUpdataVideo(true);
        if (listener!=null)
            listener.onStartPublish(ttVideoInfo);
        Log.e("uploadVideo", "开始上传:" + new Gson().toJson(param));
    }



    private void addVideo(TXUGCPublishTypeDef.TXPublishParam param) {
        LogUtils.e("update", "开始通知服务器视频发布： videoURL:" + param.videoPath + " coverUrl" + param.coverPath + "  fileId" + param.fileId);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("longitude", param.longitude);
        params.put("latitude", param.latitude);
        params.put("videologo", param.cloudCoverUrl);
        params.put("videourl", param.cloudVideoUrl);
        params.put("videoexplain", param.fileName);
        params.put("address", param.address);
        params.put("fileid", param.fileId);
        params.put("width", param.width);
        params.put("height", param.height);
        params.put("videoTime", param.duration);
        params.put("isDownload",param.isDownload);

        if (param.productInfo!=null){
            params.put("relResTyp",2);
            params.put("relResId",param.productInfo.productId);
            params.put("relResShortTitle",param.productInfo.productShortTitle);
            params.put("relResTitle",param.productInfo.productFullTitle);
            params.put("relResUrl",param.productInfo.viewProductUrl);
            params.put("relMainPic",param.productInfo.productMainImgUrl);
        }else if (param.serviceInfo!=null){
            params.put("relResTyp",3);
            params.put("relResId",param.serviceInfo.id);
            params.put("relResShortTitle",param.serviceInfo.productShortTitle);
            params.put("relResTitle",param.serviceInfo.goodsName);
            params.put("relResUrl",param.serviceInfo.serviceUrl);
            params.put("relMainPic",param.serviceInfo.goodsImage);
        }
        int videoFrom;
        if (param.videoFrom == TTConstant.VideoFrom.CLOUD_VIDEO.getFromId()) {
            videoFrom = 3;
        } else if (param.videoFrom == TTConstant.VideoFrom.CLOUD_VIDEO_MARK.getFromId()) {
            videoFrom = 2;
        } else {
            videoFrom = 1;
        }
        params.put("videoFrom",videoFrom);
        if (param.collectVideoId != 0 && videoFrom == 3) {
            params.put("collectVideoId", param.collectVideoId);
        }
        if (param.musicInfo != null) {
            params.put("music_name", param.musicInfo.getName());
            params.put("music_write", param.musicInfo.getWriter());
        }
        if (param.topicId > 0) {
            params.put("topicId", param.topicId);
        }
        NetWorkRequest.videoPublish(TTConfig.getApplication(), params, param, new IBeanResponseListener<Integer, TXUGCPublishTypeDef.TXPublishParam>() {
            @Override
            public void onSuccess(Integer integer, TXUGCPublishTypeDef.TXPublishParam param) {
                LogUtils.e("update", "通知服务器成功 id:" + integer + " 对象:" + new Gson().toJson(param));
                SensorsUtils.track(new PPublishVideoBean(integer,param));
                if (listener!=null)
                listener.onPushServerComplete(param.publishId, param.cloudVideoUrl, param.cloudCoverUrl, integer);
            }

            @Override
            public void onFail(TXUGCPublishTypeDef.TXPublishParam param, String retMsg, String retCode) {
                LogUtils.e("update", "通知服务器失败： resMsg:" + retMsg + " retCore:" + retCode + " 报错对象：" + new Gson().toJson(param));
                PromptHelper.showToast(TTConfig.getApplication(),retMsg);
                if (listener!=null)
                    listener.onPushServerFail(param.publishId,retMsg);
            }
        });
    }

    private OnPublishListener listener;

    public void  setOnPublishListener(OnPublishListener listener){
        this.listener = listener;
    }

    public interface OnPublishListener{
        void onStartPublish(TTVideoInfo info);
        void onPublishProgress(int id, int progress);
        void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param);
        void onPublishError(int id, String msg);
        void onPushServerComplete(int publishId, String videoUrl, String coverUrl, int videoId);
        void onPushServerFail(int publishId,String msg);
    }
}
