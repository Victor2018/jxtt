package cn.tfb.msshop.ttlibrary.adapter;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.hjq.toast.ToastUtils;
import com.tencent.ugc.TXRecordCommon;
import com.tencent.ugc.TXUGCRecord;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.impl.BGMNewPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTBGMMoreListActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTBGMNewActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTBGMSearchReulstActivity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TCBGMManager;
import cn.tfb.msshop.ttlibrary.util.voice.TTBGMPlayManage;
import cn.tfb.msshop.ttlibrary.widget.SampleProgressButton;

public class BgmAdapter extends BaseQuickAdapter<MusicEntity, BaseViewHolder> implements TCBGMManager.LoadBgmListener, TTBGMPlayManage.BGMPlayCallBack {

    private MusicEntity checkBgm;
    private Handler handler;
    //    private TXUGCRecord mTXCameraRecord;
    private boolean isPlayOver;
    private int musicIndex = -1;
    //    private int bgmListCount = -1;
    private int searchType;
    private BGMNewPresenterImpl bgmNewPresenter;

    /**
     * @param type 构造类型 -1 = 推荐   1 2 3 4 对应TAB 5 推荐查看全部 6 更多查看全部 7 搜索結果頁面
     */
    public BgmAdapter(int type) {
        super(R.layout.tt_item_bgm_view);
        this.searchType = type;
        handler = new Handler(Looper.getMainLooper());
        setOnItemChildClickListener(new OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                MusicEntity info = getData().get(position);
                if (info == null || TextUtils.isEmpty(info.getLocalPath())) return;
                if (mContext instanceof Activity) {
                    Intent intent = new Intent();
                    if (mContext instanceof TTBGMMoreListActivity || mContext instanceof TTBGMSearchReulstActivity) {
                        clear(false);
                        intent.putExtra(TTBGMNewActivity.KEY_MORE_INFO, info);
                        ((Activity) mContext).setResult(TTBGMNewActivity.KEY_BGM_MORE, intent);
                        ((Activity) mContext).finish();
                    } else {
                        clear(true);
                        intent.putExtra("path", info.getLocalPath());
                        intent.putExtra("name", info.getName());
                        intent.putExtra("id", info.getId());
                        intent.putExtra("cover", info.getMusicLogo());
                        intent.putExtra("bean", info);
                        pushUseMusic(info.getId());
                        ((Activity) mContext).setResult(Activity.RESULT_OK, intent);
                        ((Activity) mContext).finish();
                    }
                }
            }
        });
        TCBGMManager.getInstance().addOnLoadBgmListener(this);
        TTBGMPlayManage.instance().addBgmPlayCallBack(this);
    }

    @Override
    public void setNewData(@Nullable List<MusicEntity> data) {
        TCBGMManager.getInstance().getLocalPath(data);
        super.setNewData(data);
    }

    @Override
    public void addData(@NonNull Collection<? extends MusicEntity> newData) {
        TCBGMManager.getInstance().getLocalPath((List<MusicEntity>) newData);
        super.addData(newData);
    }

    public void itemClick(int position) {
        if (checkBgm != null) {
            if (checkBgm.getId() == getData().get(position).getId()) {
                startPlay();
                return;
            }else{
                notifyItemChanged(musicIndex);
            }
        }
        TTBGMPlayManage.instance().stop();
        isPlayOver = false;
        checkBgm = getData().get(position);
        musicIndex = position;
        if (checkBgm.status == MusicEntity.STATE_UNDOWNLOAD) {
            TCBGMManager.getInstance().downloadBgmInfo((checkBgm.getId() + "").trim(), checkBgm.getId(), position, checkBgm.getMusicUrl(), searchType);
        } else if (checkBgm.status == MusicEntity.STATE_DOWNLOADING) {
        } else if (checkBgm.status == MusicEntity.STATE_DOWNLOADED || checkBgm.status == MusicEntity.STATE_PLAY) {
            startPlay();
        }
    }

    private void setIvIcon(int position, int[] resoures, TextView tvN1umber) {
        if (position == 0) {
            tvN1umber.setText("");
            tvN1umber.setBackgroundResource(resoures[0]);
        } else if (position == 1) {
            tvN1umber.setText("");
            tvN1umber.setBackgroundResource(resoures[1]);
        } else if (position == 2) {
            tvN1umber.setText("");
            tvN1umber.setBackgroundResource(resoures[2]);
        } else {
            tvN1umber.setText(String.valueOf(position + 1));
            tvN1umber.setBackgroundResource(0);
        }
    }

    @Override
    protected void convert(final BaseViewHolder helper, final MusicEntity item) {
        helper.setText(R.id.bgm_name, item.getName())
                .setText(R.id.bgm_singer, item.getWriter());
        GlideUtils.loadRound2(mContext, item.getMusicLogo(), R.color.color_f7f7f7, R.color.color_f7f7f7, 4, (ImageView) helper.getView(R.id.bgm_cover));
        SampleProgressButton button = helper.getView(R.id.bgm_check);
        TextView tvNumber = helper.getView(R.id.tv_searchBgmHot);
        RelativeLayout rlTvNumber = helper.getView(R.id.rl_tv_searchBgmHot);
        ImageView ivCollect = helper.getView(R.id.iv_searchBgmCollect);
        switch (searchType) {
            case 4://收藏
                rlTvNumber.setVisibility(View.GONE);
                break;
            case 1://熱歌
                rlTvNumber.setVisibility(View.VISIBLE);
                int[] hotIconArray = new int[]{R.mipmap.icon_search_bgm_hot_one, R.mipmap.icon_search_bgm_hot_two, R.mipmap.icon_search_bgm_hot_three};
                setIvIcon(helper.getAdapterPosition(), hotIconArray, tvNumber);
                break;
            case 2://飆升榜
                rlTvNumber.setVisibility(View.VISIBLE);
                int[] soaringIconArray = new int[]{R.mipmap.icon_search_bgm_up_one, R.mipmap.icon_search_bgm_up_two, R.mipmap.icon_search_bgm_up_three};
                setIvIcon(helper.getAdapterPosition(), soaringIconArray, tvNumber);
                break;
            case 3://最新榜
                rlTvNumber.setVisibility(View.VISIBLE);
                int[] newIconArray = new int[]{R.mipmap.icon_search_bgm_new_one, R.mipmap.icon_search_bgm_new_two, R.mipmap.icon_search_bgm_new_three};
                setIvIcon(helper.getAdapterPosition(), newIconArray, tvNumber);
                break;
            default:
                rlTvNumber.setVisibility(View.GONE);
                break;
        }
        if (TextUtils.isEmpty(item.collectId)) {
            ivCollect.setImageResource(R.mipmap.tt_icon_bgm_collect_cancel);
        } else {
            ivCollect.setImageResource(R.mipmap.tt_icon_bgm_collect);
        }
        ivCollect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bgmNewPresenter == null) return;
                bgmNewPresenter.getSearchFavorites(item.collectId == null ? 0 : Integer.valueOf(item.collectId), item.getId(),
                        TextUtils.isEmpty(item.collectId) ? "add" : "delete", helper.getAdapterPosition(), searchType);
            }
        });
        if (item.status == MusicEntity.STATE_UNDOWNLOAD || item.status == MusicEntity.STATE_PLAY) {
            tvNumber.setVisibility(View.VISIBLE);
            button.setText("");
            button.setVisibility(View.GONE);
            button.setState(SampleProgressButton.STATE_NORMAL);
            button.setEnabled(false);
        } else if (item.status == MusicEntity.STATE_DOWNLOADED) {
            boolean isShow = false;
            if (checkBgm != null && checkBgm.getId() == item.getId()) {
//                tvNumber.setVisibility(View.GONE);
                isShow = true;
            }
            tvNumber.setVisibility(isShow ? View.GONE : View.VISIBLE);
            button.setVisibility(isShow ? View.VISIBLE : View.GONE);
            button.setState(SampleProgressButton.STATE_NORMAL);
            button.setText("使用");
            button.setEnabled(true);
        } else if (item.status == MusicEntity.STATE_DOWNLOADING) {
            tvNumber.setVisibility(View.GONE);
            button.setVisibility(View.VISIBLE);
            button.setText("下载中");
            button.setState(SampleProgressButton.STATE_PROGRESS);
            button.setProgress(item.getProgress());
            button.setEnabled(false);
        }
        helper.addOnClickListener(R.id.bgm_check);
        helper.getView(R.id.bgm_play_state).setSelected(item.isPlaying());
    }

    @Override
    public void onBgmDownloadSuccess(final int position, final String filePath, int type) {
        if (handler == null || type != searchType) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (getData().isEmpty()) {
                    return;
                }
                if (position>=getData().size()) return;
                getData().get(position).status = MusicEntity.STATE_DOWNLOADED;
                getData().get(position).setLocalPath(filePath);
                notifyItemChanged(position);

                if (checkBgm == null) return;
                if (checkBgm.getId() == getData().get(position).getId()) {
                    startPlay();
                }
            }
        });
    }

    @Override
    public void onDownloadFail(final int position, final String errorMsg, int type) {
        if (handler == null || type != searchType) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (getData().isEmpty()) {
                    return;
                }
                if (position>=getData().size()) return;
                getData().get(position).status = MusicEntity.STATE_UNDOWNLOAD;
                getData().get(position).setProgress(0);
                notifyItemChanged(position);
                LogUtils.e("下载失败：" + errorMsg);
                ToastUtils.show("下载失败");
            }
        });
    }

    @Override
    public void onDownloadProgress(final int position, final int progress, int type) {
        if (handler == null || type != searchType) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (getData().isEmpty()) {
                    return;
                }
                if (position>= getData().size()) return;
                getData().get(position).status = MusicEntity.STATE_DOWNLOADING;
                getData().get(position).setProgress(progress);
                notifyItemChanged(position);
            }
        });
    }


    private void startPlay() {
        TTBGMPlayManage.instance().play(this,checkBgm);
    }

    public void pauseBgm(){
        TTBGMPlayManage.instance().pauseBgm(this);
    }

    public void stopBgm(){
        TTBGMPlayManage.instance().stop(this);
    }

    private void pushUseMusic(int id) {
        Map params = new HashMap();
        params.put("musicId", id);
        NetWorkRequest.useMusic(mContext, params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                LogUtils.e("使用音乐上传成功");
            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }

    public boolean isPlay() {
        return musicIndex >= 0  && musicIndex<getData().size() && getData().get(musicIndex).isPlaying();
    }

    public void pauseStatus() {
        isPlayOver = true;
        if (musicIndex >= 0) {
            getData().get(musicIndex).setPlaying(false);
            getData().get(musicIndex).status = MusicEntity.STATE_PLAY;
            notifyItemChanged(musicIndex);
        }
    }

    public void clear(boolean isRemoveAll) {
        TTBGMPlayManage.instance().removeBgmPlayCallBack(this);
        TTBGMPlayManage.instance().stop(this);
        if (isRemoveAll) {
            TCBGMManager.getInstance().removeListener();
        } else {
            TCBGMManager.getInstance().removeListener(this);
        }
    }

    public BGMNewPresenterImpl getBgmNewPresenter() {
        return bgmNewPresenter;
    }

    public void setBgmNewPresenter(BGMNewPresenterImpl bgmNewPresenter) {
        this.bgmNewPresenter = bgmNewPresenter;
    }

    @Override
    public void playPause(int hashcode, MusicEntity entity) {
        if (hashcode != hashCode()) return;
        LogUtils.e("BGM播放暂停");
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == entity.getId()) {
                getData().get(i).setPlaying(false);
                notifyItemChanged(i);
                break;
            }
        }

    }

    @Override
    public void playStart(int hashcode, MusicEntity entity) {
        if (hashcode != hashCode()) return;
        LogUtils.e("开始播放BGM");
        isPlayOver = false;
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == entity.getId()) {
                getData().get(i).setPlaying(true);
                musicIndex = i;
                checkBgm = getData().get(i);
                notifyItemChanged(i);
                getData().get(i).status = MusicEntity.STATE_DOWNLOADED;
                break;
            }
        }
    }

    @Override
    public void playFinish(int hashcode, MusicEntity entity,boolean clear) {
        if (hashcode != hashCode()) return;
        LogUtils.e("BGM播放完成");
        isPlayOver = true;
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == entity.getId()) {
                getData().get(i).setPlaying(false);
                if (clear && entity.getId() == checkBgm.getId()){
                    musicIndex = -1;
                    checkBgm = null;
                }
                notifyItemChanged(i);
                break;
            }
        }
    }

    @Override
    public void playError(int hashcode, MusicEntity entity) {
        if (hashcode != hashCode()) return;
        LogUtils.e("BGM播放错误");
        PromptHelper.showToast(mContext,"播放失败");
        isPlayOver = true;
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == entity.getId()) {
                getData().get(i).setPlaying(false);
                musicIndex = -1;
                checkBgm = null;
                notifyItemChanged(i);
                break;
            }
        }
    }
}
