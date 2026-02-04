package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;
import com.tencent.ugc.TXVideoEditConstants;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;

public interface ITTMyMsgView extends BaseView {

    void modifyUserNickname();

    void modifyUserHead(String headUrl);

    void getVideoGoodsData(VideoGoodsInfo videoGoodsInfo);

    void checkBlackList();

    void getVideoGoodsDataApply();

    void upLoadCancel();
}
