package com.previewlibrary;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.app.FragmentStatePagerAdapter;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.previewlibrary.enitity.ThumbViewInfo;
import com.previewlibrary.wight.BezierBannerView;
import com.previewlibrary.wight.PhotoViewPager;
import com.previewlibrary.wight.SmoothImageView;

import java.util.ArrayList;
import java.util.Dictionary;
import java.util.List;

/**
 * @author AJY
 * @date 2019/9/19
 * @description 预览图片dialogFragment
 */
public class GPreviewDialog extends DialogFragment implements DialogInterface.OnKeyListener{

    private static final String TAG = "GPreviewDialog";


    public static final int MATCH_WIDTH = 1;
    public static final int MATCH_ALL = 3;
    public static final int NONE = 5;

    public int style;

    private List<ThumbViewInfo> list;
    private int position;
    private int showPosition;
    private PhotoViewPager viewPager;
    private List<GPreviewItemFragment> fragments ;
    private TextView ltAddDot;
    private PhotoPagerAdapter adapter;

    public void setList(List<ThumbViewInfo> list) {
        this.list = list;
    }

    public void setPosition(int position) {
        this.position = position;
        this.showPosition = this.position;
    }

    public GPreviewDialog(){
        super();
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(bindDialogLayout(),null);
        setKeyListener();
        initSet(view);
        return view;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
        return dialog;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {

//        getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        super.onActivityCreated(savedInstanceState);
        int type = dialogType();
        if (type == MATCH_WIDTH) {
            Window wd;
            wd = getWindow();
            if (wd != null)
                wd.setBackgroundDrawable(new ColorDrawable(0x00000000));
//        getDialog().getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            setFullScreen(false);
        }else if (type == MATCH_ALL){
            Window wd = getWindow();
            if (wd != null)
                wd.setBackgroundDrawable(new ColorDrawable(0x00000000));
//        getDialog().getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            setFullScreen(true);
        }else{

        }
    }

    private Window getWindow(){
        return getDialog().getWindow();
    }

    private  int bindDialogLayout(){
        return R.layout.dialog_image_photo_layout;
    }

    private int dialogType(){
        return MATCH_ALL;
    }

    private void initSet(View view){
        fragments = new ArrayList<>();
        if (list != null) {
            Bundle bundle;
            GPreviewItemFragment fragment;
            for (int i = 0; i < list.size(); i++) {
                fragment = new GPreviewItemFragment();
                bundle = new Bundle();
                bundle.putSerializable(GPreviewItemFragment.KEY_PATH, list.get(i).getUrl());
                bundle.putParcelable(GPreviewItemFragment.KEY_START_BOUND, list.get(i).getBounds());
                bundle.putInt(GPreviewItemFragment.KEY_BASE_IMG_RES,list.get(i).getBaseImg());
                bundle.putBoolean(GPreviewItemFragment.KEY_TRANS_PHOTO, position == i);
                bundle.putBoolean(GPreviewItemFragment.KEY_SING_FILING, true);
                fragment.setArguments(bundle);
                fragment.setListener(listener);
                fragments.add(fragment);
            }
        } else {
            dismiss();
        }

        viewPager = (PhotoViewPager) view.findViewById(R.id.viewPager);
        //viewPager的适配器
        if (adapter ==null)
            adapter = new PhotoPagerAdapter(getChildFragmentManager());
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(position);
        viewPager.setOffscreenPageLimit(3);
            ltAddDot = (TextView) view.findViewById(R.id.ltAddDot);
            ltAddDot.setVisibility(View.VISIBLE);
            ltAddDot.setText(position + 1 + "/" + list.size());
            viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                @Override
                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

                }

                @Override
                public void onPageSelected(int position) {
                    //当被选中的时候设置小圆点和当前位置
                    if (ltAddDot != null) {
                        ltAddDot.setText((position + 1) + "/" + list.size());
                    }
                    showPosition = position;
                    viewPager.setCurrentItem(showPosition, true);
                }

                @Override
                public void onPageScrollStateChanged(int state) {

                }
            });
        viewPager.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                viewPager.getViewTreeObserver().removeGlobalOnLayoutListener(this);
                GPreviewItemFragment fragment = fragments.get(position);
                fragment.transformIn();
            }
        });
    }


    @Override
    public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
        if(keyCode == KeyEvent.KEYCODE_BACK){
            return onBackPressed();
        }
        return false;
    }

    public boolean onBackPressed(){
        if (fragments!=null && fragments.size()>0) {
            GPreviewItemFragment fragment = fragments.get(showPosition);
            fragment.transformIn();
        }
        dismiss();
        return true;
    }

    private void setKeyListener(){
        getDialog().setOnKeyListener(this);
    }

    protected void setStyle(){
        setStyle(STYLE_NORMAL,R.style.image_preview_dialog_style);
    }


    public void setFullScreen(boolean isMaxHeight){
        Window wd = getWindow();
        if (wd == null) return;
        wd.getDecorView().setPadding(0, 0, 0, 0);
        WindowManager.LayoutParams lp = wd.getAttributes();
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = isMaxHeight? WindowManager.LayoutParams.MATCH_PARENT: WindowManager.LayoutParams.WRAP_CONTENT;
        wd.setAttributes(lp);
    }

    public void setAnimations(int animStyleRes){
        Window wd = getWindow();
        if (wd == null) return;
        wd.setWindowAnimations(animStyleRes);//设置动画
    }


    public void setGravity(int gravity){
        Window wd = getWindow();
        if (wd == null) return;
        wd.setGravity(gravity);
    }


    public int getCol(int colorRes){
        if (getContext() == null) return 0;
        Resources resources = getContext().getResources();
        if (resources == null) return 0;
        return resources.getColor(colorRes);
    }


    public String getStr(int stringRes){
        if (getContext() == null) return null;
        return getContext().getString(stringRes);
    }

    public void show(FragmentManager manager){
        show(manager,TAG);
    }


    @Override
    public void show(FragmentManager manager, String tag) {
        //避免,重复加载报错
        manager.executePendingTransactions();
        //提交
        if (manager.findFragmentByTag(tag) == null) {
            FragmentTransaction ft = manager.beginTransaction();
            ft.add(this, tag);
            ft.commitAllowingStateLoss();
        }
    }

    private SmoothImageView.onTransformListener listener = new SmoothImageView.onTransformListener() {
        @Override
        public void onTransformCompleted(SmoothImageView.Status status) {
            dismiss();
        }
    };

    @Override
    public void dismiss() {
        super.dismissAllowingStateLoss();
    }

    /**
     * pager的适配器
     */
    private class PhotoPagerAdapter extends FragmentPagerAdapter {

        PhotoPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            return fragments.get(position);
        }

        @Override
        public int getCount() {
            return fragments == null ? 0 : fragments.size();
        }

        @Override
        public void destroyItem(ViewGroup container, int position, Object object) {
            super.destroyItem(container, position, object);
        }
    }


}
