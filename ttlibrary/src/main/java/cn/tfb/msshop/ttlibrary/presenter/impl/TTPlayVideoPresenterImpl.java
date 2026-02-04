package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.annotation.TargetApi;
import android.app.Service;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.NonNull;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.util.DataConversionUtil;
import com.tencent.ugc.TXRecordCommon;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;
import com.tencent.ugc.TXVideoInfoReader;

import java.io.File;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AdvInfo;
import cn.tfb.msshop.ttlibrary.entity.CopyVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchReusltInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVoiceListEntity;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.TopicVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.VoiceInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.net.netWork.TngouApi;
import cn.tfb.msshop.ttlibrary.net.subscriber.FileDownloadObserver;
import cn.tfb.msshop.ttlibrary.net.subscriber.JavaRequestSubscriber;
import cn.tfb.msshop.ttlibrary.net.subscriber.MyRequestSubscriber;
import cn.tfb.msshop.ttlibrary.presenter.ITTPlayVideoPresenter;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ugccommon.DialogUtil;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.bubble.TCBubbleViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;
import cn.tfb.msshop.ttlibrary.view.ITTPlayVideoView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class TTPlayVideoPresenterImpl extends BasePresenterImpl<ITTPlayVideoView> implements ITTPlayVideoPresenter {
    private int type;

    private int topicId;

    private String content;

    private int otherUserId;

    public TTPlayVideoPresenterImpl(ITTPlayVideoView view, int type, int topicId, int otherUserId, String content) {
        super(view);
        this.type = type;
        this.topicId = topicId;
        this.content = content;
        this.otherUserId = otherUserId;
    }

    @Override
    public void onResume() {

    }

    public void setLike(String videoId, String type, int position) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("videoId", videoId);
        params.put("type", type);
        params.put("businessType",0);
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

    public void getVideoDetail(String ids, int postion) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("videoId", ids);
        if (TTConfig.hasLogin()){
            params.put("authorName",TTConfig.getUserName());
            params.put("loginToken",TTConfig.getUserLoginToken());
        }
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


    public void getVideoList(int pageNo, int pageSize) {
        switch (type) {
            case TTPlayVideoActivity.TYPE_HOME_TOWN:
//                getHomeTownVideoList(pageNo, pageSize, 0);
                getHotVideoPlayList();
                break;
            case TTPlayVideoActivity.TYPE_NEARBY:
                getNearbyVideoList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_MY_VIDEO:
                getMyVideoList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_COUNTY_LIST:
                getHomeTownVideoList(pageNo, pageSize, 2);
                break;
            case TTPlayVideoActivity.TYPE_TOWN_LIST:
                getHomeTownVideoList(pageNo, pageSize, 1);
                break;
            case TTPlayVideoActivity.TYPE_LEADERBOARD:
                getLeaderboardVideoList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_MY_LEADERBOARD:
                getMyLeaderboardVideoList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_MY_TOPIC:
                getTopicVideoList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_SEARCH:
                getSearchAllList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_SEARCH_RESLUT_ALL:
                getSearchReulstList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_SEARCH_RESLUT_VIDEO:
                getSearchReulstList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_OTHER:
                getOtherVideoList(pageNo, pageSize);
                break;
            case TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST:
                getMapVideoAllList(pageNo, pageSize);
                break;
        }
    }


    private void getHomeTownVideoList(int pageNo, int pageSize, int loadType) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        if (loadType > 0) {
            params.put("type", loadType);
            params.put("videoId",getView().getFirstVideo().getId());
        }
        params.put("issueTime", getView().getFirstVideoTime());
        NetWorkRequest.getHeadlineVideoList(getView().getContext(), params, true, new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> listEntity, boolean isMore) {
                if (getView() == null) return;
                if (listEntity == null) {
                    getView().onLoadMoreVideoSuccess(null, type);
                } else {
                    getView().onLoadMoreVideoSuccess(listEntity.data, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }

    private void getHotVideoPlayList(){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        if (!TTConfig.hasLogin() && TextUtils.isEmpty(TTConfig.getUserId())){
            map.put("uuid",SharePreferenceManager.getInstance().getUUID());
        }
        map.put("pageNo",SharePreferenceManager.getInstance().getHotPageNo());
//        TTVideoInfo info = getView().getEndVideo();
//        map.put("videoId",info == null?0:info.getId());
        NetWorkRequest.getRecommendVideoList(getView().getContext(), map, true,new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> entity,boolean isMore) {
                if (getView() == null) return;
                if (entity!=null && entity.data!=null &&entity.data.size()>0){
                    SharePreferenceManager.getInstance().setHotPageNo(entity.pageNo);
                    getView().onLoadHotVideoPlayListSuccess(entity.data, entity.pageNo, type);
                }else{
                    SharePreferenceManager.getInstance().pageNoRestore();
                    getView().onLoadHotVideoPlayListSuccess(entity == null?null:entity.data, 0 ,type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode,boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }




    private void getNearbyVideoList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("latitude", getView().getLat());
        params.put("longitude", getView().getLon());
        params.put("userId", DataConversionUtil.valueOfString(TTConfig.getUserId()));
        params.put("issueTime", getView().getFirstVideoTime());
        NetWorkRequest.getNearbyHeadlineVideoList(getView().getContext(), params, true, new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> ttVideoInfos, boolean isMore) {
                if (getView() == null) return;
                if (ttVideoInfos == null) {
                    getView().onLoadMoreVideoSuccess(null, type);
                } else {
                    getView().onLoadMoreVideoSuccess(ttVideoInfos.data, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }

    private void getMyVideoList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", DataConversionUtil.valueOfString(TTConfig.getUserId()));
        NetWorkRequest.getMySearchList(getView().getContext(), params, false, true, new IMyResponseListener<MineVideoEntity>() {
            @Override
            public void onSuccess(MineVideoEntity entity, boolean isMore) {
                if (getView() == null) return;
                if (entity == null) {
                    getView().onLoadMoreVideoSuccess(null, type);
                } else {
                    getView().onLoadMoreVideoSuccess(entity.data, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }


    private void getOtherVideoList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", otherUserId);
        params.put("type", 2);
        params.put("followUserId", TTConfig.getUserId());
        NetWorkRequest.getMySearchList(getView().getContext(), params, false, true, new IMyResponseListener<MineVideoEntity>() {
            @Override
            public void onSuccess(MineVideoEntity entity, boolean isMore) {
                if (getView() == null) return;
                if (entity == null) {
                    getView().onLoadMoreVideoSuccess(null, type);
                } else {
                    getView().onLoadMoreVideoSuccess(entity.data, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }


    public void getTopicVideoList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("topicId", topicId);
        NetWorkRequest.topicList(getView().getContext(), params, true, new IMyResponseListener<TopicInfo>() {

            @Override
            public void onSuccess(TopicInfo topicInfo, boolean isMore) {
                if (getView() == null) return;
                if (topicInfo == null)
                    getView().onLoadMoreVideoSuccess(null, type);
                else
                    getView().onLoadMoreVideoSuccess(topicInfo.getData(), type);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }


    private void getLeaderboardVideoList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("topicId", topicId);
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getLeaderBoardList(getView().getContext(), params, true, new IMyResponseListener<TopicVideoInfo>() {

            @Override
            public void onSuccess(TopicVideoInfo topicVideoInfo, boolean isMore) {
                if (getView() == null) return;
                if (topicVideoInfo != null) {
                    getView().onloadLeaderboardSuccess(topicVideoInfo.data, type);
                } else {
                    getView().onloadLeaderboardSuccess(null, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadLeaderboardFail(type);
            }
        });
    }


    private void getMyLeaderboardVideoList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("topicId", topicId);
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getMLeaderBoardList(getView().getContext(), params, true, new IMyResponseListener<TopicVideoInfo>() {

            @Override
            public void onSuccess(TopicVideoInfo topicVideoInfo, boolean isMore) {
                if (getView() == null) return;
                if (topicVideoInfo != null) {
                    getView().onloadLeaderboardSuccess(topicVideoInfo.data, type);
                } else {
                    getView().onloadLeaderboardSuccess(null, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadLeaderboardFail(type);
            }
        });
    }


    private void getSearchAllList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("pageNo", 1);
        params.put("pageSize", 2);
        params.put("pageNoTo", 1);
        params.put("pageSizeTo", 3);
        params.put("pageNoThree", pageNo);
        params.put("pageSizeThree", pageSize);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.searchList(getView().getContext(), params, true, new IMyResponseListener<SearchInfo>() {

            @Override
            public void onSuccess(SearchInfo searchInfos, boolean isMore) {
                if (getView() == null) return;
                if (searchInfos != null && searchInfos.getVideoData() != null && searchInfos.getVideoData().getData() != null) {
                    getView().onLoadMoreVideoSuccess(searchInfos.getVideoData().getData(), type);
                } else {
                    getView().onLoadMoreVideoSuccess(null, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }


    public void getSearchReulstList(int pageNo, int pageSize) {
        Map params = new HashMap();
        //默認全部
        if (type == TTPlayVideoActivity.TYPE_SEARCH_RESLUT_ALL) {
            params.put("pageNo", 1);//用户页码
            params.put("pageSize", 2);//用户每页显示条数
            params.put("pageNoThree", pageNo);//视频页码
            params.put("pageSizeThree", pageSize);//视频每页显示条数
        } else if (type == TTPlayVideoActivity.TYPE_SEARCH_RESLUT_VIDEO) {//視頻
            params.put("pageNoThree", pageNo);//视频页码
            params.put("pageSizeThree", pageSize);//视频每页显示条数
        }
        params.put("content", content);//输入搜索内容
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.searchReulstList(getView().getContext(), params, true, new IMyResponseListener<SearchReusltInfo>() {

            @Override
            public void onSuccess(SearchReusltInfo searchInfos, boolean isMore) {
                if (getView() == null) return;
                if (searchInfos != null && searchInfos.getVideoData() != null && searchInfos.getVideoData().getData() != null) {
                    getView().onLoadMoreVideoSuccess(searchInfos.getVideoData().getData(), type);
                } else {
                    getView().onLoadMoreVideoSuccess(null, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }


    public void getMapVideoAllList(int pageNo, int pageSize) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        params.put("type", 1);
        if (getView().getFirstVideo() != null) {
            params.put("longitude", getView().getFirstVideo().getLongitude());
            params.put("latitude", getView().getFirstVideo().getLatitude());
            //s 可以匹配空格、制表符、换页符等空白字符的其中任意一个
            params.put("address", (getView().getFirstVideo().getCity() + getView().getFirstVideo().getTown()).replaceAll(" +", ""));
            params.put("streetId",getView().getFirstVideo().getStreetId());
        }
        NetWorkRequest.mapVideoList(getView().getContext(), params, true,true, new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> listEntity, boolean isMore) {
                if (getView() == null) return;
                if (listEntity != null && listEntity.data != null) {
                    getView().onLoadMoreVideoSuccess(listEntity.data, type);
                } else {
                    getView().onLoadMoreVideoSuccess(null, type);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                getView().onLoadMoreVideoFail(type);
            }
        });
    }


    public void videoReport(int videoId) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("content", "1");
        params.put("userId", TTConfig.getUserId());
        params.put("userName", TTConfig.getUserName());
        params.put("businessType",0);
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.videoReport(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), "提交成功!");
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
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

    public void delVideo(final int videoId) {
        Map map = new HashMap();
        map.put("videoId", videoId);
        NetWorkRequest.videoDelete(getView().getContext(), map, new MyDelResponseListener(videoId) {

            @Override
            void onSuccess(Object o, int id) {
                if (getView() == null) return;
                getView().delVideoSuccess(id);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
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


    abstract class MyDelResponseListener<T> implements IResponseListener<T> {
        private int id;

        public MyDelResponseListener(int id) {
            this.id = id;
        }

        @Override
        public void onSuccess(T t) {
            onSuccess(t, id);
        }

        abstract void onSuccess(T t, int id);
    }
}


