package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.AdvInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.VoiceInfo;

public interface ITTPlayVideoView extends BaseView {

    void setLikeSuccess(int position);

    void setLikeFail(int position);

    void getVideoDetailSuccess(int position, TTVideoInfo info);

    void getVideoDetailFail(int position);

    void onLoadMoreVideoSuccess(List<TTVideoInfo> list, int type);

    void onLoadHotVideoPlayListSuccess(List<TTVideoInfo> list,int pageNo, int type);

    void onloadLeaderboardSuccess(List<VideoInfo> list, int type);

    void onLoadMoreVideoFail(int type);

    void onLoadLeaderboardFail(int type);

    void delVideoSuccess(int id);

    String getLon();

    String getLat();

    void startSave();
    void saveSuccess(String videoPath);
    void saveError(String msg);

    void attentionSuccess(int id);

    void getAdvSuccess(AdvInfo info,int position);


    String getFirstVideoTime();

    TTVideoInfo getFirstVideo();

    TTVideoInfo getEndVideo();

    void addVoiceCommentSuccess(int position,VoiceInfo info);

    void getVoiceListSuccess(List<VoiceInfo> list,int position);

    void getVoiceListFail(String msg,int position);
}
