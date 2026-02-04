package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.AdvInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VoiceInfo;

/**
 * @author AJY
 * @date 2019/6/12
 * @description
 */
public interface ITTMainFragmentView extends BaseView {

    void getVideoListSuccess(List<TTVideoInfo> list, int pageNo, boolean isMore);

    void getVideoListFail(String msg, boolean isMore);

    void getVideoDetailSuccess(int position, TTVideoInfo info);

    void getVideoDetailFail(int position);

    void getAdvSuccess(AdvInfo info, int position);

    void setLikeSuccess(int position);

    void setLikeFail(int position);

    void delVideoSuccess(int id);

    void attentionSuccess(int id);

    void addVoiceCommentSuccess(int position,VoiceInfo info);

    void getVoiceListSuccess(List<VoiceInfo> list,int position);

    void getVoiceListFail(String msg,int position);

}
