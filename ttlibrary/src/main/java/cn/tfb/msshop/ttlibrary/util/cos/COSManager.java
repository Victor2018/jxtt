package cn.tfb.msshop.ttlibrary.util.cos;

import android.text.TextUtils;
import android.util.Log;

import com.tencent.cos.xml.CosXmlService;
import com.tencent.cos.xml.CosXmlServiceConfig;
import com.tencent.cos.xml.exception.CosXmlClientException;
import com.tencent.cos.xml.exception.CosXmlServiceException;
import com.tencent.cos.xml.listener.CosXmlProgressListener;
import com.tencent.cos.xml.listener.CosXmlResultListener;
import com.tencent.cos.xml.model.CosXmlRequest;
import com.tencent.cos.xml.model.CosXmlResult;
import com.tencent.cos.xml.model.service.GetServiceRequest;
import com.tencent.cos.xml.model.service.GetServiceResult;
import com.tencent.cos.xml.transfer.COSXMLTask;
import com.tencent.cos.xml.transfer.COSXMLUploadTask;
import com.tencent.cos.xml.transfer.TransferConfig;
import com.tencent.cos.xml.transfer.TransferManager;
import com.tencent.cos.xml.transfer.TransferState;
import com.tencent.cos.xml.transfer.TransferStateListener;
import com.tencent.cos.xml.utils.StringUtils;
import com.tencent.qcloud.core.auth.QCloudCredentialProvider;
import com.tencent.qcloud.core.auth.ShortTimeCredentialProvider;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.StringJoiner;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.FileUtils;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceManager;

/**
 * @author AJY
 * @date 2019/5/8
 * @description
 */
public class COSManager {

    private static final String SECRET_ID = "AKIDeFH6lHczUuFZ4KnD50lMPHjbu31pnYWW";
    private static final String SECRET_KEY = "lv1wuNsDMSSIJOqmXLIAsHch8BC6750r";
    private static final String APP_ID = "1258058953";
    private static final String BUCKET_IMG = "jxtt-pic-1258058953";
    private static final String BUCKET = "diangoucomment-1258058953";
    private static final String REGION = "ap-guangzhou";
    private static COSManager instance;
    private CosXmlService cosXmlService;
    private TransferManager transferManager;

    private List<CosTaskEntity> taskList = new ArrayList<>();

    public enum Type {
        VOICE("WishDate"), IMAGE("image"), OTHER("other");

        private String name;

        Type(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }


    public static final int TYPE_VOICE = 0x01;
    public static final int TYPE_IMAGE = 0x02;

    private COSManager() {
        init();
    }

    /**
     * 获取单例
     *
     * @return
     */
    public static COSManager getInstance() {
        if (instance == null) {
            synchronized (VoiceManager.class) {
                if (instance == null) {
                    instance = new COSManager();
                }
            }
        }
        return instance;
    }


    private void init() {
        CosXmlServiceConfig cosXmlServiceConfig = new CosXmlServiceConfig.Builder()
                .setRegion(REGION)
                .setDebuggable(true)
                .builder();

//        URL url = null;
//
//        try {
//            url = new URL(signUrl);
//        } catch (MalformedURLException e) {
//            e.printStackTrace();
//        }

        /**
         * 初始化 {@link QCloudCredentialProvider} 对象，来给 SDK 提供临时密钥。暂无，先使用密钥授权。
         */
//        QCloudCredentialProvider credentialProvider = new SessionCredentialProvider(new HttpRequest.Builder<String>()
//                .url(url)
//                /**
//                 * 注意这里的 HTTP method 为 GET，请根据您自己密钥服务的发布方式进行修改
//                 */
//                .method("GET")
//                .build());
        /**
         * 密钥授权方法
         */
        QCloudCredentialProvider credentialProvider = new ShortTimeCredentialProvider(SECRET_ID, SECRET_KEY, 300);
        //初始化
        cosXmlService = new CosXmlService(TTConfig.getApplication(), cosXmlServiceConfig, credentialProvider);
        //初始化上传下载配置
        TransferConfig transferConfig = new TransferConfig.Builder().build();
        transferManager = new TransferManager(cosXmlService, transferConfig);
    }

    /**
     * 上传文件至腾讯云服务器 当上传成功后类型为Voice时删除源文件
     *
     * @param type     上传类型{@link Type}
     * @param filePath 本地文件地址
     * @param listener 上传回调
     */
    public void upload(Type type, String filePath, COSUploadListener listener) {
        upload(type, filePath, type == Type.VOICE, listener);
    }

    /**
     * 上传文件至腾讯云服务器
     *
     * @param type     上传类型{@link Type}
     * @param filePath 本地文件地址
     * @param listener 上传回调
     * @param delFile  是否删除源文件
     */
    public void upload(Object object,Type type, String filePath, boolean delFile, COSUploadListener listener) {
        String cosPath;
        String bucket = BUCKET;
        if (type == Type.IMAGE){
            cosPath = getFileNameByPath(filePath);
            bucket = BUCKET_IMG;
        }else {
            cosPath = type.getName() + File.separator + getFileNameByPath(filePath);
        }
        upload(object,bucket,cosPath, filePath, delFile, listener);
    }


    /**
     * 上传文件至腾讯云服务器 当上传成功后类型为Voice时删除源文件
     *
     * @param type     上传类型{@link Type}
     * @param filePath 本地文件地址
     * @param listener 上传回调
     */
    public void upload(Object object,Type type, String filePath, COSUploadListener listener) {
        upload(object,type, filePath, type == Type.VOICE, listener);
    }

    /**
     * 上传文件至腾讯云服务器
     *
     * @param type     上传类型{@link Type}
     * @param filePath 本地文件地址
     * @param listener 上传回调
     * @param delFile  是否删除源文件
     */
    public void upload(Type type, String filePath, boolean delFile, COSUploadListener listener) {
        String cosPath;
        String bucket = BUCKET;
        if (type == Type.IMAGE){
            cosPath = getFileNameByPath(filePath);
            bucket = BUCKET_IMG;
        }else {
            cosPath = type.getName() + File.separator + getFileNameByPath(filePath);
        }
        upload(null,bucket,cosPath, filePath, delFile, listener);
    }





    /**
     * 上传文件至腾讯COS
     *
     * @param fileName 上传文件名（cos上保存文件名）
     * @param filePath 文件本地地址
     * @param listener 上传回调
     */
    private void upload(Object object,String bucket,String fileName, final String filePath, final boolean delFile, final COSUploadListener listener) {
// 开始上传，并返回生成的 COSXMLUploadTask
        final COSXMLUploadTask cosxmlUploadTask = transferManager.upload(bucket, fileName,
                filePath, null);

        if (cosxmlUploadTask == null){
            if (listener != null)
                listener.onUploadResult(false, "上传失败", null);
            return;
        }

//设置上传进度回调
        cosxmlUploadTask.setCosXmlProgressListener(new CosXmlProgressListener() {
            @Override
            public void onProgress(long complete, long target) {
                float progress = 1.0f * complete / target * 100;
//                Log.e("upload", String.format("progress = %d%%", (int) progress));
                if (listener != null)
                    listener.onProgress((int) progress);
            }
        });
//设置返回结果回调
        cosxmlUploadTask.setCosXmlResultListener(new CosXmlResultListener() {
            @Override
            public void onSuccess(CosXmlRequest request, CosXmlResult result) {
                COSXMLUploadTask.COSXMLUploadTaskResult cOSXMLUploadTaskResult = (COSXMLUploadTask.COSXMLUploadTaskResult) result;
                Log.e("upload", "Success: " + cOSXMLUploadTaskResult.printResult());
                if (delFile) {
                    FileUtils.del(filePath);
                }
                if (listener != null)
                    listener.onUploadResult(true, "上传成功", cOSXMLUploadTaskResult.accessUrl);
                removeTask(cosxmlUploadTask);
            }

            @Override
            public void onFail(CosXmlRequest request, CosXmlClientException exception, CosXmlServiceException serviceException) {
                Log.e("upload", "Failed: " + (exception == null ? serviceException.getMessage() : exception.toString()));
                if (listener != null)
                    listener.onUploadResult(false, "上传失败", null);
                removeTask(cosxmlUploadTask);
            }
        });
//设置任务状态回调, 可以查看任务过程
        cosxmlUploadTask.setTransferStateListener(new TransferStateListener() {
            @Override
            public void onStateChanged(TransferState state) {
                Log.e("upload", "Upload Task state:" + state.name());
            }
        });
        if (object!=null){
            CosTaskEntity entity = new CosTaskEntity();
            entity.className = object.getClass().getName();
            entity.hashCode = object.hashCode();
            entity.task = cosxmlUploadTask;
            taskList.add(entity);
        }
    }

    /**
     * 获取文件路径获取文件名称
     *
     * @param path
     * @return
     */
    private String getFileNameByPath(String path) {
        String fileName = "";
        if (!TextUtils.isEmpty(path)) {
            File file = new File(path);
            fileName = file.getName();
            String[] s = fileName.split("\\.");
            if (s.length > 1) {
                s[s.length - 2] = s[s.length - 2] + TTConfig.getUserId();
            }
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < s.length; i++) {
                if (s.length>1 && i == s.length-1){
                    builder.append(".");
                }
                builder.append(s[i]);
            }
            fileName = builder.toString().trim();
        }
        return fileName;
    }



    public void removeTask(COSXMLTask... tasks){
        for (COSXMLTask task : tasks) {
            for (CosTaskEntity entity : taskList) {
                if (entity.task.equals(task)){
                    taskList.remove(task);
                    break;
                }
            }
        }
    }

    public void removeAll(){
        taskList.clear();
    }

    /**
     * 取消请求
     * @param obj
     */
    public void cancel(Object obj){
        Iterator<CosTaskEntity> its = taskList.iterator();
        while (its.hasNext()){
            CosTaskEntity entity = its.next();
            if (entity.className.equals(obj.getClass().getName()) && (entity.hashCode == obj.hashCode())){
                entity.task.cancel();
                its.remove();
            }
        }
    }

    public void cancelAll(){
        Iterator<CosTaskEntity> its = taskList.iterator();
        while (its.hasNext()){
            CosTaskEntity entity = its.next();
            entity.task.cancel();
            its.remove();
        }
    }


    public interface COSUploadListener {
        /**
         * 上传进度
         *
         * @param progress
         */
        void onProgress(int progress);

        /**
         * 上传结果
         *
         * @param isSuccess 是否成功
         * @param msg       msg
         * @param filePath  上传成功后文件地址
         */
        void onUploadResult(boolean isSuccess, String msg, String filePath);
    }

    //COS操作对象
    class CosTaskEntity{
        public String className;
        public int hashCode;
        public COSXMLTask task;
    }
}
