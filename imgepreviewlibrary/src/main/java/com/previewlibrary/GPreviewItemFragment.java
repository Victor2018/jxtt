package com.previewlibrary;

import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.OnViewTapListener;
import com.mvp.base.fragment.BaseFragment;
import com.mvp.base.presenter.BasePresenter;
import com.previewlibrary.wight.SmoothImageView;



/**
 * @author AJY
 * @date 2019/9/19
 * @description
 */
public class GPreviewItemFragment extends BaseFragment {
    /**
     * 预览图片 类型
     */
    public static final String KEY_START_BOUND = "startBounds";
    public static final String KEY_TRANS_PHOTO = "is_trans_photo";
    public static final String KEY_SING_FILING = "isSingleFling";
    public static final String KEY_PATH = "key_path";

    public static final String KEY_BASE_IMG_RES = "key_base_image_res";

    //图片地址
    private String imgUrl;
    private int baseImg;
    // 是否是以动画进入的Fragment
    private boolean isTransPhoto = false;
    //进入动画是否完成
    private boolean isAnimCompate = false;
    private SmoothImageView photoView;
    private View rootView;

    SmoothImageView.onTransformListener listener;

//    @Nullable
//    @Override
//    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
//        View view = inflater.inflate(, container, false);
//        view.setFocusable(true);//这个和下面的这个命令必须要设置了，才能监听back事件。
//        view.setFocusableInTouchMode(true);
//        view.setOnKeyListener(backlistener);
//        initView(view);
//        initDate();
//        return view;
//    }

    @Override
    protected void initView() {
        photoView = (SmoothImageView) mView.findViewById(R.id.photoView);
        photoView.setDrawingCacheEnabled(false);
        rootView = mView.findViewById(R.id.rootView);
        setBackListener(new FragmentBackListener() {
            @Override
            public void onbackForward() {
                transformOut(listener);
            }
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.dialog_image_photo_item;
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }


//    private View.OnKeyListener backlistener = new View.OnKeyListener() {
//        @Override
//        public boolean onKey(View v, int keyCode, KeyEvent event) {
//            if (event.getAction() == KeyEvent.ACTION_DOWN) {
//                if (keyCode == KeyEvent.KEYCODE_BACK) {  //表示按返回键 时的操作
//                    transformOut(listener);
//                }
//            }
//            return false;
//        }
//    };

    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        release();
        super.onDestroyView();
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        initDate();
    }

    @Override
    protected void registerListener() {

    }

    public void release(){
        if (photoView!=null){
            photoView.transformIn(null);
            photoView.transformOut(null);
            photoView=null;
            isTransPhoto=false;
        }
    }
    /**
     * 初始化控件
     */
//    private void initView(View view) {
//        photoView = (SmoothImageView) view.findViewById(R.id.photoView);
//        photoView.setDrawingCacheEnabled(false);
//        rootView = view.findViewById(R.id.rootView);
//    }
    /**
     * 初始化数据
     */
    private void initDate() {
        Bundle bundle = getArguments();
        boolean isSingleFling = true;
        if (bundle != null) {

            isSingleFling = bundle.getBoolean(KEY_SING_FILING);
            //地址
            imgUrl = bundle.getString(KEY_PATH);
            baseImg = bundle.getInt(KEY_BASE_IMG_RES);
            //位置
            Rect startBounds = bundle.getParcelable(KEY_START_BOUND);
            if (startBounds != null) {
                photoView.setThumbRect(startBounds);
            }
            //是否展示动画
            isTransPhoto = bundle.getBoolean(KEY_TRANS_PHOTO, false);
            //加载原图
//            ZoomMediaLoader.getInstance().getLoader().displayImage(this, imgUrl, mySimpleTarget);
            Glide.with(getContext()).load(imgUrl).placeholder(baseImg).into(photoView);
        }
        // 非动画进入的Fragment，默认背景为黑色
//            photoView.setMinimumScale(1f);
            photoView.setOnViewTapListener(new OnViewTapListener() {
                @Override
                public void onViewTap(View view, float x, float y) {
                    if (photoView == null) return;
                    if (photoView.checkMinScale()) {
                        transformOut(listener);
                    }
                }
            });

        photoView.setTransformOutListener(new SmoothImageView.OnTransformOutListener() {
            @Override
            public void onTransformOut() {
                if (photoView.checkMinScale()) {
                    transformOut(listener);
                }
            }
        });

        // 非动画进入的Fragment，默认背景为黑色
        if (!isTransPhoto || isAnimCompate) {
            if (rootView!=null)
            rootView.setBackgroundColor(Color.parseColor("#80000000"));
        } else
            photoView.setMinimumScale(1f);

        photoView.setAlphaChangeListener(new SmoothImageView.OnAlphaChangeListener() {
            @Override
            public void onAlphaChange(int alpha) {
                Log.e("alpha",alpha+"");
                if (rootView!=null)
                    rootView.setBackgroundColor(getColorWithAlpha(alpha /2, Color.parseColor("#000000")));
            }
        });

    }

    public static int getColorWithAlpha(float alpha, int baseColor) {
        int a = (int) Math.min(128, Math.max(0, alpha));
        int rgb = Color.argb(a,Color.red(baseColor),Color.green(baseColor),Color.blue(baseColor));
        Log.e("rgb","a:"+a+" r:"+Color.red(baseColor)+" g:"+Color.green(baseColor)+" b:"+Color.blue(baseColor));
        return rgb;
    }


    public void transformIn() {
        if (photoView!=null)
        photoView.transformIn(new SmoothImageView.onTransformListener() {
            @Override
            public void onTransformCompleted(SmoothImageView.Status status) {
                if (rootView!=null)
                    rootView.setBackgroundColor(Color.parseColor("#80000000"));
                isAnimCompate = true;
            }
        });
    }

    public void transformOut(SmoothImageView.onTransformListener listener) {
        if (photoView!=null)
        photoView.transformOut(listener);
    }

    public SmoothImageView.onTransformListener getListener() {
        return listener;
    }

    public void setListener(SmoothImageView.onTransformListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean onBackPressed() {
        transformOut(listener);
        return true;
    }
}
