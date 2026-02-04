package me.nereo.multi_image_selector;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.PhotoView;
import com.previewlibrary.wight.PhotoViewPager;

import java.util.ArrayList;
import java.util.List;

import me.nereo.multi_image_selector.bean.Image;
import me.nereo.multi_image_selector.utils.DataUtils;
import me.nereo.multi_image_selector.utils.ImageObservable;

/**
 * @author AJY
 * @date 2019/10/23
 * @description
 */
public class MultiImageSelectorPageActivity extends AppCompatActivity implements View.OnClickListener,ViewPager.OnPageChangeListener {

    private ImageView mIvBack;
    private RelativeLayout mRlRight;
    private TextView mTvRight;
    private PhotoViewPager mViewPager;

    private List<Image> imageList;
    private List<Image> selectorImageList;
    private int position;
    private boolean isSingle = false;

    public static void start(Context context,boolean isSingle) {
        Intent starter = new Intent(context, MultiImageSelectorPageActivity.class);
        starter.putExtra("isSingle",isSingle);
        context.startActivity(starter);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mis_activity_page_layout);
        mIvBack = findViewById(R.id.iv_back);
        mRlRight = findViewById(R.id.rl_right);
        mTvRight = findViewById(R.id.tv_right);
        mViewPager = findViewById(R.id.view_pager);

        mIvBack.setOnClickListener(this);
        mRlRight.setOnClickListener(this);

        imageList = new ArrayList<>(DataUtils.imageList);
        selectorImageList = new ArrayList<>(DataUtils.selectorImageList);
        position = DataUtils.position;
        
        DataUtils.selectorImageList = null;
        DataUtils.imageList = null;

        isSingle = getIntent().getBooleanExtra("isSingle",false);

        if (imageList ==null || imageList.size() < 1){
            finish();
            return;
        }
        mViewPager.setAdapter(new MyViewPagerAdapter(getSupportFragmentManager(),imageList));
        mViewPager.addOnPageChangeListener(this);
        mViewPager.setCurrentItem(position);
        setRightTv(position);
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_back){
            finish();
        }else if (id == R.id.rl_right){
            Image image = imageList.get(mViewPager.getCurrentItem());
            if (selectorImageList.contains(image)){
                selectorImageList.remove(image);
                mTvRight.setSelected(false);
                mTvRight.setText("");
            }else{
                selectorImageList.add(image);
                mTvRight.setSelected(true);
                mTvRight.setText(String.valueOf(selectorImageList.size()));
            }
            ImageObservable.getInstance().setData(image);
            if (isSingle){
                finish();
            }
        }
    }

    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

    }

    @Override
    public void onPageSelected(int position) {
        setRightTv(position);
    }

    @Override
    public void onPageScrollStateChanged(int state) {

    }


    private void setRightTv(int position){
        int index = selectorImageList.indexOf(imageList.get(position));
        if (index>-1){
            mTvRight.setText(String.valueOf(index+1));
            mTvRight.setSelected(true);
        }else{
            mTvRight.setText("");
            mTvRight.setSelected(false);
        }
    }


    @Override
    protected void onDestroy() {
        mViewPager.removeOnPageChangeListener(this);
        super.onDestroy();
    }

    private static class MyViewPagerAdapter extends FragmentPagerAdapter{
        List<Image> list;
        SparseArray<MultiImageFragment> map = new SparseArray<>();
        public MyViewPagerAdapter(FragmentManager fm, List<Image> list) {
            super(fm);
            this.list = list;
            if (this.list == null)
                this.list = new ArrayList<>();
        }

        @Override
        public Fragment getItem(int position) {
            MultiImageFragment fragment = map.get(position,null);
            if (fragment == null){
                fragment = MultiImageFragment.newInstance(list.get(position));
                map.put(position,fragment);
            }
            return fragment;
        }

        @Override
        public int getCount() {
            return list.size();
        }
    }

    
    public static class MultiImageFragment extends Fragment{
        private PhotoView photoView;
        private Image image;

        public static MultiImageFragment newInstance(Image image) {
            Bundle args = new Bundle();
            args.putParcelable("data",image);
            MultiImageFragment fragment = new MultiImageFragment();
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            if (getArguments()!=null) {
                image = getArguments().getParcelable("data");
            }
        }

        @Nullable
        @Override
        public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            View view = inflater.inflate(R.layout.mis_fragment_view_page_item_layout,container,false);
            photoView = view.findViewById(R.id.iv);
            if (image!=null)
            Glide.with(getContext()).load(image.path).placeholder(R.color.white).crossFade().into(photoView);
            return view;
        }
    }

}
