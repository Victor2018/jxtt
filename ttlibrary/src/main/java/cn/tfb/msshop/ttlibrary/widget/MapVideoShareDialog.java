package cn.tfb.msshop.ttlibrary.widget;

import android.support.v4.app.FragmentManager;
import android.view.Gravity;
import android.view.View;

import com.mvp.base.util.UmengEventUtils;
import com.tencent.cos.xml.utils.StringUtils;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TopicShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTShareUtil;

/**
 * @author XiangBill
 * @date 2019-3-19
 * @description 主题分享的dialog
 * @params
 */

public class MapVideoShareDialog extends BaseDialog implements View.OnClickListener {

    public static final int TOPIC_LIST = 3;
    public static final int TOPIC_MORE_LIST = 4;
    public static final int TOPIC_RANKING_LIST = 5;
    public static final int MAP_VIDEO_LIST = 8;
    public static final int TOPIC_VOTING = 6;
    public static final int SHARE_VIDEO = 7;
    private int shareType; //分享類型 3 话题集合 4 更多话题 5 更多榜单 6 话题投票
    private String topicId;//分享主題ID
    private int defaultPicRes;

    private int videoId;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_topic_share;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        view.findViewById(R.id.iv_close).setOnClickListener(this);
        view.findViewById(R.id.ll_wx).setOnClickListener(this);
        view.findViewById(R.id.ll_wx_moment).setOnClickListener(this);
        view.findViewById(R.id.ll_qq).setOnClickListener(this);
        setAnimations(R.style.BottomDialog_Animation);
        setGravity(Gravity.BOTTOM);
    }

    public void show(FragmentManager manager, int shareType, String topicId,int defaultPicRes) {
        this.shareType = shareType;
        this.topicId = topicId;
        this.defaultPicRes = defaultPicRes;
        super.show(manager, "TopicShareDialog");
    }
    public void show(FragmentManager manager, int shareType) {
        this.shareType = shareType;
        super.show(manager, "TopicShareDialog");
    }

    public void show(FragmentManager manager, int shareType, int videoId) {
        this.shareType = shareType;
        this.videoId = videoId;
        super.show(manager, "TopicShareDialog");
    }


    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_close) {
            dismiss();
        } else if (viewId == R.id.ll_wx) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
            }else{
                if (shareType == SHARE_VIDEO){
                    getShareVideoToWX(videoId,1);
                }else {
                    getShareWX(true);
                }
            }
        } else if (viewId == R.id.ll_wx_moment) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
            }else{

                if (shareType == SHARE_VIDEO){
                    getShareVideoToWX(videoId,2);
                }else {
                    getShareWX(false);
                }
            }
        } else if (viewId == R.id.ll_qq) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
            }else{

                if (shareType == SHARE_VIDEO){
                    getShareVideoToQQ(videoId);
                }else {
                    getShareQQ();
                }
            }
        }
    }

    public void getShareQQ() {
        Map params = new HashMap();
        params.put("type", shareType);
        params.put("userId", TTConfig.getUserId());
        if (null != topicId && !StringUtils.isEmpty(topicId)) {
            params.put("topicId", topicId);
        }
        if (shareType == TOPIC_VOTING){
            params.put("isvote",1);
        }
        NetWorkRequest.getTopicShareInfoOther(getView().getContext(), params, new IdResponseListener<TopicShareInfoEntity>() {
            @Override
            public void onSuccess(TopicShareInfoEntity entity, int position) {
                shareQQ(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    /**
     * @param isWx 是分享微信還是分享朋友圈
     */
    public void getShareWX(final boolean isWx) {
        Map params = new HashMap();
        params.put("type", shareType);
        params.put("userId", TTConfig.getUserId());
        if (null != topicId && !StringUtils.isEmpty(topicId)) {
            params.put("topicId", topicId);
        }
        if (shareType == TOPIC_VOTING){
            params.put("isvote",1);
        }
        NetWorkRequest.getTopicShareInfoWX(getView().getContext(), params, new IdResponseListener<TopicShareInfoEntity>() {
            @Override
            public void onSuccess(TopicShareInfoEntity entity, int position) {
                shareWx(entity, isWx);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    private void shareQQ(final TopicShareInfoEntity entity) {
        if (entity == null) return;
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTShareUtil.shareToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(),defaultPicRes);
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(),"分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
//        pushShare(info.getId(),0);
        dismiss();
    }

    /**
     * @param entity
     * @param isWx   是否是分享好友 否則就是朋友圈
     */
    private void shareWx(TopicShareInfoEntity entity, boolean isWx) {
        if (entity == null) return;
        if (isWx) {
            if (PermissionUtils.isGranted(PermissionConstants.PHONE)) {
                UmengEventUtils.onClick(TTConfig.getApplication(), "share_wechat_friend_click");
            }
            TTShareUtil.shareToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(),defaultPicRes);
        } else {
            if (PermissionUtils.isGranted(PermissionConstants.PHONE)) {
                UmengEventUtils.onClick(getContext(), "share_wechat_click");
            }
            TTShareUtil.shareToWeChat(getContext(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(),defaultPicRes);
        }
//        pushShare(info.getId(), postion);
        dismiss();
    }


    public void getShareVideoToQQ(int videoId) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId",TTConfig.getUserId());
        params.put("location",LocationUtil.getInstance().getLocation());
        NetWorkRequest.getShareInfo(getView().getContext(), params,0, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareVideoToQQ(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void getShareVideoToWX(int videoId, final int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId",TTConfig.getUserId());
        params.put("location",LocationUtil.getInstance().getLocation());
        NetWorkRequest.getShareInfoWx(getView().getContext(), params,postion, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareVideoToWx(entity,postion);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    private void shareVideoToWx(VideoShareInfoEntity entity, int postion){
        if (postion == 1){
            TTShareUtil.shareTTVideToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
        }else{
            TTShareUtil.shareTTVideToWeChat(getContext(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
        }
        pushShareVideo(videoId,postion);
        dismiss();
    }

    private void shareVideoToQQ(final VideoShareInfoEntity entity){
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTShareUtil.shareTTVideoToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
                        pushShareVideo(videoId,0);
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(),"分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
        dismiss();
    }

    public void pushShareVideo(int videoId, int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        NetWorkRequest.videoShare(getView().getContext(), params,postion, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
            }
        });
    }


//    public void pushShare(int videoId, int postion) {
//        Map params = new HashMap();
//        params.put("videoId", videoId);
//        NetWorkRequest.videoShare(getView().getContext(), params,postion, new IdResponseListener() {
//            @Override
//            public void onSuccess(Object o, int position) {
//            }
//
//            @Override
//            public void onFail(String retMsg, String retCode, int position) {
//            }
//        });
//    }


//    public void setOnShareMenuClickListener(OnTopicShareMenuClick listener) {
//        this.listener = listener;
//    }
//
//    public interface OnTopicShareMenuClick {
//        void onClickDownload(TTVideoInfo info);
//        void onClickReport(TTVideoInfo info);
//    }
}
