package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;

import com.alibaba.fastjson.JSON;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.UpdateBackgroundParm;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsItemInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.view.ITTMyMsgView;

/**
 * @author XiangBill
 * @date 2019-9-21
 * @description 我的信息P 层
 * @params
 */

public class TTMyMsgPresenterImpl extends MyBasePresenterImpl<ITTMyMsgView> {

    public TTMyMsgPresenterImpl(ITTMyMsgView view) {
        super(view);
    }

    public void modifyUserNickname(final String nickName) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("loginToken", TTConfig.getUserLoginToken());
        params.put("nickname", nickName);
        NetWorkRequest.modifyUserNickname(getView().getContext(), params, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), getView().getContext().getResources().getString(R.string.tt_nike_name_update_success));
                getView().modifyUserNickname();
                if (TTConfig.userAccount == null) return;
                TTConfig.userAccount.setNickName(nickName);
                if (TTConfig.userAccount.getType() == 1){
                    TTConfig.userAccount.setUsername(nickName);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void modifyUserHead(final String headPortrait) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("loginToken", TTConfig.getUserLoginToken());
        params.put("headPortrait", headPortrait);
        NetWorkRequest.modifyUserHead(getView().getContext(), params, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), getView().getContext().getResources().getString(R.string.tt_nike_name_update_success));
                getView().modifyUserHead(headPortrait);
//                TTConfig.userAccount.setUserLog2(headPortrait);
                DataObservable.getInstance().setData(Constant.Action.MODIFY_AVATAR_SUCCESS);//通知广场弹窗刷新头像信息
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().modifyUserHead("");
            }
        });
    }

    public void getVideoGoodsData() {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.getVideoGoodsData(getView().getContext(), params, new IMyResponseListener<VideoGoodsInfo>() {
            @Override
            public void onSuccess(VideoGoodsInfo videoGoodsInfo, boolean isMore) {
                if (getView() == null) return;
                getView().getVideoGoodsData(videoGoodsInfo);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void getVideoGoodsDataApply(final String picUrl) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("picUrl", picUrl);
        NetWorkRequest.getVideoGoodsDataApply(getView().getContext(), params, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), getView().getContext().getResources().getString(R.string.tt_submit_success));
                getView().getVideoGoodsDataApply();
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                getView().getVideoGoodsDataApply();
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void checkBlacklist() {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("mbphn", TTConfig.getUserName());
        NetWorkRequest.checkBlacklist(getView().getContext(), params, false, new IResponseListener<TTUserAccount>() {

            @Override
            public void onSuccess(TTUserAccount entity) {
                if (getView() == null) return;
                TTConfig.userAccount = entity;
                TTConfig.setUserHomeTown(entity.getHeadlineHomeAddress());
                TTConfig.setHomeNumber(entity.getHometownNum());
                getView().getContext().sendBroadcast(new Intent(TTConstant.USER_ACCOUNT_CHANGE));
                getView().checkBlackList();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }


    /**
     * 上传个人主页背景图片到腾讯COS
     *
     * @param imgPath
     */
    public void uploadBackground(final String imgPath, final UpdateBackgroundPresenterImpl updateBackgroundPresenter) {
        COSManager.getInstance().upload(COSManager.Type.IMAGE, imgPath, new COSManager.COSUploadListener() {
            @Override
            public void onProgress(int progress) {
            }

            @Override
            public void onUploadResult(boolean isSuccess, String msg, String filePath) {
                if (!isSuccess || TextUtils.isEmpty(filePath)) {
                    ToastUtils.show(getView().getContext(), msg);
                    return;
                }
                sendUpdateBackgroundRequest(filePath, updateBackgroundPresenter);
            }
        });
    }

    private int index = 0;
    private StringBuilder stringBuilder = new StringBuilder();

    /**
     * 上传截图 循环调用
     * @param imgPathList
     */
    public void uploadGoodsDataImg(final List<VideoGoodsItemInfo> imgPathList) {
        if (imgPathList == null || imgPathList.isEmpty()) return;
        if (index == imgPathList.size() - 1) {
            getVideoGoodsDataApply(stringBuilder.toString());
            index = 0;
            stringBuilder = new StringBuilder();
            return;
        }
        String picUrl = imgPathList.get(index).getPicUrl();
        if (picUrl != null && !picUrl.isEmpty()) {
            COSManager.getInstance().upload(TTMyMsgPresenterImpl.this, COSManager.Type.IMAGE, picUrl, new COSManager.COSUploadListener() {
                @Override
                public void onProgress(int progress) {
                }

                @Override
                public void onUploadResult(boolean isSuccess, String msg, String filePath) {
                    if (!isSuccess || TextUtils.isEmpty(filePath)) {
                        index = 0;
                        stringBuilder = new StringBuilder();
                        ToastUtils.show(getView().getContext(), msg);
                        getView().upLoadCancel();
                        return;
                    }
                    if (index == 0) {
                        stringBuilder.append(filePath);
                    } else {
                        stringBuilder.append("@").append(filePath);
                    }
                    index++;
                    uploadGoodsDataImg(imgPathList);
                }
            });
        }
    }

    private void sendUpdateBackgroundRequest(String picUrl, UpdateBackgroundPresenterImpl updateBackgroundPresenter) {
        if (updateBackgroundPresenter == null) return;
        UpdateBackgroundParm parm = new UpdateBackgroundParm();
        parm.userId = TTConfig.getUserId();
        parm.backgroundPic = picUrl;
        updateBackgroundPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.UPDATE_BACKGROUND_URL),
                WebConfig.getHttpHeaderParm(getView().getContext()), JSON.toJSONString(parm));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        COSManager.getInstance().cancel(this);
    }

    public void cancelUpLoad() {
        COSManager.getInstance().cancel(this);
    }
}
