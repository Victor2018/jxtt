package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.content.ContentResolver;
import android.database.Cursor;
import android.provider.MediaStore;

import com.victor.okhttp.library.annotation.HttpParms;
import com.victor.okhttp.library.data.Request;
import com.victor.okhttp.library.inject.HttpInject;
import com.victor.okhttp.library.module.HttpRequest;
import com.victor.okhttp.library.presenter.impl.BasePresenterImpl;

import java.io.File;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.HometownReq;
import cn.tfb.msshop.ttlibrary.entity.TTChooseFile;
import cn.tfb.msshop.ttlibrary.view.HometownView;
import cn.tfb.msshop.ttlibrary.view.MyPagePicView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicDetailPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  到场家乡人Prestener实现
 * -----------------------------------------------------------------
 */
public class MyPagePicPresenterImpl {

    /*Presenter作为中间层，持有View和Model的引用*/
    private MyPagePicView myPagePicView;
    private CompositeDisposable disposables;

    public MyPagePicPresenterImpl(MyPagePicView myPagePicView) {
        this.myPagePicView = myPagePicView;
    }

    public void getPictures() {
        disposables = new CompositeDisposable();
        Observable<List<TTChooseFile>> observable = Observable.just(1)
                .map(new Function<Integer, List<TTChooseFile>>() {
                    @Override
                    public List<TTChooseFile> apply(Integer integer) throws Exception {
                        return getAllPicture();
                    }
                });

        Consumer<List<TTChooseFile>> consumer = new Consumer<List<TTChooseFile>>() {
            @Override
            public void accept(List<TTChooseFile> ttChooseFiles) throws Exception {
                if (myPagePicView != null)
                    myPagePicView.OnMyPagePic(ttChooseFiles);
            }
        };


        Disposable subscribe = observable.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(consumer);

        disposables.add(subscribe);
    }

    public void detachView () {
        myPagePicView = null;
    }

    private ArrayList<TTChooseFile> getAllPicture() {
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
                else if (o1.time==o2.time)
                    return 0;
                else return 1;
            }
        });
    }

}
