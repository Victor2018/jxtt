package me.nereo.multi_image_selector;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RelativeLayout;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;

import me.nereo.multi_image_selector.bean.Image;

/**
 * Multi image selector
 * Created by Nereo on 2015/4/7.
 * Updated by nereo on 2016/1/19.
 * Updated by nereo on 2016/5/18.
 */
public class MultiImageSelectorActivity extends AppCompatActivity
        implements MultiImageSelectorFragment.Callback{

    // Single choice
    public static final int MODE_SINGLE = 0;
    // Multi choice
    public static final int MODE_MULTI = 1;

    /** Max image size，int，{@link #DEFAULT_IMAGE_SIZE} by default */
    public static final String EXTRA_SELECT_COUNT = "max_select_count";
    /** Select mode，{@link #MODE_MULTI} by default */
    public static final String EXTRA_SELECT_MODE = "select_count_mode";
    /** Whether show camera，true by default */
    public static final String EXTRA_SHOW_CAMERA = "show_camera";
    /** Result data set，ArrayList&lt;String&gt;*/
    public static final String EXTRA_RESULT = "select_result";
    /** Original data set */
    public static final String EXTRA_DEFAULT_SELECTED_LIST = "default_list";
    /** 选中图片信息  带尺寸 */
    public static final String EXTRA_RESULT_IMAGE= "select_result_image";
    /** 已选中图片信息 带尺寸 */
    public static final String EXTRA_DEFAULT_SELECTED_IMAGE_LIST = "default_image_list";
    // Default image size
    private static final int DEFAULT_IMAGE_SIZE = 9;

    private ArrayList<String> resultList = new ArrayList<>();
    private Button mSubmitButton;
    private int mDefaultCount = DEFAULT_IMAGE_SIZE;

    private boolean resultDimen = false;

    private ArrayList<Image> imgList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mis_activity_custom);

//        Toolbar toolbar = findViewById(R.id.toolbar);
//        toolbar.setNavigationIcon(R.drawable.mis_nav_back);
//        toolbar.setTitle(R.string.mis_image_select);
//        toolbar.setTitleTextColor(getResources().getColor(R.color.mis_white));
//        setSupportActionBar(toolbar);
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        getSupportActionBar().setDisplayShowTitleEnabled(true);
//        setFillStatusBar();
        findViewById(R.id.iv_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        final Intent intent = getIntent();
        mDefaultCount = intent.getIntExtra(EXTRA_SELECT_COUNT, DEFAULT_IMAGE_SIZE);
        final int mode = intent.getIntExtra(EXTRA_SELECT_MODE, MODE_MULTI);
        final boolean isShow = intent.getBooleanExtra(EXTRA_SHOW_CAMERA, true);
        if(mode == MODE_MULTI) {
            if ( intent.hasExtra(EXTRA_DEFAULT_SELECTED_LIST)) {
                resultList = intent.getStringArrayListExtra(EXTRA_DEFAULT_SELECTED_LIST);
            }
            if (intent.hasExtra(EXTRA_DEFAULT_SELECTED_IMAGE_LIST)){
                imgList = intent.getParcelableArrayListExtra(EXTRA_DEFAULT_SELECTED_IMAGE_LIST);
            }

            if ((resultList == null || resultList.size()<1)&&imgList!=null){
                resultList = new ArrayList<String>();
                for (Image image : imgList) {
                    resultList.add(image.path);
                }
            }
        }

        mSubmitButton = (Button) findViewById(R.id.commit);
        if(mode == MODE_MULTI){
            updateDoneText(resultList);
            mSubmitButton.setVisibility(View.VISIBLE);
            mSubmitButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(resultList != null && (resultList.size() >0 || imgList.size()>0)){
                        // Notify success
                        Intent data = new Intent();
                        if (resultList.size()>0)
                        data.putStringArrayListExtra(EXTRA_RESULT, resultList);
                        if (imgList.size()>0)
                        data.putParcelableArrayListExtra(EXTRA_RESULT_IMAGE,imgList);
                        setResult(RESULT_OK, data);
                    }else{
                        setResult(RESULT_CANCELED);
                    }
                    finish();
                }
            });
        }else{
            mSubmitButton.setVisibility(View.GONE);
        }

        if(savedInstanceState == null){
            Bundle bundle = new Bundle();
            bundle.putInt(MultiImageSelectorFragment.EXTRA_SELECT_COUNT, mDefaultCount);
            bundle.putInt(MultiImageSelectorFragment.EXTRA_SELECT_MODE, mode);
            bundle.putBoolean(MultiImageSelectorFragment.EXTRA_SHOW_CAMERA, isShow);
            bundle.putStringArrayList(MultiImageSelectorFragment.EXTRA_DEFAULT_SELECTED_LIST, resultList);
            bundle.putParcelableArrayList(MultiImageSelectorFragment.EXTRA_DEFAULT_SELECTED_IMAGE_LIST,imgList);
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.image_grid, Fragment.instantiate(this, MultiImageSelectorFragment.class.getName(), bundle))
                    .commit();
        }
    }

    /**
     * 设置沉浸式通知栏
     */
    private void setFillStatusBar() {
        if (getFillStatusBar()) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            @SuppressLint("WrongViewCast") RelativeLayout barView = (RelativeLayout) findViewById(R.id.bar_view);
            if (barView != null) {
                barView.setVisibility(View.VISIBLE);
                barView.getLayoutParams().height = getStatusBarHeight();
            }
        }
    }

    /**
     * 是否使用沉浸式通知栏
     *
     * @return true使用
     */
    public boolean getFillStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            return true;
        }
        return false;
    }

    /**
     * 用于获取状态栏的高度。 使用Resource对象获取（推荐这种方式）
     *
     * @return 返回状态栏高度的像素值。
     */
    public int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen",
                "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                setResult(RESULT_CANCELED);
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Update done button by select image data
     * @param resultList selected image data
     */
    private void updateDoneText(ArrayList<String> resultList){
        if (imgList != null && imgList.size()>0){
            mSubmitButton.setEnabled(true);
            mSubmitButton.setText(getString(R.string.mis_action_button_string_custon, imgList.size()));
            return;
        }

        if(resultList == null || resultList.size()<=0){
            mSubmitButton.setText(R.string.mis_action_button_string_custon_base);
            mSubmitButton.setEnabled(false);
        }else{
            mSubmitButton.setEnabled(true);
            mSubmitButton.setText(getString(R.string.mis_action_button_string_custon, imgList.size()));
        }
    }

    @Override
    public void onSingleImageSelected(String path,Image image) {
        Intent data = new Intent();
        resultList.add(path);
        imgList.add(image);
        data.putStringArrayListExtra(EXTRA_RESULT, resultList);
        data.putParcelableArrayListExtra(EXTRA_RESULT_IMAGE,imgList);
        setResult(RESULT_OK, data);
        finish();
    }

    @Override
    public void onImageSelected(String path,Image image) {
        if(!resultList.contains(path)) {
            resultList.add(path);
        }
        if (!imgList.contains(image)){
            imgList.add(image);
        }
        updateDoneText(resultList);
    }

    @Override
    public void onImageUnselected(String path,Image image) {
        if(resultList.contains(path)){
            resultList.remove(path);
        }
        if (imgList.contains(image)){
            imgList.remove(image);
        }
        updateDoneText(resultList);
    }

    @Override
    public void onCameraShot(File imageFile) {
        if(imageFile != null) {
            // notify system the image has change
            sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(imageFile)));
            Intent data = new Intent();
            resultList.add(imageFile.getAbsolutePath());
            getImageFileDimen(imageFile);
            data.putStringArrayListExtra(EXTRA_RESULT, resultList);
            data.putParcelableArrayListExtra(EXTRA_RESULT_IMAGE,imgList);
            setResult(RESULT_OK, data);
            finish();
        }
    }

    private void getImageFileDimen(File imageFile){
        try {
            BitmapFactory.Options op = new BitmapFactory.Options();
            op.inJustDecodeBounds = true;
            FileInputStream is = new FileInputStream(imageFile);
            Bitmap bitmap = BitmapFactory.decodeStream(new FileInputStream(imageFile));
            is.close();
            imgList.add(new Image(imageFile.getAbsolutePath(),imageFile.getName(),0,bitmap.getWidth(),bitmap.getHeight()));
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
