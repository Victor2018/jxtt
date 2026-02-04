package cn.tfb.msshop.ttlibrary.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;
import android.view.View;

import com.tencent.rtmp.TXLiveBase;
import com.tencent.ugc.TXUGCBase;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTBindPhoneStatusListener;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TXUGCKeyInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ucg.TTUCGVideoRecordActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHomeTownSettingActivity;
import cn.tfb.msshop.ttlibrary.ui.TTPublishImgActivity;
import cn.tfb.msshop.ttlibrary.widget.NoTownDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAgreementDialog;
import cn.tfb.msshop.ttlibrary.widget.TTNoRealNameDialog;

/**
 * @author AJY
 * @date 2019/9/25
 * @description
 */
public class TTVideoRecodeManage {
    private static TTVideoRecodeManage instance;
    private TTVideoRecodeManage() {}
    private String startClassName = null;
    private int startClassHashcode = 0;

    public static TTVideoRecodeManage getInstance(){
        if (instance ==null) instance = new TTVideoRecodeManage();
        return instance;
    }

    private boolean hasGetTXUGCInfo = false;


    public String getStartClassName() {
        return startClassName;
    }

    public int getStartClassHashcode() {
        return startClassHashcode;
    }

    public <T> void startRecordVideoPage(Context context, FragmentManager fragmentManager, T t){
        startRecordVideoPage(context,fragmentManager);
        startClassName = t.getClass().getName();
        startClassHashcode = t.hashCode();
    }

    public void startRecordVideoPage(Context context, FragmentManager fragmentManager) {
        startClassName = null;
        startClassHashcode = 0;
        if (!TTConfig.hasLogin() && TTConfig.userAccount == null || TextUtils.isEmpty(TTConfig.getUserId()) || "".equals(TTConfig.getUserId())) {
            TTConfig.noUserLoginDo(context);
            return;
        }
        if (TTConfig.TTPublishing) {
            PromptHelper.showToast(context, "视频发布中请等待…");
            return;
        }
        checkBlacklist(context,fragmentManager);
    }

    private void checkBlacklist(final Context context, final FragmentManager fragmentManager) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("mbphn", TTConfig.getUserName());
        NetWorkRequest.checkBlacklist(context, params, true, new IResponseListener<TTUserAccount>() {
            @Override
            public void onSuccess(TTUserAccount entity) {
                if (entity == null) {
                    PromptHelper.showToast(context,"网络异常，请稍后再试。");
                    return;
                }
                TTConfig.userAccount = entity;
                TTConfig.setUserHomeTown(entity.getHeadlineHomeAddress());
                TTConfig.setHomeNumber(entity.getHometownNum());
                checkData(context,fragmentManager);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(context, retMsg);
            }
        });
    }

    private void checkData(final Context context, final FragmentManager fragmentManager){
        if (TTConfig.userAccount.getIsBlacklist() == 1) {
            PromptHelper.showToast(context, "你已被加入黑名单，禁止发布！");
            return;
        }

        if (TTConfig.userAccount.getIscheck() != 1 && TTConfig.userAccount.getPublishVideoCount() >= 30) {
            showNoRealNameDialog(context, fragmentManager);
            return;
        }

        if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
            showSetTownDialog(context,fragmentManager);
            return;
        }

        TTConfig.isBindPhone(context, new TTBindPhoneStatusListener() {
            @Override
            public void onResult(boolean isBind) {
                if (isBind){
                    if (TTConfig.userAccount.getIsRead() == 1) {
                        startVideoRecordActivity(context,fragmentManager);
                    } else {
                        showAgreementDialog(context,fragmentManager);
                    }
                }
            }
        });
    }

    private TTAgreementDialog agreementDialog;

    private void showAgreementDialog(final Context context, final FragmentManager fragmentManager) {
        if (agreementDialog == null) {
            agreementDialog = new TTAgreementDialog();
            agreementDialog.setListener(new TTAgreementDialog.OnAgreeListener() {
                @Override
                public void agree() {
                    TTConfig.userAccount.setIsRead(1);
                    startVideoRecordActivity(context,fragmentManager);
                }
            });
        }
        if (!agreementDialog.isAdded()) { //判断是否显示
            agreementDialog.show(fragmentManager, "agreementDialog");
        }
    }

    private void startVideoRecordActivity(final Context context, final FragmentManager fragmentManager) {

        PermissionUtils.permission(
                PermissionConstants.STORAGE,
                PermissionConstants.CAMERA,
                PermissionConstants.MICROPHONE,
                PermissionConstants.LOCATION)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @SuppressLint("MissingPermission")
                    @Override
                    public void onGranted() {
                        if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
                            showSetTownDialog(context,fragmentManager);
                        } else {
                            if (hasGetTXUGCInfo)
                                TTUCGVideoRecordActivity.start(context);
                            else
                                getTXUGCKey(context,true);
                        }
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(context,"发布视频需要拍摄、录音、存储和定位权限，请给予权限");
                    }
                })
                .request();
    }

    private void getTXUGCKey(final Context context, boolean b) {
        NetWorkRequest.getTXUGCKey(context, null, true, new IMyResponseListener<TXUGCKeyInfo>() {
            @Override
            public void onSuccess(TXUGCKeyInfo info, boolean isStart) {
                hasGetTXUGCInfo = true;
                if (info != null) {
                    TXLiveBase.setAppID(info.appinfo_id);
                    TXUGCBase.getInstance().setLicence(TTConfig.getApplication(), info.appinfo_licenceURL, info.appinfo_licenceKey);
                }
                if (isStart)
                    TTUCGVideoRecordActivity.start(context);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isStart) {
                if (isStart) {
                    PromptHelper.showToast(context,"网络异常，请稍后再试。");
                }
            }
        });
    }


    private NoTownDialog setTownDialog;
    private void showSetTownDialog(final Context context, FragmentManager fragmentManager) {
        setTownDialog = new NoTownDialog()
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        TTHomeTownSettingActivity.start(context);
                        setTownDialog.dismiss();
                    }
                });
        setTownDialog.show(fragmentManager, "setTownDialog");
    }

    private TTNoRealNameDialog noRealNameDialog;

    private void showNoRealNameDialog(final Context context, FragmentManager fragmentManager) {
        if (noRealNameDialog == null) {
            noRealNameDialog = new TTNoRealNameDialog();
        }
        noRealNameDialog.setOnCLickRealName(new TTNoRealNameDialog.OnCLickRealName() {
            @Override
            public void clickRealName() {
                //跳转实名认证
                if (noRealNameDialog != null)
                    noRealNameDialog.dismiss();
            }
        });
        noRealNameDialog.show(fragmentManager, "TTNoRealNameDialog");
    }

    public void startPublishPhoto(final Context context){
        startPublishPhoto(context,false);
    }

    public void startPublishPhoto(final Context context, final boolean returnMain){
        TTConfig.isBindPhone(context, new TTBindPhoneStatusListener() {
            @Override
            public void onResult(boolean isBind) {
                if (isBind){
                    TTPublishImgActivity.start(context,returnMain);
                }
            }
        });
    }

}
