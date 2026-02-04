package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.database.Cursor;
import android.os.AsyncTask;
import android.provider.MediaStore;
import android.util.Log;

import com.mvp.base.presenter.BasePresenterImpl;

import org.greenrobot.eventbus.Subscribe;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTChooseFile;
import cn.tfb.msshop.ttlibrary.presenter.IChoosePresenter;
import cn.tfb.msshop.ttlibrary.view.IChooseView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

public class ChooseFilePresenterImpl extends BasePresenterImpl<IChooseView> implements IChoosePresenter {
    public static final int TYPE_CHOOSE_PIC = 1;
    public static final int TYPE_CHOOSE_VIDEO = 2;

    private int type;

    private CompositeDisposable disposables;

    public ChooseFilePresenterImpl(IChooseView view,int type) {
        super(view);
        this.type = type;
    }

    @Override
    public void onResume() {

    }

    @SuppressLint("CheckResult")
    @Override
    public void getFileList() {
        disposables = new CompositeDisposable();
        Observable<List<TTChooseFile>> observable = Observable.just(type)
                .map(new Function<Integer, List<TTChooseFile>>() {
                    @Override
                    public List<TTChooseFile> apply(Integer integer) throws Exception {
                        if (integer == TYPE_CHOOSE_PIC){
                            return getAllPictrue();
                        }else {
                            return getAllVideo();
                        }
                    }
                });

        Consumer<List<TTChooseFile>> consumer = new Consumer<List<TTChooseFile>>() {
            @Override
            public void accept(List<TTChooseFile> ttChooseFiles) throws Exception {
                if (getView()!=null)
                    getView().onFileResult(ttChooseFiles);
            }
        };


        Disposable subscribe = observable.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(consumer);

        disposables.add(subscribe);
    }


    public  ArrayList<TTChooseFile> getAllVideo() {
        ArrayList<TTChooseFile> videos = new ArrayList<TTChooseFile>();
        String[] mediaColumns = new String[]{
                MediaStore.Video.VideoColumns._ID,
                MediaStore.Video.VideoColumns.DATA,
                MediaStore.Video.VideoColumns.DISPLAY_NAME,
                MediaStore.Video.VideoColumns.DURATION,
                MediaStore.Video.VideoColumns.DATE_ADDED
        };
        ContentResolver contentResolver = TTConfig.getApplication().getContentResolver();
        Cursor cursor = contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                mediaColumns, null, null, null);

        if (cursor == null) return videos;

        if (cursor.moveToFirst()) {
            do {
                String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA));
                File file = new File(path);
                if (!file.exists()) continue;
                boolean canRead = file.canRead();
                long length = file.length();
                if (!canRead || length == 0) {
                    continue;
                }
                String name = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME));

                long duration = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION));
//                   long timeIndex = cursor.getLong(cursor
//                           .getColumnIndex(MediaStore.MediaColumns.DATE_ADDED));
                long timeIndex = file.lastModified();
                if (duration < 3050) {
                    continue;
                }


                TTChooseFile fileItem = new TTChooseFile(path,name,duration,timeIndex);

                if (fileItem.fileName != null && fileItem.fileName.endsWith(".mp4")) {
                    videos.add(fileItem);
                }
                Log.d("VideoList", "fileItem = " + fileItem.toString());
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        sortList(videos);
        return videos;
    }

    public ArrayList<TTChooseFile> getAllPictrue() {
        ArrayList<TTChooseFile> pictureList = new ArrayList<TTChooseFile>();
        String[] mediaColumns = new String[]{
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATA,
                MediaStore.Images.Media.DESCRIPTION,
                MediaStore.Images.Media.DATE_ADDED
        };
        ContentResolver contentResolver = TTConfig.getApplication().getContentResolver();

        Cursor cursor = contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, mediaColumns, null, null, null);
        while (cursor.moveToNext()){
            String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA));
            File file = new File(path);
            if (!file.exists()) continue;
            boolean canRead = file.canRead();
            long length = file.length();
            if (!canRead || length == 0) {
                continue;
            }
//               long timeIndex = cursor.getLong(cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED));
            long timeIndex = file.lastModified();
            TTChooseFile fileItem = new TTChooseFile(path,cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)),TTChooseFile.FILE_TYPE_PICTURE,timeIndex);
            pictureList.add(fileItem);
        }
        if (cursor != null) {
            cursor.close();
        }
        sortList(pictureList);
        return pictureList;
    }

    private void sortList(List<TTChooseFile> list){
        Collections.sort(list, new Comparator<TTChooseFile>() {
            @Override
            public int compare(TTChooseFile o1, TTChooseFile o2) {
                if (o1.time>o2.time)
                    return -1;
                else if (o1.time == o2.time)
                    return 0;
                else return 1;
            }
        });
    }

    @Override
    public void onDestroy() {
        if (disposables!=null)
        disposables.dispose();
        super.onDestroy();
    }
}
