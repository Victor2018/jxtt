package com.previewlibrary;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import com.previewlibrary.enitity.ThumbViewInfo;
import com.previewlibrary.wight.PhotoViewPager;
import com.previewlibrary.wight.SmoothImageView;

import java.util.ArrayList;
import java.util.List;

/**
 * @author AJY
 * @date 2019/10/19
 * @description
 */
public class GPreview {

    private View parentView;
    private List<GPreviewItemFragment> fragments;
    private List<ThumbViewInfo> list;
    private int position;
    private int showPosition;
    private PhotoViewPager viewPager;
    private TextView ltAddDot;
    private PhotoPagerAdapter adapter;
    private FragmentManager manager;
    private FragmentActivity context;

    private GPreview(FragmentActivity fragmentActivity, FragmentManager manager, List<ThumbViewInfo> list, int position){
        this.manager = manager;
        this.context = fragmentActivity;
        this.list = list;
        this.position = position;
    }

    public void show(){
        initSet();
    }

    private void initSet(){
        parentView = LayoutInflater.from(context).inflate(R.layout.dialog_image_photo_layout,null);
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
            close();
            return;
        }

        viewPager = (PhotoViewPager) parentView.findViewById(R.id.viewPager);
        //viewPager的适配器
        if (adapter ==null)
            adapter = new PhotoPagerAdapter(manager,fragments);
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(position);
        viewPager.setOffscreenPageLimit(3);
        ltAddDot = (TextView) parentView.findViewById(R.id.ltAddDot);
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

        ((ViewGroup)context.getWindow().getDecorView()).addView(parentView);
    }

    private SmoothImageView.onTransformListener listener = new SmoothImageView.onTransformListener() {
        @Override
        public void onTransformCompleted(SmoothImageView.Status status) {
            close();
//            dismiss();
        }
    };


    private void close(){
        if (context.getWindow()!=null) {
            if (adapter!=null)
                adapter.clear();
            ((ViewGroup) context.getWindow().getDecorView()).removeView(parentView);
            clear();
        }
    }

    private void clear(){
        parentView = null;
        fragments = null;
        viewPager = null;
        ltAddDot = null;
        adapter = null;
        manager = null;
        context = null;

    }


    public static class Build{
        private List<ThumbViewInfo> list;
        private int position;
        private FragmentManager manager;
        private FragmentActivity context;

        public Build(FragmentActivity Activity){
            this.context = Activity;
            this.manager = context.getSupportFragmentManager();
        }

        public Build imgList(List<ThumbViewInfo> list){
            this.list = list;
            return this;
        }

        public Build index(int position){
            this.position = position;
            return this;
        }

        public GPreview build(){
            return new GPreview(context,manager,list,position);
        }
    }

    /**
     * pager的适配器
     */
    private class PhotoPagerAdapter extends FragmentPagerAdapter {
        FragmentManager fm;
        List<GPreviewItemFragment> list;
        PhotoPagerAdapter(FragmentManager fm,List<GPreviewItemFragment> list) {
            super(fm);
            this.fm = fm;
            this.list = list;
        }

        @Override
        public Fragment getItem(int position) {
            return list.get(position);
        }

        @Override
        public int getCount() {
            return list == null ? 0 : list.size();
        }

        @Override
        public void destroyItem(ViewGroup container, int position, Object object) {
            super.destroyItem(container, position, object);
        }

        public void clear(){

            if (fm!=null) {
                FragmentTransaction tr = fm.beginTransaction();
                for (Fragment fragment : list) {
                    if (fragment instanceof GPreviewItemFragment) {
                        tr.remove(fragment);
                    }
                }
                tr.commit();
                tr = null;
            }
            fm = null;
            list =null;
        }
    }
}
