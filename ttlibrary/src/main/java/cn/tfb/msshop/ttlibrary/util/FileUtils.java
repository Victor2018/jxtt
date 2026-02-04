package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.text.TextUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import cn.tfb.msshop.ttlibrary.TTConfig;

public class FileUtils {

    public static void del(String path){
        if (TextUtils.isEmpty(path)) return;
        File file = new File(path);
        if (file.exists()){
            if (file.isFile()){
                file.delete();
            }else{
                for (File file1 : file.listFiles()) {
                    del(file1);
                }
            }
        }
    }

    public static void del(File file){
        if (file == null) return;
        if (file.exists()){
            if (file.isFile()){
                file.delete();
            }else{
                for (File file1 : file.listFiles()) {
                    del(file1);
                }
            }
        }
    }

    /**
     * 复制Assets文件到指定文件内
     * @param file
     * @param assetsFilePath
     * @return
     */
    public static boolean copyFile(File file, String assetsFilePath) {
        try {
            String fileNames[] = TTConfig.getApplication().getAssets().list(assetsFilePath);// 获取assets目录下的所有文件及目录名
            if (fileNames.length > 0) {// 如果是目录
                if (!file.exists())
                    file.mkdirs();// 如果文件夹不存在，则递归

                for (String fileName : fileNames) {
                    copyFile(new File(file.getAbsolutePath() + "/" + fileName), assetsFilePath + "/" + fileName);
                }
            } else {// 如果是文件
                if (!file.getParentFile().exists()) file.getParentFile().mkdirs();
                InputStream is = TTConfig.getApplication().getAssets().open(assetsFilePath);
                FileOutputStream fos = new FileOutputStream(file);
                byte[] buffer = new byte[1024];
                int byteCount = 0;
                while ((byteCount = is.read(buffer)) != -1) {// 循环从输入流读取
                    // buffer字节
                    fos.write(buffer, 0, byteCount);// 将读取的输入流写入到输出流
                }
                fos.flush();// 刷新缓冲区
                is.close();
                fos.close();
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }



    /**
     * 复制asset文件到指定目录
     * @param oldPath  asset下的路径
     * @param newPath  SD卡下保存路径
     */
    public static void CopyAssets(Context context, String oldPath, String newPath) {
        try {
            File file = new File(newPath);
            boolean mkdirs = file.mkdirs();// 如果文件夹不存在，则递归
            String fileNames[] = context.getAssets().list(oldPath);// 获取assets目录下的所有文件及目录名
            if (fileNames.length > 0) {// 如果是目录
                for (String fileName : fileNames) {
                    CopyAssets(context, oldPath + "/" + fileName, newPath + "/" + fileName);
                }
            } else {// 如果是文件
                InputStream is = context.getAssets().open(oldPath);
                FileOutputStream fos = new FileOutputStream(new File(newPath));
                byte[] buffer = new byte[1024];
                int byteCount = 0;
                while ((byteCount = is.read(buffer)) != -1) {// 循环从输入流读取
                    // buffer字节
                    fos.write(buffer, 0, byteCount);// 将读取的输入流写入到输出流
                }
                fos.flush();// 刷新缓冲区
                is.close();
                fos.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getFileMD5(File file) {
        if (!file.isFile()) {
            return null;
        }
        MessageDigest digest = null;
        FileInputStream in = null;
        byte buffer[] = new byte[1024];
        int len;
        try {
            digest = MessageDigest.getInstance("MD5");
            in = new FileInputStream(file);
            while ((len = in.read(buffer, 0, 1024)) != -1) {
                digest.update(buffer, 0, len);
            }
            in.close();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return bytesToHexString(digest.digest());
    }

    public static String getAsstesFileMD5(Context context,String path){
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte buffer[] = new byte[1024];
            InputStream is = context.getAssets().open(path);
            int len;
            while ((len = is.read(buffer, 0, 1024)) != -1) {
                digest.update(buffer, 0, len);
            }
            is.close();
            return  bytesToHexString(digest.digest());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static boolean compareFolderAndAssetsFolder(Context context,String sdFolderPath,String assetsFolderPath){
        File file = new File(sdFolderPath);
        try {
            String[] assetsFiles = context.getAssets().list(assetsFolderPath);
            if (assetsFiles == null )return false;
            if (!file.exists() || !file.isDirectory()) return false;
            String[] childFiles = file.list();
            if (childFiles.length!=assetsFiles.length) return false;
            for (int i = 0; i < childFiles.length; i++) {
                String a = getFileMD5(new File(childFiles[i]));
                String b = getAsstesFileMD5(context,assetsFolderPath+File.separator+assetsFiles[i]);
                if (TextUtils.isEmpty(a)) return  false;
                if (!childFiles[i].equals(assetsFiles[i]) || !a.equals(b)){
                    return false;
                }
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }



    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (int i = 0; i < src.length; i++) {
            int v = src[i] & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }


}
