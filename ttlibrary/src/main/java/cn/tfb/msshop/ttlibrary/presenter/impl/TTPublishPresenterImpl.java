package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mvp.base.presenter.BasePresenterImpl;

import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.net.entity.BaseEntity;
import cn.tfb.msshop.ttlibrary.net.entity.JavaRequestEntity;
import cn.tfb.msshop.ttlibrary.net.listener.CheckResponseListener;
import cn.tfb.msshop.ttlibrary.util.FileUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.SaveVideoManage;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.TTUCGRecodeHelper;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.bubble.TCBubbleViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;

import com.tencent.ugc.TXUGCRecord;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;
import com.tencent.ugc.TXVideoInfoReader;
import com.tencent.ugc.TXVideoJoiner;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTPublishPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTPublishView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public class TTPublishPresenterImpl extends BasePresenterImpl<ITTPublishView> implements ITTPublishPresenter,SaveVideoManage.OnSaveVideoListener {

    private int bitrate;
    private int resolution;
    private String videoPath;

    private TTConstant.VideoFrom videoFrom;

    private boolean isEditer;

    private int saveId;

    private CompositeDisposable disposable;
    private TXVideoInfoReader reader;

    public TTPublishPresenterImpl(ITTPublishView view, int bitrate, int resolution, TTConstant.VideoFrom videoFrom, String videoPath, boolean isEditer) {
        super(view);
        this.bitrate = bitrate;
        this.resolution = resolution;
        this.videoFrom = videoFrom;
        this.isEditer = isEditer;
        this.videoPath = videoPath;
        disposable = new CompositeDisposable();
    }

    @Override
    public void checkBlacklist() {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("mbphn", TTConfig.getUserName());
        NetWorkRequest.checkBlacklist(getView().getContext(), params, false, new IResponseListener<TTUserAccount>() {

            @Override
            public void onSuccess(TTUserAccount entity) {
                if (getView() == null) return;
                getView().checkBlacklistSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().checkBlackListError();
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
                getView().createSignatureError();
            }
        });
    }

    public void checkForbidWords(String s){
        Map params = new HashMap();
        params.put("contents",s);
        NetWorkRequest.checkVideoStringForbidWords(getView().getContext(), params, new CheckResponseListener() {
            @Override
            public void onSuccess(BaseEntity o) {
                if (getView() == null) return;
                if (o.getSuccess()) {
                    getView().checkForbidWord(true);
                }else{
                    getView().toast(o.getResultMessage());
                    getView().checkForbidWord(false);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().toast(retMsg);
                getView().checkForbidWord(false);
            }
        });
    }


    public void isNeedMoreVideo(){
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        params.put("type",1);//1 表示未发布的视频
        NetWorkRequest.isNeedMoreVideo(getView().getContext(), params, new IResponseListener<TTTakeGoodEntity>() {
            @Override
            public void onSuccess(TTTakeGoodEntity entity) {
                if (getView() == null) return;
                getView().checkProductPermissionSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().toast(retMsg);
            }
        });
    }



    @Override
    public void saveVideo(int id) {
        if (getView()!=null) {
            getView().startSave();
        }
        this.saveId = id;
        TTConfig.saveId.add(Integer.valueOf(saveId));
        String city = null,town = null;
        if (TTConfig.userAccount.getIsSetAddress() == 1 && TTConfig.getUserHomeTown() != null){
            city = TTConfig.getUserHomeTown().city;
            town = TTConfig.getUserHomeTown().town;
        }
        SaveVideoManage.getInstant().init(videoPath,SaveVideoManage.TYPE_PUBLISH,1,getView().getVideoView(),TTConfig.getHomeNumber(),city,town,this);
    }


    @Override
    public void loadVideo() {
//        initPhoneListener();
        // 开始加载视频信息
        //sourcePath为视频源路径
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
                        if (getView()!=null){
                            getView().onVideoInfoResult(txVideoInfo);
                        }
                    }
                });
        disposable.add(dis);
    }


    @Override
    public void clearData() {
        Log.e("clear","清除数据");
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
        if (videoFrom == TTConstant.VideoFrom.RECODE && !TextUtils.isEmpty(TCVideoEditerWrapper.getInstance().getInVideoPath())){
            FileUtils.del(TCVideoEditerWrapper.getInstance().getInVideoPath());
        }
        if (reader!=null)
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
        Log.e("clear","清除数据end");
    }

    @Override
    public void onResume() {

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        disposable.dispose();
    }

    @Override
    public void addTopic(String topicName) {
        Map params = new HashMap();
        params.put("topicName", topicName);
        params.put("userName", TTConfig.getUserName());
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.addTopic(getView().getContext(), params, new IResponseListener<Integer>() {

            @Override
            public void onSuccess(Integer topicId) {
                if (getView() == null) return;
//                PromptHelper.showToast(getView().getContext(), "添加成功!");
                getView().addTopicView(topicId);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().addTopicError();
            }
        });
    }

    @Override
    public void pushLevelGuide() {
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.pushUserLevelGuide(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {

            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }

    @Override
    public void onSaveProgress(int progress) {

    }

    @Override
    public void onSaveSuccess(String path) {
        TTConfig.saveId.remove(Integer.valueOf(saveId));
        if (getView()!=null)
            getView().saveSuccess(path);
        if (!TTConfig.publishIdList.contains(saveId)){
            FileUtils.del(videoPath);
            LogUtils.e("delFile","save---删除视频成功");
        }
    }

    @Override
    public void onSaveFail() {
        TTConfig.saveId.remove(Integer.valueOf(saveId));
        if (getView()!=null)
            getView().saveError("保存视频失败");
        if (!TTConfig.publishIdList.contains(saveId)){
            FileUtils.del(videoPath);
            LogUtils.e("delFile","save---删除视频成功");
        }
    }
}
