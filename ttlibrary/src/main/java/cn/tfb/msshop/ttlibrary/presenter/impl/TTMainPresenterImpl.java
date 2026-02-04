package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.text.TextUtils;
import android.util.Log;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AdvInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVoiceListEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.entity.VoiceInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.view.ITTMainFragmentView;
import io.reactivex.internal.queue.MpscLinkedQueue;

/**
 * @author AJY
 * @date 2019/6/12
 * @description
 */
public class TTMainPresenterImpl extends BasePresenterImpl<ITTMainFragmentView> {
    public TTMainPresenterImpl(ITTMainFragmentView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    public void getHotVideoList(boolean isMore) {
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        if (!TTConfig.hasLogin() && TextUtils.isEmpty(TTConfig.getUserId())){
            map.put("uuid",SharePreferenceManager.getInstance().getUUID());
        }
        map.put("pageNo",SharePreferenceManager.getInstance().getRecommendPageNo());
        map.put("limitStart",SharePreferenceManager.getInstance().getRecommendLimit());
        NetWorkRequest.getRecommendVideoList(getView().getContext(), map, isMore,new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> entity,boolean isMore) {
                int pageNo = SharePreferenceManager.getInstance().getRecommendPageNo();
                if (entity == null){
                    if (getView()==null) {
                        getView().toast("获取数据异常");
                        getView().getVideoListSuccess(null,pageNo,isMore);
                    }
                    return;
                }
                SharePreferenceManager.getInstance().setRecommendPageNo(entity.pageNo);
                SharePreferenceManager.getInstance().setRecommendLimit(entity.limitStart);
                if (getView() == null) return;
                getView().getVideoListSuccess(entity.data,pageNo,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode,boolean isMore){
                if (getView()==null) return;
                getView().getVideoListFail(retCode,isMore);
            }
        });
    }

    public void getVideoDetail(String ids, int postion) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("videoId", ids);
        NetWorkRequest.getVideoDetail(getView().getContext(), params, postion, new IdResponseListener<TTVideoInfo>() {
            @Override
            public void onSuccess(TTVideoInfo bean, int position) {
                if (getView() == null) return;
                getView().getVideoDetailSuccess(position, bean);

            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                getView().getVideoDetailFail(position);
            }
        });
    }


    public void getAdv(int position) {
        NetWorkRequest.getAdv(getView().getContext(), null, position, new IdResponseListener<List<AdvInfo>>() {
            @Override
            public void onSuccess(List<AdvInfo> list, int position) {
                if (getView() == null || list == null || list.size() < 1) return;
                getView().getAdvSuccess(list.get(0), position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
//                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void setLike(String videoId, String type, int position) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("videoId", videoId);
        params.put("type", type);
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.setVideoLike(getView().getContext(), params, position, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                if (getView() == null) return;
                getView().setLikeSuccess(position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setLikeFail(position);
            }
        });
    }

    public void videoSave(int videoId) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId", TTConfig.getUserId());
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.videoSave(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {

            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }


    public void videoNoInterest(int id) {
        Map params = new HashMap();
        params.put("videoId", id);
        params.put("userId", TTConfig.getUserId());
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.videoNoInterest(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {

            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }

    public void videoLookTime(int id, double lookTime, double duration) {
        Map params = new HashMap();
        params.put("videoId", id);
        params.put("userId", TTConfig.getUserId());
        params.put("video_long", duration);
        params.put("play_time_long", lookTime);
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.videoLookTime(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {

            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }

    public void userGoShop(int id) {
        Map params = new HashMap();
        params.put("videoId", id);
        params.put("userId", TTConfig.getUserId());
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.goShop(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {

            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }

    public void attentionUser(final int userId, int position) {
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("followUserId", userId);
        NetWorkRequest.attentionUser(getView().getContext(), map, position, new IdResponseListener<Integer>() {
            @Override
            public void onSuccess(Integer o, int position) {
                if (getView() == null) return;
                getView().attentionSuccess(position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    /**
     * 添加语音评论
     * @param position
     * @param voicePath
     */
    public void addVoiceComment(final int position, String voicePath, final int videoId, final int voiceLength){
        //上传语音文件至腾讯COS
        COSManager.getInstance().upload(COSManager.Type.VOICE,voicePath, new COSManager.COSUploadListener() {
            @Override
            public void onProgress(int progress) {
            }

            @Override
            public void onUploadResult(final boolean isSuccess, final String msg, final String filePath) {
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isSuccess){
                            //上传成功
                            Log.e("upload","上传成功");

                            pushVoiceCommentToServer(position,filePath,videoId,voiceLength);
                        }else{
                            Log.e("upload",msg);
                            if (getView() == null) {
                                return;
                            }
                            getView().toast("发布失败");
                        }
                    }
                });
            }
        });
    }

    public void pushVoiceCommentToServer(int position, final String voicePath, final int videoId, final int voiceLength){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("videoId",videoId);
        map.put("voiceUrl",voicePath);
        map.put("voiceLength",voiceLength);
        map.put("videoType",0);
        NetWorkRequest.addVoiceComment(getView().getContext(), map, position, new IdResponseListener() {
            @Override
            public void onSuccess(Object o,int position) {
                Log.e("upload","上报服务器成功");
                if (getView() == null) return;
                VoiceInfo info = new VoiceInfo(TTConfig.getUserIdInt(),videoId,voiceLength,voicePath,TTConfig.userAccount.getUserLog());
                getView().addVoiceCommentSuccess(position,info);
            }

            @Override
            public void onFail(String retMsg, String retCode,int position) {
                if (getView() == null) return;
                getView().toast("发布失败");
            }
        });
    }

    public void getVoiceList(int position,int pageNo,int videoId){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("videoId",videoId);
        map.put("pageNo",pageNo);
        map.put("pageSize",20);
        map.put("videoType",0);
        NetWorkRequest.getVoiceList(getView().getContext(), map, position, new IdResponseListener<TTVoiceListEntity>() {
            @Override
            public void onSuccess(TTVoiceListEntity list, int position) {
                if (getView() == null) return;
                getView().getVoiceListSuccess(list.voiceList,position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                getView().getVoiceListFail(retMsg,position);
            }
        });
    }
}
