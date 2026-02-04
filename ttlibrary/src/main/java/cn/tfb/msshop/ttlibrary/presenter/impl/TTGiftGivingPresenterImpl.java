package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.util.Log;

import com.tencent.ugc.TXUGCRecord;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoInfoReader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.net.listener.IBeanResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTGiftGivingPresenter;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTUCGRecodeHelper;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.bubble.TCBubbleViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;
import cn.tfb.msshop.ttlibrary.view.ITTGiftGivingView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;

public class TTGiftGivingPresenterImpl extends MyBasePresenterImpl<ITTGiftGivingView> implements ITTGiftGivingPresenter {

    private TXVideoInfoReader reader;
    private TXVideoEditConstants.TXVideoInfo videoInfo;
    private CompositeDisposable disposable;
    private String videoPath;

    public TTGiftGivingPresenterImpl(ITTGiftGivingView view) {
        super(view);
    }

    public TTGiftGivingPresenterImpl(ITTGiftGivingView view, String videoPath) {
        super(view);
        this.videoPath = videoPath;
        disposable = new CompositeDisposable();
    }

    @Override
    public void postRecordingImageList() {
        Map params = new HashMap();
        params.put("resTyp", 1);
        params.put("serviceType", 1);
        NetWorkRequest.getVoiceImageList(getView().getContext(), params, new IMyResponseListener<List<RecordingImgeEntity>>() {

            @Override
            public void onSuccess(List<RecordingImgeEntity> recordingImgeEntities, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().postImageListSuccess(recordingImgeEntities, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().postImageListSuccess(null, isMore);
            }
        });
    }

    @Override
    public void createSignature() {
        Map params = new HashMap();
        NetWorkRequest.createSignature(getView().getContext(), params, new IResponseListener<String>() {

            @Override
            public void onSuccess(String sign) {
                if (getView() == null) return;
                getView().createSignatureSuccess(sign);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().createSignatureSuccess("");
            }
        });
    }

    public void uploadVoice(String voicePath) {
        //上传语音文件至腾讯COS
        COSManager.getInstance().upload(COSManager.Type.VOICE, voicePath, new COSManager.COSUploadListener() {
            @Override
            public void onProgress(int progress) {
            }

            @Override
            public void onUploadResult(final boolean isSuccess, final String msg, final String filePath) {
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isSuccess) {
                            //上传成功
                            Log.e("upload", "上传成功");
                            if (getView() == null) return;
                            getView().onVoiceInfoResult(true, filePath);
                        } else {
                            Log.e("upload", msg);
                            PromptHelper.showToast(getView().getContext(), msg);
                            if (getView() == null) {
                                return;
                            }
                            getView().onVoiceInfoResult(false, filePath);
                        }
                    }
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        if (disposable != null) {
            disposable.dispose();
        }
        super.onDestroy();
    }

    public void clearData() {
        Log.e("clear", "清除数据");
        // 清空保存的气泡字幕参数 （避免下一个视频混入上一个视频的气泡设定
        TCBubbleViewInfoManager.getInstance().clear();
        // 清空保存的贴纸参数
        TCPasterViewInfoManager.getInstance().clear();
        // 清除对TXVideoEditer的引用以及相关配置
        if (TCVideoEditerWrapper.getInstance().getEditer() != null) {
            TCVideoEditerWrapper.getInstance().getEditer().setThumbnailListener(null);
            TCVideoEditerWrapper.getInstance().getEditer().setVideoProcessListener(null);
            TCVideoEditerWrapper.getInstance().getEditer().setVideoGenerateListener(null);
            //编辑完成后，销毁资源，避免影响处理下一个视频
            TCVideoEditerWrapper.getInstance().getEditer().cancel();
            TCVideoEditerWrapper.getInstance().getEditer().release();
            TCVideoEditerWrapper.getInstance().setEditer(null);
        }
//        if (videoFrom == TTConstant.VideoFrom.RECODE && !TextUtils.isEmpty(TCVideoEditerWrapper.getInstance().getInVideoPath())){
//            FileUtils.del(TCVideoEditerWrapper.getInstance().getInVideoPath());
//        }
        if (reader != null)
            reader.cancel();
        TXUGCRecord.getInstance(getView().getContext().getApplicationContext()).getPartsManager().deleteAllParts();
        // 清空保存的气泡字幕参数 （避免下一个视频混入上一个视频的气泡设定)
        TCBubbleViewInfoManager.getInstance().clear();
        // 清空保存的贴纸参数
        TCPasterViewInfoManager.getInstance().clear();
        // 清除对TXVideoEditer的引用以及相关配置
        TCVideoEditerWrapper.getInstance().cleaThumbnails();
        TCVideoEditerWrapper.getInstance().clear();
        TTUCGRecodeHelper.getInstance().clear();
        Log.e("clear", "清除数据end");
    }

    @Override
    public void loadVideo() {
        // 开始加载视频信息
        //sourcePath为视频源路径
        if (videoInfo != null) {
            if (getView() != null) {
                getView().onVideoInfoResult(videoInfo);
            }
            return;
        }
        reader = TXVideoInfoReader.getInstance();
        Disposable dis = Observable.fromCallable(new Callable<TXVideoEditConstants.TXVideoInfo>() {
            @Override
            public TXVideoEditConstants.TXVideoInfo call() {
                return reader.getVideoFileInfo(videoPath);
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<TXVideoEditConstants.TXVideoInfo>() {

                    @Override
                    public void accept(TXVideoEditConstants.TXVideoInfo txVideoInfo) throws Exception {
                        videoInfo = txVideoInfo;
                        if (getView() != null) {
                            getView().onVideoInfoResult(videoInfo);
                        }
                    }
                });
        disposable.add(dis);
    }

    @Override
    public void addVideo(TXUGCPublishTypeDef.TXPublishParam param, int type) {
//        LogUtils.e("update", "开始通知服务器视频发布： videoURL:" + param.videoPath + " coverUrl" + param.coverPath + "  fileId" + param.fileId);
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
        params.put("serviceType", param.serviceType);
        params.put("videoSize", param.videoSize);
        params.put("rmsTyp", param.rmsTyp);
        params.put("title", param.title);
        if (type == 0) {
            params.put("resourceId", param.resourceId);
        }
        int videoFrom;
        if (param.videoFrom == TTConstant.VideoFrom.CLOUD_VIDEO.getFromId()) {
            videoFrom = 3;
        } else if (param.videoFrom == TTConstant.VideoFrom.CLOUD_VIDEO_MARK.getFromId()) {
            videoFrom = 2;
        } else {
            videoFrom = 1;
        }
        params.put("videoFrom", videoFrom);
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
        NetWorkRequest.rmsPublish(getView().getContext(), params, param, new IBeanResponseListener<Integer, TXUGCPublishTypeDef.TXPublishParam>() {
            @Override
            public void onSuccess(Integer integer, TXUGCPublishTypeDef.TXPublishParam param) {
//                LogUtils.e("update", "通知服务器成功 id:" + integer + " 对象:" + new Gson().toJson(param));
                if (getView() == null) return;
                getView().uploadSucceed(param.publishId, param.cloudVideoUrl, param.cloudCoverUrl, integer);
            }

            @Override
            public void onFail(TXUGCPublishTypeDef.TXPublishParam param, String retMsg, String retCode) {
//                LogUtils.e("update", "通知服务器失败： resMsg:" + retMsg + " retCore:" + retCode + " 报错对象：" + new Gson().toJson(param));
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().uploadFail(param.publishId);
            }
        });
    }

    @Override
    public void getTabCount(int serviceType, int privateType,int intentType) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("serviceType", serviceType);
        params.put("privateType", privateType);
        if(intentType == 1){
            params.put("checkStatus", 0);
        }
        NetWorkRequest.getGiftGivingTabCount(getView().getContext(), params, new IMyResponseListener<GiftGivingTabCountEntity>() {
            @Override
            public void onSuccess(GiftGivingTabCountEntity giftGivingTabCountEntity, boolean isMore) {
                if (getView() == null) return;
                getView().postTabCountSuccess(giftGivingTabCountEntity);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().postTabCountSuccess(null);
            }
        });
    }

    @Override
    public void getTabList(boolean isMore,boolean isLoading, int intentType, int serviceType, int rmsType, int privateType) {
        updatePageNo(isMore);
        Map params = new HashMap();
        //如果是从商城那边调过来的 只请求可用的视频
        if (intentType == 1) {
            params.put("checkStatus", 0);
        }
        params.put("userId", TTConfig.getUserId());
        params.put("serviceType", serviceType);
        params.put("rmsTyp", rmsType);
        params.put("privateType", privateType);
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getGiftGivingTabList(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<List<GiftGivingTabListEntity>>() {
            @Override
            public void onSuccess(List<GiftGivingTabListEntity> giftGivingTabListEntities, boolean isMore) {
                if (getView() == null) return;
                getView().postTabListSuccess(giftGivingTabListEntities, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().postTabListSuccess(null, isMore);
            }
        });
    }

    @Override
    public void deleteGiftGiving(final int id, int position) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("id", id);
        NetWorkRequest.getGiftGivingDelete(getView().getContext(), params, position, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
//                Log.e("IFNO", id + "=====deleteGiftGiving onSuccess" + position);
                if (getView() == null) return;
                getView().giftGivingDelete(true, position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                getView().giftGivingDelete(false, position);
            }
        });
    }

    public String getVideoPath() {
        return videoPath;
    }

    public void setVideoPath(String videoPath) {
        this.videoPath = videoPath;
    }
}
