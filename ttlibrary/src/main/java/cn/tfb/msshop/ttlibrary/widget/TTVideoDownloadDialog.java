package cn.tfb.msshop.ttlibrary.widget;

import android.content.Intent;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.netWork.TngouApi;
import cn.tfb.msshop.ttlibrary.net.subscriber.FileDownloadObserver;
import cn.tfb.msshop.ttlibrary.util.AESCryptUtil;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SaveVideoManage;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class TTVideoDownloadDialog extends BaseDialog implements SaveVideoManage.OnSaveVideoListener {

    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");

    private TTVideoInfo info;


    private FrameLayout videoLayout;

    private CircleProgressBar proView;


    private int level = 1;


    public TTVideoDownloadDialog() {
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
        videoLayout = view.findViewById(R.id.video_layout);
        proView = view.findViewById(R.id.pro_view);
        if (info != null) {
            if (!TextUtils.isEmpty(info.getVideoUrl())){
                String desUrl = AESCryptUtil.aesDecryptByBytes(info.getVideoUrl());
                download(desUrl);
                return;
            }
        }
        PromptHelper.showToast(getContext(),"未获取到视频下载地址");
        dismiss();
    }

    public void show(FragmentManager manager,int level, TTVideoInfo info) {
        this.info = info;
        this.level = level;
        super.show(manager, "downloadDialog");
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
                                    return observer.saveFile(responseBody, TTConfig.DOWNLOAD_VIDEO_FOLDER, fileName);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        fileName = File.separator + String.format("JXTT_%s.mp4", sdf.format(new Date(System.currentTimeMillis())));
                        return observer.saveFile(responseBody, TTConfig.DOWNLOAD_VIDEO_FOLDER, fileName);
                    }
                })
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(observer);
    }

    private FileDownloadObserver observer = new FileDownloadObserver<File>() {
        @Override
        public void onDownLoadSuccess(File file) {
            startSave(file.getAbsolutePath());
        }

        @Override
        public void onDownLoadFail(Throwable throwable) {
            throwable.printStackTrace();
            PromptHelper.showToast(getContext(), "保存视频失败");
            dismiss();
        }

        @Override
        public void onProgress(int progress, long total) {
            proView.setProgress(progress/3);
        }
    };

    private void startSave(String path){
        SaveVideoManage.getInstant().init(path,SaveVideoManage.TYPE_DOWNLOAD,level,videoLayout,info.getHometownNum(),info.getCity(),info.getTown(),this);
    }

    @Override
    public void onSaveProgress(int progress) {
        proView.setProgress((int) (33+(progress*0.67)));
    }

    @Override
    public void onSaveSuccess(String path) {
        PromptHelper.showToast(getContext(),"视频已保存到相册");
        getContext().sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(new File(path))));
        dismiss();
    }

    @Override
    public void onSaveFail() {
        PromptHelper.showToast(getContext(),"保存视频失败");
        dismiss();
    }

    @Override
    public void onDestroy() {
        SaveVideoManage.getInstant().clearData();
        super.onDestroy();
    }
}
