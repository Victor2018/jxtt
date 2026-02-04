package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.os.AsyncTask;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;

import com.mvp.base.presenter.BasePresenterImpl;
import com.tencent.ugc.TXVideoInfoReader;

import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.presenter.ITTSetCoverPresenter;
import cn.tfb.msshop.ttlibrary.view.ITTSetCoverView;

public class TTSetCoverPresenterImpl extends BasePresenterImpl<ITTSetCoverView> implements ITTSetCoverPresenter{


    private boolean isPicList;
    private ArrayList<String> picList;
    private String videoPath;

    private byte[] imgBytes;

    private String selectorImg;


    public TTSetCoverPresenterImpl(ITTSetCoverView view,boolean isPicList,ArrayList<String> list,String videoPath) {
        super(view);
        this.isPicList = isPicList;
        this.picList = list;
        this.videoPath = videoPath;
    }

    @Override
    public void onResume() {

    }

    @Override
    public void init(long startTime, long stopTime) {
        //获取缩略图  图片合成的则显示取所有的，视频则裁剪时间内的。
//        if (isPicList) {
            List<TCVideoEditerWrapper.ThumbnailBitmapInfo> list = new ArrayList<>();
            if (isPicList) {
                list = TCVideoEditerWrapper.getInstance().getThumbnailInfoList(0, 0);
            } else {
                list = TCVideoEditerWrapper.getInstance().getThumbnailInfoList(startTime, stopTime);
            }
            if (getView() != null) getView().smallThumbnailResult(list);
            if (list != null && list.size() > 0) {
                getThumbnail(list.get(0), 0);
            }
//        }else{
//            getImgList(startTime,stopTime);
//        }
    }

    private void getImgList(final long startTime, final long stopTime){
        final long duration = TCVideoEditerWrapper.getInstance().getTXVideoInfo().duration;
        final int count = getCount((int) (duration / 1000));
        TXVideoInfoReader.getInstance().getSampleImages(count, videoPath, new TXVideoInfoReader.OnSampleProgrocess() {
            @Override
            public void sampleProcess(int i, Bitmap bitmap) {
                Log.e("getSmallImg","index:"+i+"/"+count+"  start:"+startTime+" end:"+stopTime);
                long ts = (long) ((duration/(double)count)*i);
                if (startTime<=ts && stopTime>=ts) {
                    if (getView() != null)
                        getView().smallThumbnailResult(new TCVideoEditerWrapper.ThumbnailBitmapInfo(i, bitmap));
                }
            }
        });
    }


    /**
     * 视频缩略图张数
     *
     * @param s
     * @return
     */
    private int getCount(int s) {
        if (s > 30) return 30;
        else return s;
    }


    MyBigImgTask bigTask;

    /**
     * 获取缩略大图
     * @param info  缩略图信息
     * @param index 缩略图列表中的下标
     */
    @Override
    public void getThumbnail(TCVideoEditerWrapper.ThumbnailBitmapInfo info,int index) {
        if (getView() != null)
            getView().startGetBigImg();
        imgBytes = null;
        if (!isPicList && !TextUtils.isEmpty(videoPath)) {
            if (bigTask!=null)
                bigTask.cancel(true);
            bigTask = new MyBigImgTask(videoPath, this);
            bigTask.execute(info.ptsMs);
        }
        else{
            if (index>=0){
                selectorImg = picList.get(index);
                if (getView()!=null)
                    getView().bigThumbnailResult(null,selectorImg,isPicList);
            }else{
                if (getView()!=null)
                    getView().thumbnailError();
            }
        }
    }


    /**
     * 设置封面
     */
    @Override
    public void saveCover() {
        if (isPicList){
            if (getView() == null) return;
            if (TextUtils.isEmpty(selectorImg)){
                getView().saveError("获取封面失败");
            }else{
                clear();
                getView().saveCover(selectorImg);
            }
        }else{
            if (imgBytes == null || imgBytes.length == 0) {
                if (getView() != null) {
                    getView().saveError("获取封面失败");
                }
            } else {
                startSave();
            }
        }
    }

    private void clear(){
        imgBytes = null;
    }

    MySaveAsyncTask task;

    /**
     * 保存封面
     */
    private void startSave() {
            task = new MySaveAsyncTask(this);
            task.execute(imgBytes);
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        TXVideoInfoReader.getInstance().cancel();
    }

    static class MyBigImgTask extends AsyncTask<Long,String,byte[]>{

        private  WeakReference<TTSetCoverPresenterImpl> weak;
        private static final String TAG = "MediaDecoder";
//        private MediaMetadataRetriever retriever = null;
//        private String fileLength;
        private String filePath;

        public MyBigImgTask(String filePath,TTSetCoverPresenterImpl pre) {
            this.weak = new WeakReference<>(pre);
            File file = new File(filePath);
            if(file.exists()){
                this.filePath = filePath;
//                retriever = new MediaMetadataRetriever();
//                retriever.setDataSource(filePath);
//                fileLength = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
//                Log.i(TAG, "fileLength : "+fileLength);
            }
        }

        @Override
        protected void onProgressUpdate(String... values) {
            if(isCancelled()) return;
        }

        @Override
        protected byte[] doInBackground(Long... longs) {
            for (Long aLong : longs) {
//                if (isCancelled()) break;
//                if (TextUtils.isEmpty(filePath)) return new byte[0];
//                long duration = TCVideoEditerWrapper.getInstance().getTXVideoInfo().duration;
//                int count = getCount((int) (duration/1000));
//                double m = (double) duration/count;
//                long ts = (long) (m*aLong);
                LogUtils.e("时间点："+aLong);
              Bitmap bitmap =  TXVideoInfoReader.getInstance().getSampleImage(aLong, filePath);
              if (isCancelled()) break;
              return bitmap2bytes(bitmap);
            }
            return new byte[0];
        }

        /**
         * 视频缩略图张数
         *
         * @param s
         * @return
         */
        private int getCount(int s) {
            if (s > 30) return 30;
            else return s;
        }


        @Override
        protected void onPostExecute(byte[] bytes) {
            if (isCancelled()) return;
            TTSetCoverPresenterImpl pre = weak.get();
            if (pre == null) return;
            pre.imgBytes = bytes;
            if (bytes == null || bytes.length == 0){
                if (pre.getView()!=null)
                pre.getView().thumbnailError();
            }else{
                if (pre.getView()!=null)
                    pre.getView().bigThumbnailResult(bytes,null,false);
            }
        }

        private byte[] bitmap2bytes(Bitmap bitmap) {
            if (bitmap == null) return new byte[0];
            byte[] bytes = new byte[0];
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
                bytes = baos.toByteArray();
                baos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return bytes;
        }

    }



    static class MySaveAsyncTask extends AsyncTask<byte[], String, String> {
        private final WeakReference<TTSetCoverPresenterImpl> weak;

        public MySaveAsyncTask(TTSetCoverPresenterImpl pre) {
            this.weak = new WeakReference<>(pre);
        }

        @Override
        protected String doInBackground(byte[]... bytes) {
            File file = new File(generateCoverPath());
            try {
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(bytes[0]);
                fos.flush();
                fos.close();
                return file.getAbsolutePath();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(String path) {
            super.onPostExecute(path);
            TTSetCoverPresenterImpl pre = weak.get();
            if (pre != null && pre.getView() != null) {
                if (TextUtils.isEmpty(path)){
                    pre.getView().saveError("获取封面失败");
                }else{
                    pre.clear();
                    pre.getView().saveCover(path);
                }
            }
        }

        public String generateCoverPath() {
            String outputPath = TTConfig.SAVE_COVER_FOLDER;
            File outputFolder = new File(outputPath);

            if (!outputFolder.exists()) {
                outputFolder.mkdirs();
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String time = sdf.format(new Date(System.currentTimeMillis()));
            String saveFileName = String.format("TTCover_%s.png", time);
            return outputPath + "/" + saveFileName;
        }
    }

}
