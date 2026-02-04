package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.text.TextUtils;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.dialog.HomeToneRecordDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SetHomeToneDialog;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;

/**
 * @author XiangBill
 * @date 2019-9-23
 * @description 家乡音工具类
 * @params
 */

public class HomeTownRecordUtils {

    private static HomeTownRecordUtils recordUtils = null;
    private Context context;
    private Player mPlayer;
    private String voiceUrl;
    private boolean delHomeTone;
    private HomeToneRecordDialog mHomeToneRecordDialog;

    private HomeTownRecordUtils(Context context, String voiceUrl) {
        this.context = context;
        this.voiceUrl = voiceUrl;
    }

    /**
     * @param context  必传 上下文 彈窗等都依賴上下文
     * @param voiceUrl 必传 录音url 用来区分是修改还是新增录音
     * @return
     */
    public static HomeTownRecordUtils getInstance(Context context, String voiceUrl) {
        if (recordUtils == null) {
            synchronized (HomeTownRecordUtils.class) {
                if (recordUtils == null) {
                    recordUtils = new HomeTownRecordUtils(context, voiceUrl);
                }
            }
        }
        return recordUtils;
    }

    /**
     * 彈出刪除和重錄dialog
     */
    private void showSetHomeToneDlg() {
        if (context == null) return;
        try {
            if (mHomeToneRecordDialog == null) {
                mHomeToneRecordDialog = new HomeToneRecordDialog(context);
            }
            SetHomeToneDialog setHomeToneDialog = new SetHomeToneDialog(context);
            setHomeToneDialog.setOnHomeToneSetListener(new SetHomeToneDialog.OnHomeToneSetListener() {
                @Override
                public void OnHomeToneSet(boolean delHomeTones) {
                    if (mHomeToneRecordDialog != null) {
                        mHomeToneRecordDialog.dismiss();
                        mHomeToneRecordDialog.onDestroy();
                        mHomeToneRecordDialog = null;
                    }
                    if (delHomeTones) {
                        PromptHelper.showLoadingDialog(context);
                        delHomeTone = delHomeTones;
                        sendUpdateVoiceRequest(voiceUrl, 0, true);
                        return;
                    }
                    HomeToneRecordDialog homeToneRecordDialog = new HomeToneRecordDialog(context);
                    homeToneRecordDialog.setOnHomeToneRecordListener(new HomeToneRecordDialog.OnHomeToneRecordListener() {
                        @Override
                        public void OnHomeToneRecord(String voicePath, int time) {
                            uploadVoice(voicePath, time);
                        }
                    });
                    homeToneRecordDialog.show();
                }
            });
            setHomeToneDialog.show();
        } catch (Exception e) {
            PromptHelper.showToast(context, context.getResources().getString(R.string.tt_act_no_run));
        }
    }

    /**
     * 直接彈出錄音dialog
     */
    public void showRecordDialog() {
        if (context == null) return;
        try {
            if (TextUtils.isEmpty(voiceUrl)) {
                if (mHomeToneRecordDialog != null) {
                    mHomeToneRecordDialog.show();
                    return;
                } else {
                    mHomeToneRecordDialog = new HomeToneRecordDialog(context);
                    mHomeToneRecordDialog.setOnHomeToneRecordListener(new HomeToneRecordDialog.OnHomeToneRecordListener() {
                        @Override
                        public void OnHomeToneRecord(String voicePath, int time) {
                            uploadVoice(voicePath, time);
                        }
                    });
                    mHomeToneRecordDialog.show();
                    return;
                }
            }
            showSetHomeToneDlg();
        } catch (Exception e) {
            PromptHelper.showToast(context, context.getResources().getString(R.string.tt_act_no_run));
        }
    }

    /**
     * 上传家乡音到腾讯COS
     *
     * @param voicePath
     * @param voiceLength
     */
    public void uploadVoice(final String voicePath, final int voiceLength) {
        if (context == null) return;
        PromptHelper.showLoadingDialog(context);
        COSManager.getInstance().upload(COSManager.Type.VOICE, voicePath, new COSManager.COSUploadListener() {

            @Override
            public void onProgress(int progress) {
            }

            @Override
            public void onUploadResult(boolean isSuccess, String msg, String filePath) {
                if (!isSuccess || TextUtils.isEmpty(filePath)) {
                    PromptHelper.dismissLoadingDialog();
                    PromptHelper.showToast(context, msg);
                    return;
                }
                sendAddVoiceRequest(filePath, voiceLength);
            }
        });
    }

    /**
     * 發出去的請求 act 或者 frag 里实现接口就行
     *
     * @param voiceUrl
     * @param voiceLength
     */
    private void sendAddVoiceRequest(String voiceUrl, int voiceLength) {
        //如果已经设置家乡音则调用修改接口更新家乡音
        if (!TextUtils.isEmpty(this.voiceUrl)) {
            sendUpdateVoiceRequest(voiceUrl, voiceLength, false);
            return;
        }
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("voiceUrl", voiceUrl);
        params.put("videoType", 1);
        NetWorkRequest.addVoice(context, params, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                PromptHelper.dismissLoadingDialog();
                if (context == null) return;
                PromptHelper.showToast(context, context.getResources().getString(R.string.hometown_voice_upload_success));
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                PromptHelper.dismissLoadingDialog();
                if (context == null) return;
                PromptHelper.showToast(context, retMsg);
            }
        });
    }

    private void sendUpdateVoiceRequest(final String homeToneVoiceUrl, int voiceLength, boolean delHomeTones) {
        this.voiceUrl = homeToneVoiceUrl;
        if (TextUtils.isEmpty(homeToneVoiceUrl)) {
            ToastUtils.show(context, context.getResources().getString(R.string.not_set_hometown_voice_tip));
            return;
        }
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("voiceUrl", homeToneVoiceUrl);
        params.put("voiceLength", voiceLength);
        params.put("isDel", delHomeTones ? 1 : 0);
        NetWorkRequest.updateVoice(context, params, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                PromptHelper.dismissLoadingDialog();
                if (context == null) return;
                if (delHomeTone) {
                    voiceUrl = null;
                    PromptHelper.showToast(context, context.getResources().getString(R.string.hometown_voice_del_success));
                } else {
                    PromptHelper.showToast(context, context.getResources().getString(R.string.hometown_voice_update_success));
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                PromptHelper.dismissLoadingDialog();
                if (context == null) return;
                PromptHelper.showToast(context, retMsg);
            }
        });
    }

    public void playerPause() {
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.pause();
            }
        }
    }

    public void playerClose() {
        if (mPlayer != null) {
            mPlayer.close();
            mPlayer = null;
        }
    }

    public void destroy() {
        homeToneRecordDialogDismiss();
        playerClose();
        recordUtils = null;
    }

    private void homeToneRecordDialogDismiss() {
        if (mHomeToneRecordDialog != null) {
            mHomeToneRecordDialog.dismiss();
            mHomeToneRecordDialog.onDestroy();
            mHomeToneRecordDialog = null;
        }
    }

    public Player getmPlayer() {
        if (mPlayer == null) {
            mPlayer = new Player(MainHandler.get());//初始化播放器
        }
        return mPlayer;
    }

    public void setmPlayer(Player mPlayer) {
        this.mPlayer = mPlayer;
    }

    public Context getContext() {
        return context;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * 如需要回调自行实现
     *
     * @param <T>
     */
    public interface VoiceInterface<T> {

        /**
         * 添加语音
         *
         * @param data
         * @param msg
         */
        void OnAddVoice(T data, String msg);

        /**
         * 修改语音
         *
         * @param data
         * @param msg
         */
        void OnUpdateVoice(T data, String msg);
    }
}
