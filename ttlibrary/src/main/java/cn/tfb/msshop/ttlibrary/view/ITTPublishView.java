package cn.tfb.msshop.ttlibrary.view;

import android.widget.FrameLayout;

import com.mvp.base.ui.BaseView;
import com.tencent.ugc.TXVideoEditConstants;

import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public interface ITTPublishView extends BaseView {

    void checkBlacklistSuccess(TTUserAccount entity);
    void checkBlackListError();
    void createSignatureSuccess(String sign);
    void createSignatureError();

    void checkForbidWord(boolean bool);

    void onVideoInfoResult(TXVideoEditConstants.TXVideoInfo videoInfo);
    void saveSuccess(String path);
    void saveError(String msg);

    void startSave();

    FrameLayout getVideoView();

    void addTopicView(Integer i);

    void addTopicError();

    void checkProductPermissionSuccess(TTTakeGoodEntity entity);
}

