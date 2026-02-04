package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.support.v4.app.Fragment;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.Callable;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.BitmapUtils;
import cn.tfb.msshop.ttlibrary.util.LubanUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.MyCropView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import top.zibin.luban.Luban;
import top.zibin.luban.OnCompressListener;

/**
 * @author AJY
 * @date 2019/9/23
 * @description 头像裁剪
 */
public class CropImageActivity extends BaseActivity {
    public static final String PATH_KEY = "result_img";

    private MyCropView mCropView;
    private LinearLayout guideLayout;
    private ImageView backBtn;
    private TextView cropBtn;

    private String imgPath;
    private Disposable ob;

    private boolean circle = true;

    public static void start(Activity activity, String path, boolean circle, int requestCode) {
        Intent starter = new Intent(activity, CropImageActivity.class);
        starter.putExtra("path", path);
        starter.putExtra("circle", circle);
        activity.startActivityForResult(starter, requestCode);
    }

    public static void start(Fragment fragment, String path, boolean circle, int requestCode) {
        Intent starter = new Intent(fragment.getContext(), CropImageActivity.class);
        starter.putExtra("path", path);
        starter.putExtra("circle", circle);
        fragment.startActivityForResult(starter, requestCode);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_crop_image_layout;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        imgPath = getIntent().getStringExtra("path");
        circle = getIntent().getBooleanExtra("circle", true);
        if (mCropView != null) {
            mCropView.setCircle(circle);
            loadImage(imgPath);
        }
    }

    @Override
    protected void initView() {
        StatusBarUtil.setTranslucentBar(this, true, true);
        StatusBarUtil.replaceStatusBarHeight(this, findViewById(R.id.status_bar));
        imgPath = getIntent().getStringExtra("path");
        circle = getIntent().getBooleanExtra("circle", true);
        if (TextUtils.isEmpty(imgPath)) finish();
        backBtn = findViewById(R.id.back_btn);
        cropBtn = findViewById(R.id.crop_btn);
        guideLayout = findViewById(R.id.guide_layout);
        mCropView = findViewById(R.id.cropView);
        mCropView.setCircle(circle);
        loadImage(imgPath);
        if (SharePreferenceManager.getInstance().getFirstOpenCropPage()) {
            guideLayout.setVisibility(View.VISIBLE);
            SharePreferenceManager.getInstance().setOpenCrop();
        }
        guideLayout.setOnClickListener(this);
        backBtn.setOnClickListener(this);
        mCropView.setOnClickListener(this);
        cropBtn.setOnClickListener(this);
    }


    private void loadImage(String path) {
        Glide.with(this).load(imgPath).asBitmap().into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(Bitmap resource, GlideAnimation<? super Bitmap> glideAnimation) {
                mCropView.setImageBitmap(resource);
            }

            @Override
            public void onLoadFailed(Exception e, Drawable errorDrawable) {
            }
        });
    }


    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        if (v.getId() == R.id.guide_layout) {
            guideLayout.setVisibility(View.GONE);
//            statusBar.setVisibility(View.VISIBLE);
        } else if (v.getId() == R.id.back_btn) {
            finish();
        } else if (v.getId() == R.id.crop_btn) {
            startCropImg();
        }
    }

    private LoadingDialog loadingDialog;

    private void startCropImg() {
        loadingDialog = new LoadingDialog(this);
        loadingDialog.setMessage("裁剪中...");
        loadingDialog.show();
        ob = Observable.fromCallable(new Callable<String>() {
            @Override
            public String call() {

                return cropImg();
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<String>() {
                    @Override
                    public void accept(String s) {
                        if (ob != null) {
                            ob.dispose();
                        }
//                        if (loadingDialog!=null) {
//                            loadingDialog.dismiss();
//                        }
                        ob = null;
                        if (!TextUtils.isEmpty(s)) {
                            lubanCompress(s);
//                            Intent in = new Intent();
//                            in.putExtra(PATH_KEY, s);
//                            setResult(RESULT_OK, in);
//                            finish();
                        } else {
                            PromptHelper.showToast(CropImageActivity.this, "裁剪头像失败");
                        }
                    }
                });
    }


    private String cropImg() {
        try {
            //获取photoView当前展示图片的坐标
            RectF rectf = mCropView.getDisplayRect();
            //获取控件中裁剪内容在图片内的相对位置
            float left = Math.abs(rectf.left) / mCropView.getScale();
            float top = Math.abs(rectf.top) / mCropView.getScale();
            //获取相对于控件裁剪的宽高
            float width = mCropView.getWidth() / mCropView.getScale();
            float height = mCropView.getHeight() / mCropView.getScale();
            int angle = BitmapUtils.readPictureDegree(imgPath);
            Bitmap srcBitmap = BitmapFactory.decodeFile(imgPath);
            Bitmap bitmap;
            if (angle != 0) {
                Matrix mat = new Matrix();
                mat.postRotate(angle);
                bitmap = Bitmap.createBitmap(srcBitmap, 0, 0, srcBitmap.getWidth(), srcBitmap.getHeight(), mat, true);
            } else {
                bitmap = srcBitmap;
            }

            //获取图片数据
            //计算图片与展示大小的比例
            float ratio = ((bitmap.getWidth() / (float) mCropView.getWidth()) > (bitmap.getHeight()) / (float) mCropView.getHeight()) ? ((bitmap.getHeight()) / (float) mCropView.getHeight()) : (bitmap.getWidth() / (float) mCropView.getWidth());
            //计算相对于原始图片，裁剪的位置大小
            float left2 = left * ratio;
            float top2 = top * ratio;
            float width2 = width * ratio;
            float height2 = height * ratio;
            if ((left2 + width2) > bitmap.getWidth()) {
                left2 = 0;
                width2 = bitmap.getWidth();
            }
            if ((top2 + height2) > bitmap.getHeight()) {
                top2 = 0;
                height2 = bitmap.getHeight();
            }
            //裁剪原图
            Bitmap bitmap1;
            if (left2 == 0 && top2 == 0 && width2 == bitmap.getWidth() && height2 == bitmap.getHeight()) {
                bitmap1 = bitmap;
            } else {
                bitmap1 = Bitmap.createBitmap(bitmap, (int) left2, (int) top2, (int) width2, (int) height2);
//            bitmap.recycle();
            }
            if (bitmap1 != null) {
                if (circle) {
                    bitmap1 = BitmapUtils.getCircleBitmap(bitmap1);
                }
                if (bitmap1 != null) {
                    //保存图片
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bitmap1.compress(Bitmap.CompressFormat.PNG, 60, baos);
                    String path = getUserPicPath();
                    FileOutputStream fos = null;
                    try {
                        fos = new FileOutputStream(path);
                        fos.write(baos.toByteArray());
                        fos.flush();
                    } catch (Exception e) {
                        path = "";
                        e.printStackTrace();
                    } finally {
                        try {
                            baos.close();
                            if (fos != null) {
                                fos.close();
                            }
                            bitmap1.recycle();
                            if (srcBitmap != bitmap) {
                                bitmap.recycle();
                                srcBitmap.recycle();
                            } else {
                                bitmap.recycle();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    return path;
                }
            }
            return "";
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }


    private void lubanCompress(final String s) {
        LubanUtils.with(this).load(s).ignoreBy(100)
                .setTargetDir(new File(s).getParentFile().getAbsolutePath())
                .setFocusAlpha(true)
                .setCompressListener(new OnCompressListener() {
                    @Override
                    public void onStart() {
                    }

                    @Override
                    public void onSuccess(File file) {
                        if (loadingDialog != null) {
                            loadingDialog.dismiss();
                        }
                        boolean a = new File(s).delete();
                        Log.i("cropImage", "delete src image" + a);
                        Intent in = new Intent();
                        in.putExtra(PATH_KEY, file.getAbsolutePath());
                        setResult(RESULT_OK, in);
                        finish();
                    }

                    @Override
                    public void onError(Throwable e) {
                        e.printStackTrace();
                        PromptHelper.showToast(CropImageActivity.this, "裁剪头像失败");
                        boolean a = new File(s).delete();
                        Log.i("cropImage", "delete src image" + a);
                    }
                }).launch();
    }


    private String getUserPicPath() {
        File file = new File(TTConfig.USER_LOGO_CROP_FOLDER);
        if (!file.exists()) {
            file.mkdirs();
        }
        return file.getAbsolutePath() + File.separator + "tt_user_logo" + System.currentTimeMillis() + ".png";
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ob != null && !ob.isDisposed()) {
            ob.dispose();
            ob = null;
        }
    }
}
