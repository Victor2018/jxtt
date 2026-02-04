package cn.tfb.msshop.ttlibrary.widget;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;

import com.mvp.base.util.UmengEventUtils;
import com.tencent.cos.xml.utils.StringUtils;
import com.tencent.cos.xml.utils.URLEncodeUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.CopyVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTShareUtil;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PGiftReceiveDataBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PShareBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;

/**
 * @author XiangBill
 * @date 2019-3-19
 * @description 主题分享的dialog
 * @params
 */

public class TopicShareDialog extends BaseDialog implements View.OnClickListener {

    public static final int TOPIC_LIST = 3;
    public static final int TOPIC_MORE_LIST = 4;
    public static final int TOPIC_RANKING_LIST = 5;
    public static final int MAP_VIDEO_LIST = 8;
    public static final int TOPIC_VOTING = 6;
    public static final int SHARE_VIDEO = 7;
    public static final int SHARE_MY_PROMOTION_CODE = 9;//我的推广码
    public static final int SHARE_HOMETOWN_RED_LIST = 10;//家乡红人榜单
    public static final int SHARE_MY_LEVEL_LIST = 11;//用户晋级
    public static final int SHARE_SIGN_UP = 12;//招募报名
    public static final int SHARE_MY_LEVEL_UP = 13;//等级提升页
    public static final int SHARE_GIFT_RECEIVE = 14;//礼品领取分享
    public static final int INVITE_GIFI_SHARE = 15;//邀請頁礼品领取分享
    public static final int INVITE_NEW_GIFI_SHARE = 16;//领取新人礼包

    //    public static final int SHARE_GIFT_RECEIVE = 14;//礼品领取分享
    public static final int SHARE_SHOP_WINDOW = 20;
    private int shareType; //分享類型 3 话题集合 4 更多话题 5 更多榜单 6 话题投票 8 地图视频分享
    private String topicId;//分享主題ID
    private String address;//地图地址(市+镇))
    private String streetId;//镇编号
    private int defaultPicRes;
    private int videoId;

    private String giftId;

    private GiftInfo giftInfo;//礼物信息

    private String userId;//用户ID，橱窗分享需要

    private TTShopWindowInfo windowInfo;//橱窗信息,橱窗分享需要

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
        view.findViewById(R.id.ll_url).setOnClickListener(this);
        view.findViewById(R.id.ll_url).setVisibility(shareType == SHARE_SHOP_WINDOW || shareType == INVITE_NEW_GIFI_SHARE ? View.VISIBLE : View.GONE);
        setAnimations(R.style.BottomDialog_Animation);
        setGravity(Gravity.BOTTOM);
    }

    public void setGiftInfo(GiftInfo giftInfo) {
        this.giftInfo = giftInfo;
    }

    public void setGiftId(String giftId) {
        this.giftId = giftId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setShopWindowInfo(TTShopWindowInfo windowInfo) {
        this.windowInfo = windowInfo;
    }

    public void show(FragmentManager manager, int shareType, String topicId, int defaultPicRes) {
        this.shareType = shareType;
        this.topicId = topicId;
        this.defaultPicRes = defaultPicRes;
        super.show(manager, "TopicShareDialog");
    }

    public void show(FragmentManager manager, int shareType, String address, String streetId) {
        this.shareType = shareType;
        this.address = address;
        this.streetId = streetId;
        super.show(manager, "TopicShareDialog");
    }

    public void show(FragmentManager manager, int shareType, int videoId) {
        this.shareType = shareType;
        this.videoId = videoId;
        super.show(manager, "TopicShareDialog");
    }

    public void show(FragmentManager manager, int shareType) {
        this.shareType = shareType;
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
            } else {
                if (shareType == SHARE_VIDEO) {
                    getShareVideoToWX(videoId, 1);
                } else if (shareType == MAP_VIDEO_LIST) {
                    getCommonShare(0, 16,false);
                } else if (shareType == SHARE_MY_PROMOTION_CODE) {
                    getCommonShare(0, 1,false);
                } else if (shareType == SHARE_HOMETOWN_RED_LIST) {
                    getCommonShare(0, 2,false);
                } else if (shareType == SHARE_MY_LEVEL_LIST) {
                    getCommonShare(0, 3,false);
                } else if (shareType == SHARE_MY_LEVEL_UP) {
                    getCommonShare(0, 3,false);
                } else if (shareType == SHARE_SIGN_UP) {
                    getCommonShare(0, 5,false);
                } else if (shareType == SHARE_GIFT_RECEIVE) {
                    getCommonShare(0, 6,false);
                } else if (shareType == SHARE_SHOP_WINDOW) {
                    getCommonShare(0, 13,false);
                } else if (shareType == INVITE_GIFI_SHARE) {
                    getCommonShare(0, 14,false);
                } else if (shareType == INVITE_NEW_GIFI_SHARE) {
                    getCommonShare(0, 15,false);
                } else {
                    getShareWX(true);
                }
            }
        } else if (viewId == R.id.ll_wx_moment) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
            } else {
                if (shareType == SHARE_VIDEO) {
                    getShareVideoToWX(videoId, 2);
                } else if (shareType == MAP_VIDEO_LIST) {
                    getCommonShare(2, 16,false);
                } else if (shareType == SHARE_MY_PROMOTION_CODE) {
                    getCommonShare(2, 1,false);
                } else if (shareType == SHARE_HOMETOWN_RED_LIST) {
                    getCommonShare(2, 2,false);
                } else if (shareType == SHARE_MY_LEVEL_LIST) {
                    getCommonShare(2, 3,false);
                } else if (shareType == SHARE_MY_LEVEL_UP) {
                    getCommonShare(2, 3,false);
                } else if (shareType == SHARE_SIGN_UP) {
                    getCommonShare(2, 5,false);
                } else if (shareType == SHARE_GIFT_RECEIVE) {
                    getCommonShare(2, 6,false);
                } else if (shareType == SHARE_SHOP_WINDOW) {
                    getCommonShare(2, 13,false);
                } else if (shareType == INVITE_GIFI_SHARE) {
                    getCommonShare(2, 14,false);
                } else if (shareType == INVITE_NEW_GIFI_SHARE) {
                    getCommonShare(2, 15,false);
                }else {
                    getShareWX(false);
                }
            }
        } else if (viewId == R.id.ll_qq) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
            } else {
                if (shareType == SHARE_VIDEO) {
                    getShareVideoToQQ(videoId);
                } else if (shareType == MAP_VIDEO_LIST) {
                    getCommonShare(1, 16,false);
                } else if (shareType == SHARE_MY_PROMOTION_CODE) {
                    getCommonShare(1, 1,false);
                } else if (shareType == SHARE_HOMETOWN_RED_LIST) {
                    getCommonShare(1, 2,false);
                } else if (shareType == SHARE_MY_LEVEL_LIST) {
                    getCommonShare(1, 3,false);
                } else if (shareType == SHARE_MY_LEVEL_UP) {
                    getCommonShare(1, 3,false);
                } else if (shareType == SHARE_SIGN_UP) {
                    getCommonShare(1, 5,false);
                } else if (shareType == SHARE_GIFT_RECEIVE) {
                    getCommonShare(1, 6,false);
                } else if (shareType == SHARE_SHOP_WINDOW) {
                    getCommonShare(1, 13,false);
                } else if (shareType == INVITE_GIFI_SHARE) {
                    getCommonShare(1, 14,false);
                } else if (shareType == INVITE_NEW_GIFI_SHARE) {
                    getCommonShare(1, 15,false);
                }else {
                    getShareQQ();
                }
            }
        } else if (viewId == R.id.ll_url) {
            if (shareType == SHARE_SHOP_WINDOW) {
                getShareUrl(shareType);
            }else if(shareType == INVITE_NEW_GIFI_SHARE){
                getCommonShare(1, 15,true);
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
        if (shareType == TOPIC_VOTING) {
            params.put("isvote", 1);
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
        if (shareType == TOPIC_VOTING) {
            params.put("isvote", 1);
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

    /**
     * 获取通用分享数据
     *
     * @param shareAction 0 分享微信好友 1 qq分享 2朋友圈分享
     * @param type        1-招募页,2-用户榜单,3-用户晋级,4-成功晋级页, 5 招募报名，6 礼品领取
     *                    10:广场下载分享二维码11:广场分享h5 12、图片分享(parameter=;imagesId=1)
     *                    13、橱窗分享 14 邀请好友送礼分享 15.领取新人礼包  16 镇集合视频,图片
     */
    private void getCommonShare(final int shareAction, final int type, final boolean isCopy) {
        Map params = new HashMap();
        if (type == 12 || type == 13) {
            params.put("userId", userId);
        } else {
            params.put("userId", TTConfig.getUserId());
        }
        params.put("type", type);
        params.put("state", shareAction);//默认微信分享，1其他分享
        if (shareAction == 1 && type == 3) {
            params.put("parameter", ",userId=" + TTConfig.getUserId());
        }
        if ((type == 6 || type == 14) && giftInfo != null) {
            params.put("giftId", giftInfo.giftId);
            params.put("parameter", ";giftId=" + giftInfo.giftId);
        }
        if ((type == 6 || type == 14) && !TextUtils.isEmpty(giftId)) {
            params.put("giftId", giftId);
            params.put("parameter", ";giftId=" + giftId);
        }
        if (type == 16) {
            params.put("parameter", ";streetId=" + streetId + ";address=" + address);
        }
        NetWorkRequest.getCommonShare(getView().getContext(), params, new IResponseListener<TopicShareInfoEntity>() {
            @Override
            public void onSuccess(TopicShareInfoEntity entity) {
                if (entity == null) {
                    Log.e(getClass().getSimpleName(), "entity == null");
                    return;
                }
                if (shareAction == 0) {
                   /* if (shareType == SHARE_MY_PROMOTION_CODE) {
                        shareImage2Wx(entity,true);
                    } else {
                        shareWx(entity, true);
                    }*/
                    shareWx(entity, true);
                    pushGiftSharePoint(1);
                } else if (shareAction == 2) {
                    shareWx(entity, false);
                   /* if (shareType == SHARE_MY_PROMOTION_CODE) {
                        shareImage2Wx(entity,false);
                    } else {
                        shareWx(entity, false);
                    }*/
                    pushGiftSharePoint(3);
                } else if (shareAction == 1) {
                    if(isCopy){
                        copySuccess2(entity.getShareDesc()+entity.getShareUrl());
                        dismiss();
                        return;
                    }
                    shareQQ(entity);
                    pushGiftSharePoint(2);
                    /*if (shareType == SHARE_MY_PROMOTION_CODE) {
                        shareQQImage(entity);
                    } else {
                        shareQQ(entity);
                    }*/
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }


    //businessType 业务类型:0、视频分享 1、图片分享 2、橱窗分享
    private void getShareUrl(int type) {
        if (type != SHARE_SHOP_WINDOW) return;
        Map params = new HashMap();
        params.put("businessType", 2);
        params.put("userId", userId);
        NetWorkRequest.copyVideoUrl(getContext(), params, new IResponseListener<CopyVideoInfo>() {
            @Override
            public void onSuccess(CopyVideoInfo copyVideoInfo) {
                copySuccess(copyVideoInfo.data);
                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(), retMsg);
            }
        });
    }

    public void copySuccess(String s) { //【橱窗名称】#链接#点击链接查看他私藏的宝贝~
        StringBuilder builder = new StringBuilder();
        ClipboardManager systemService = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        builder.append(String.format("【%s】#%s#点击链接查看他私藏的宝贝~", windowInfo == null ? "" : windowInfo.windowNickName, s));
        LogUtils.e("复制链接", builder.toString());
        if (systemService != null) {
            systemService.setPrimaryClip(ClipData.newPlainText("", builder.toString()));
            PromptHelper.showToast(getContext(), "复制成功");
        }
    }

    public void copySuccess2(String copyStr) {
        //获取剪贴板管理器：
        ClipboardManager cm = (ClipboardManager) getContext().getApplicationContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            // 创建普通字符型ClipData
            ClipData mClipData = ClipData.newPlainText("", copyStr);
            // 将ClipData内容放到系统剪贴板里。
            cm.setPrimaryClip(mClipData);
            PromptHelper.showToast(getContext(), "复制成功");
        }
    }

    private void pushGiftSharePoint(int shareAction) {
        if (shareType == SHARE_GIFT_RECEIVE && giftInfo != null) {
            PGiftReceiveDataBean<PShareBean> bean = new PGiftReceiveDataBean<>(1, giftInfo, new PShareBean(shareAction));
            SensorsUtils.track(bean);
        }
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
                        TTShareUtil.shareToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), defaultPicRes);
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(), "分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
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
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(TTConfig.getApplication(), "share_wechat_friend_click");
            }
            TTShareUtil.shareToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), defaultPicRes);
        } else {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(getContext(), "share_wechat_click");
            }
            String title = entity.getShareName();
            if (shareType == SHARE_MY_LEVEL_LIST) {
                title = entity.getShareDesc();
            }
            TTShareUtil.shareToWeChat(getContext(), false, title, entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), defaultPicRes);
        }
//        pushShare(info.getId(), postion);
        dismiss();
    }

    public void getShareVideoToQQ(int videoId) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId", TTConfig.getUserId());
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.getShareInfo(getView().getContext(), params, 0, new IdResponseListener<VideoShareInfoEntity>() {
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
        params.put("userId", TTConfig.getUserId());
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.getShareInfoWx(getView().getContext(), params, postion, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareVideoToWx(entity, postion);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    private void shareVideoToWx(VideoShareInfoEntity entity, int postion) {
        if (postion == 1) {
            TTShareUtil.shareTTVideToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
        } else {
            TTShareUtil.shareTTVideToWeChat(getContext(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
        }
        pushShareVideo(videoId, postion);
        dismiss();
    }

    private void shareVideoToQQ(final VideoShareInfoEntity entity) {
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
                        pushShareVideo(videoId, 0);
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(), "分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
        dismiss();
    }

    private void shareMapVideoToQQ(final VideoShareInfoEntity entity) {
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
                        TTShareUtil.shareToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.icon_map_video_share);
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(), "分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
        dismiss();
    }

    public void pushShareVideo(int videoId, int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        NetWorkRequest.videoShare(getView().getContext(), params, postion, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
            }
        });
    }


    private void shareMapVideoToWx(VideoShareInfoEntity entity, int postion) {
        if (postion == 1) {
            TTShareUtil.shareToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.icon_map_video_share);
        } else {
            TTShareUtil.shareToWeChat(getContext(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.icon_map_video_share);
        }
        dismiss();
    }


    public void getShareMapVideoToQQ(String address) {
        Map params = new HashMap();
        params.put("address", address);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.mapVideoShareOther(getView().getContext(), params, new IdResponseListener<VideoShareInfoEntity>() {

            @Override
            public void onSuccess(VideoShareInfoEntity videoShareInfoEntity, int position) {
                shareMapVideoToQQ(videoShareInfoEntity);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void getShareMapVideoToWechat(final String address, final int postions) {
        Map params = new HashMap();
        params.put("address", address);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.mapVideoShareWechat(getView().getContext(), params, new IdResponseListener<VideoShareInfoEntity>() {

            @Override
            public void onSuccess(VideoShareInfoEntity videoShareInfoEntity, int position) {
                shareMapVideoToWx(videoShareInfoEntity, postions);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }
}
