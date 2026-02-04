package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.FilterInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.subscriber.FileDownloadObserver;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTPasterManager;
import cn.tfb.msshop.ttlibrary.widget.CircleProgressBar;

/**
 * @author AJY
 * @date 2019/11/4
 * @description 滤镜适配器
 */
public class TTVideoPasterAdapter extends BaseQuickAdapter<TTVideoPasterInfo, BaseViewHolder> {

    private int selectIndex = 0;

    private OnDownloadSuccessListener onDownloadSuccessListener;

    public TTVideoPasterAdapter() {
        super(R.layout.item_video_paster_layout);
    }

    @Override
    protected void convert(BaseViewHolder helper, TTVideoPasterInfo item) {
        Glide.with(mContext).load(item.pasterUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .override(200,200)
                .fitCenter()
                .into((ImageView) helper.getView(R.id.img));
        helper.addOnClickListener(R.id.img)
                .setGone(R.id.pro_view,item.isDownloading);
        if (item.isDownloading){
            ((CircleProgressBar) helper.getView(R.id.pro_view)).setProgress(item.progress);
        }
    }


    public void download(int position){
        if (position >= getData().size()) return;
        TTVideoPasterInfo info = getData().get(position);
        if (info == null) return;
        info.isDownloading = true;
        notifyItemChanged(position);
        NetWorkRequest.downloadFile(info.pasterUrl, TTConfig.getPasterFolder(), new PasterDownloadObserver(this,info,position));
    }

    private void downloadProgress(final int position, final TTVideoPasterInfo info, final int progress){
        MainHandler.runMainThread(new Runnable() {
            @Override
            public void run() {
                if (getData().size()>position && getData().get(position).equals(info)){
                    getData().get(position).progress = progress;
                    notifyItemChanged(position);
                }
            }
        });
    }

    private void downloadSuccess(int position, TTVideoPasterInfo info,String localPath){
        if (getData().size()>position && getData().get(position).equals(info)){
            getData().get(position).isDownloading = false;
            getData().get(position).hasDownload = true;
            getData().get(position).localPath = localPath;
            TTPasterManager.getInstance().saveLocal(getData().get(position));
            notifyItemChanged(position);
            if (onDownloadSuccessListener!=null)
                onDownloadSuccessListener.onDownloadSuccess(getData().get(position));
        }
    }

    private void downloadFail(int position, TTVideoPasterInfo info){
        if (getData().size()>position && getData().get(position).equals(info)){
            getData().get(position).isDownloading = false;
            getData().get(position).hasDownload = false;
            notifyItemChanged(position);
        }
    }

    @Override
    public void setNewData(@Nullable List<TTVideoPasterInfo> data) {
        TTPasterManager.getInstance().getLocalPath(data);
        super.setNewData(data);
    }


    public void setOnDownloadSuccessListener(OnDownloadSuccessListener onDownloadSuccessListener) {
        this.onDownloadSuccessListener = onDownloadSuccessListener;
    }

    private static class PasterDownloadObserver extends FileDownloadObserver<File>{
        private WeakReference<TTVideoPasterAdapter> adapterWeak;
        private WeakReference<TTVideoPasterInfo> infoWeak;
        private int position;

        PasterDownloadObserver(TTVideoPasterAdapter adapter, TTVideoPasterInfo info, int position){
            this.position = position;
            this.adapterWeak = new WeakReference<>(adapter);
            this.infoWeak = new WeakReference<>(info);
        }

        @Override
        public void onDownLoadSuccess(File file) {
            if (adapterWeak !=null && infoWeak!=null && adapterWeak.get()!=null){
                adapterWeak.get().downloadSuccess(position,infoWeak.get(),file.getPath());
            }
        }

        @Override
        public void onDownLoadFail(Throwable throwable) {
            PromptHelper.showToast(TTConfig.getApplication(),"下载贴纸失败");
            if (adapterWeak !=null && infoWeak!=null && adapterWeak.get()!=null){
                adapterWeak.get().downloadFail(position,infoWeak.get());
            }
        }

        @Override
        public void onProgress(int progress, long total) {
            if (adapterWeak !=null && infoWeak!=null && adapterWeak.get()!=null){
                adapterWeak.get().downloadProgress(position,infoWeak.get(),progress);
            }
        }
    }

    public interface OnDownloadSuccessListener{
        void onDownloadSuccess(TTVideoPasterInfo info);
    }

}
