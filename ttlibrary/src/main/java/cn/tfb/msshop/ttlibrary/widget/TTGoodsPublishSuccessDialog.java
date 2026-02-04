package cn.tfb.msshop.ttlibrary.widget;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.support.v4.app.FragmentManager;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.CopyVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.TTShareUtil;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PShareBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;

/**
 * @author AJY
 * @date 2019/10/22
 * @description 发布带货视频成功后弹窗
 */
public class TTGoodsPublishSuccessDialog extends BaseDialog implements View.OnClickListener {

    private TTVideoInfo info;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_goods_publish_success;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        setCancelable(false);
        view.findViewById(R.id.tv_wechat).setOnClickListener(this);
        view.findViewById(R.id.tv_moments).setOnClickListener(this);
        view.findViewById(R.id.tv_qq).setOnClickListener(this);
        view.findViewById(R.id.tv_copy).setOnClickListener(this);
        view.findViewById(R.id.tv_close).setOnClickListener(this);
    }

    @Override
    public void setLayoutParams(WindowManager.LayoutParams lp) {
        lp.width = (int) (ScreenUtil.getScreenWidth() * 7.6F / 10);
    }

    public void show(FragmentManager manager,TTVideoInfo info) {
        this.info = info;
        super.show(manager, "TTGoodsPublishSuccessDialog");
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_close){
            dismiss();
        }else if (id == R.id.tv_wechat){
            getShareWX(info.getId(),1);
        }else if (id == R.id.tv_moments){
            getShareWX(info.getId(),2);
        }else if (id == R.id.tv_qq){
            getShare(info.getId(),0);
        }else if (id == R.id.tv_copy){
            copyVideoUrl(info.getId());
        }
    }


    //-------------------------  分享视频 -------------------------------------
    public void getShare(int videoId, int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId",TTConfig.getUserId());
        params.put("location",LocationUtil.getInstance().getLocation());
        params.put("type",2);
        NetWorkRequest.getShareInfo(getView().getContext(), params,postion, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareQQ(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void getShareWX(int videoId, final int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId",TTConfig.getUserId());
        params.put("location",LocationUtil.getInstance().getLocation());
        params.put("type",2);
        NetWorkRequest.getShareInfoWx(getView().getContext(), params,postion, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareWx(entity,postion);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    private void shareWx(VideoShareInfoEntity entity, int postion){
            PTTPlayVideoPageDataBean<PShareBean> bean = new PTTPlayVideoPageDataBean<>((TTVideoInfo) info, 5);
            if (postion == 1) {
                TTShareUtil.shareTTVideToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
                bean.Detail_Info = new PShareBean(1);
            } else {
                TTShareUtil.shareTTVideToWeChat(getContext(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
                bean.Detail_Info = new PShareBean(3);
            }
            SensorsUtils.track(bean);
            pushShare(info.getId(),postion);
            dismiss();
    }

    private void shareQQ(VideoShareInfoEntity entity){
            TTShareUtil.shareTTVideoToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
            PTTPlayVideoPageDataBean<PShareBean> bean = new PTTPlayVideoPageDataBean<>((TTVideoInfo) info, 5);
            bean.Detail_Info = new PShareBean(2);
            SensorsUtils.track(bean);
            pushShare(info.getId() ,0);
            dismiss();
    }

    //-------------------------  分享视频 END   -------------------------------------


    public void pushShare(int videoId, int position) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("businessType",0);
        NetWorkRequest.videoShare(getView().getContext(), params,position, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
            }
        });
    }

    //businessType 业务类型:0、视频分享 1、图片分享 2、橱窗分享
    public void copyVideoUrl(int id){
        Map params = new HashMap();
        params.put("businessType",0);
        params.put("videoId", id);
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.copyVideoUrl(getContext(), params, new IResponseListener<CopyVideoInfo>() {
            @Override
            public void onSuccess(CopyVideoInfo copyVideoInfo) {
                copySuccess(copyVideoInfo.data);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    public void copySuccess(String s){
        PTTPlayVideoPageDataBean<String> bean = new PTTPlayVideoPageDataBean<>(info, 7);
        SensorsUtils.track(bean);
        new TTVideoCopyUrlDialog<>().show(getFragmentManager(),info,s);
        dismiss();
    }

}
