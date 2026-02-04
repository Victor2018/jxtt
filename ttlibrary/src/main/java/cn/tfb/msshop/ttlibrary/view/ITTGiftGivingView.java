package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;
import com.tencent.ugc.TXVideoEditConstants;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;

public interface ITTGiftGivingView extends BaseView {
    void postImageListSuccess(List<RecordingImgeEntity> list, boolean isMore);

    void createSignatureSuccess(String sign);

    void onVideoInfoResult(TXVideoEditConstants.TXVideoInfo videoInfo);

    void onVoiceInfoResult(boolean isSuccess,String filePath);

    void uploadSucceed(int publishId, String videoUrl, String coverUrl, int videoId);

    void uploadFail(int publishId);

    void postTabCountSuccess(GiftGivingTabCountEntity giftGivingTabCountEntity);

    void postTabListSuccess(List<GiftGivingTabListEntity> giftGivingTabListEntities,boolean isMore);

    void giftGivingDelete(boolean isSuccess,int position);

}
