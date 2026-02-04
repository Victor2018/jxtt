package cn.tfb.msshop.ttlibrary.widget;

import android.content.Intent;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.v4.app.FragmentManager;
import android.view.View;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.netWork.TngouApi;
import cn.tfb.msshop.ttlibrary.net.subscriber.FileDownloadObserver;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * @author XiangBill
 * @date 2019-5-10
 * @description 下载视频公用的弹框
 * @params
 */

public class DownLoadVideoDialog extends BaseDialog {

    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");

    private String videoUrl;
    private String noWaterMarkPath;
    private CircleProgressBar proView;
    private CompositeDisposable disposable;

    public DownLoadVideoDialog() {
        super(R.style.DownloadDialog);
    }

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_download_video_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_ALL;
    }

    @Override
    protected void initSet(View view) {
        setCancelable(false);
        setStyle();
        proView = view.findViewById(R.id.pro_view);
        if (disposable == null) {
            disposable = new CompositeDisposable();
        }
        if (videoUrl != null) {
            download(videoUrl);
        }
    }

    public void show(FragmentManager manager,String videoUrl) {
        this.videoUrl = videoUrl;
        super.show(manager, "watermarkDownloadDialog");
    }

    public void download(final String url) {
        Retrofit retrofit = new Retrofit.Builder()
                .client(new OkHttpClient())
                .baseUrl("http://192.168.11.134:8080/dg-mall-news/")
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        retrofit
                .create(TngouApi.class)
                .downloadFile(url)
                .subscribeOn(Schedulers.io())//subscribeOn和ObserOn必须在io线程，如果在主线程会出错
                .observeOn(Schedulers.io())
                .observeOn(Schedulers.computation())//需要
                .map(new Function<ResponseBody, File>() {
                    @Override
                    public File apply(@NonNull ResponseBody responseBody) throws Exception {
                        String fileName;
                        try {
                            String[] ss = url.split("/");
                            if (ss.length > 0) {
                                String s = ss[ss.length - 1];
                                String[] b = s.split(".");
                                if (b.length > 1) {
                                    String end = b[b.length - 1];
                                    fileName = String.format("JXTT_%s.%s", sdf.format(new Date(System.currentTimeMillis())), end);
                                    noWaterMarkPath = TTConfig.DOWNLOAD_VIDEO_FOLDER + File.separator + fileName;
                                    return observer.saveFile(responseBody, TTConfig.DOWNLOAD_VIDEO_FOLDER, fileName);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        fileName = File.separator + String.format("JXTT_%s.mp4", sdf.format(new Date(System.currentTimeMillis())));
                        noWaterMarkPath = TTConfig.DOWNLOAD_VIDEO_FOLDER + File.separator + fileName;
                        return observer.saveFile(responseBody, TTConfig.DOWNLOAD_VIDEO_FOLDER, fileName);
                    }
                })
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(observer);
    }

    private FileDownloadObserver observer = new FileDownloadObserver<File>() {
        @Override
        public void onDownLoadSuccess(File file) {
            dismiss();
            if (getView() == null) return;
            PromptHelper.showToast(getView().getContext(),"下载成功");
            getContext().sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)));
            if(listener!=null) listener.onDownloadSuccess(file);
        }

        @Override
        public void onDownLoadFail(Throwable throwable) {
            throwable.printStackTrace();
            if (getView() == null) return;
            PromptHelper.showToast(getView().getContext(), "下载失败");
            dismiss();
        }

        @Override
        public void onProgress(int progress, long total) {
//            LogUtils.e("下载进度:"+progress+"  总大小:"+total);
            proView.setProgress(progress / 3);
        }
    };

    @Override
    public void dismiss() {
        super.dismiss();
    }


    @Override
    public void onDestroy() {
        disposable.dispose();
        super.onDestroy();
    }
    private OnDownLoadSuccessCallBack listener;

    public void setDownLoadSuccessListener(OnDownLoadSuccessCallBack successCallBack) {
        this.listener = successCallBack;
    }

    public interface OnDownLoadSuccessCallBack {
        void onDownloadSuccess(File file);
    }
}