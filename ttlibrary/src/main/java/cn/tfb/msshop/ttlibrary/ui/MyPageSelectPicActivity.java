package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.GridLayoutManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyPagePicAdapter;
import cn.tfb.msshop.ttlibrary.entity.TTChooseFile;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyPagePicPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.MyPagePicView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;

public class MyPageSelectPicActivity extends BaseActivity<BasePresenter> implements
        AdapterView.OnItemClickListener, MyPagePicView<List<TTChooseFile>> {
    private String TAG = "MyPageSelectPicActivity";
    public static final String SELECT_PIC_KEY = "SELECT_PIC_KEY";
    public static final String SINGLE_SELECT_KEY = "SINGLE_SELECT_KEY";
    public static final String OPEN_CROP_KEY = "OPEN_CROP_KEY";
    public static final String MAX_SELECT_KEY = "MAX_SELECT_KEY";
    public static final String CIRCLE_CROP_KEY = "CIRCLE_CROP_KEY";
    public static final int OPEN_CROP_REQUEST = 0x065;
    private ImageView mIvBack;
    private SmartRefreshLayout mSrlRefresh;
    private LMRecyclerView mRvPic;
    private LinearLayout mLlNoData;
    private TextView mTvConfirm;
    private MyPagePicAdapter mMyPagePicAdapter;
    private GridLayoutManager gridLayoutManager;
    private MyPagePicPresenterImpl myPagePicPresenter;
    private LoadingDialog mLoadingDialog;

    private boolean singleSelect = true;//默认单选
    private boolean openCrop = false;//默认不裁剪
    private int maxSelect = 9; //默认最多选择9张
    private boolean circle = true;//圆形裁剪

    private List<String> selectList;


    @Override
    protected int getLayoutId() {
        return R.layout.activity_my_page_select_pic;
    }

    /**
     *
     * @param act
     * @param singleSelect 是否单选
     * @param openCrop 是否打开裁剪（仅单选可用）
     * @param maxSelect 最大选择数量
     * @param resultCode
     */
    public static void intentStart(Activity act,boolean singleSelect,boolean openCrop,boolean circle,int maxSelect,int resultCode) {
        if (act == null) return;
        Intent intent = new Intent(act, MyPageSelectPicActivity.class);
        intent.putExtra(SINGLE_SELECT_KEY,singleSelect);
        intent.putExtra(OPEN_CROP_KEY,openCrop);
        intent.putExtra(MAX_SELECT_KEY,maxSelect);
        intent.putExtra(CIRCLE_CROP_KEY,circle);
//        intent.putExtra(TOPIC_ID_KEY,topicId);
        act.startActivityForResult(intent,resultCode);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    /**
     *
     * @param act
     * @param openCrop 是否打开裁剪
     * @param resultCode
     */
    public static void intentStart(Activity act,boolean openCrop,int resultCode) {
        intentStart(act,true,openCrop,true,0,resultCode);
    }

    /**
     *
     * @param act
     * @param singleSelect 是否单选
     * @param maxSelect 最大选择数量
     * @param resultCode
     */
    public static void intentStart(Activity act,boolean singleSelect,int maxSelect,int resultCode) {
        intentStart(act,singleSelect,false,true,maxSelect,resultCode);
    }

    /**
     * 打开矩形裁剪
     * @param act
     * @param resultCode
     */
    public static void intentStartSquareCrop(Activity act,int resultCode){
        intentStart(act,true,true,false,1,resultCode);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_my_follow);
        initialize();
    }

    @Override
    protected void onResume() {
        super.onResume();
        initDatas();
    }

    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        singleSelect = getIntent().getBooleanExtra(SINGLE_SELECT_KEY,true);
        openCrop = getIntent().getBooleanExtra(OPEN_CROP_KEY,false);
        maxSelect = getIntent().getIntExtra(MAX_SELECT_KEY,9);
        circle = getIntent().getBooleanExtra(CIRCLE_CROP_KEY,true);
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mLoadingDialog = new LoadingDialog(this);

        myPagePicPresenter = new MyPagePicPresenterImpl(this);

        mIvBack = findViewById(R.id.iv_back);
        mSrlRefresh = findViewById(R.id.srl_refresh);
        mRvPic = findViewById(R.id.rv_pic);
        mLlNoData = findViewById(R.id.ll_no_data);
        mTvConfirm = findViewById(R.id.tv_confirm);

        gridLayoutManager = new GridLayoutManager(this, 4);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (mMyPagePicAdapter.isHeaderView(position) || mMyPagePicAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvPic.setLayoutManager(gridLayoutManager);

        mMyPagePicAdapter = new MyPagePicAdapter(this,singleSelect,maxSelect,this);
        mMyPagePicAdapter.setHeaderVisible(false);
        mMyPagePicAdapter.setFooterVisible(false);
        mMyPagePicAdapter.setEndTextColor(R.color.color_BDBDBD);
        mRvPic.setAdapter(mMyPagePicAdapter);

        mIvBack.setOnClickListener(this);
        mTvConfirm.setOnClickListener(this);

        mSrlRefresh.setOnMultiPurposeListener(new SimpleMultiPurposeListener(){
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshLayout.finishRefresh();
                mRvPic.setHasMore(true);
                mMyPagePicAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                initDatas();
            }
        });
    }

    private void initDatas () {
        if (mLoadingDialog != null) {
            mLoadingDialog.show();
        }
        myPagePicPresenter.getPictures();
    }


    private void showPicData (List<TTChooseFile> datas) {
        Log.e(TAG,"showPicData()......");
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (datas == null) {
            mLlNoData.setVisibility(View.VISIBLE);
            return;
        }
        if (datas.size() == 0) {
            mLlNoData.setVisibility(View.VISIBLE);
            mMyPagePicAdapter.clear();
            mMyPagePicAdapter.notifyDataSetChanged();
            return;
        }
        mMyPagePicAdapter.clear();
        mMyPagePicAdapter.add(datas);
        mRvPic.setHasMore(false);
        mMyPagePicAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
    }


    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected void initView() {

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
        int id = v.getId();
        if (id == R.id.iv_back) {
            finish();
        } else if (id == R.id.tv_confirm) {
            ArrayList<String> files = mMyPagePicAdapter.getSelectList();
            if (files.size()<1) {
                PromptHelper.showToast(this,getString(R.string.select_pic_tip));
                return;
            }

            if (openCrop && singleSelect){
                CropImageActivity.start(this,files.get(0),circle,OPEN_CROP_REQUEST);
                return;
            }

            setResultData(files);
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        mMyPagePicAdapter.select(position);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == OPEN_CROP_REQUEST){
            if (data == null) return;
            String s = data.getStringExtra(CropImageActivity.PATH_KEY);
            if (!TextUtils.isEmpty(s)){
                ArrayList<String> list = new ArrayList<>();
                list.add(s);
                setResultData(list);
            }
        }
    }

    private void setResultData(ArrayList<String> list){
        Intent intent = new Intent();
        //把返回数据存入Intent
        intent.putStringArrayListExtra(SELECT_PIC_KEY, list);
        //设置返回数据
        setResult(RESULT_OK, intent);
        //关闭Activity
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (myPagePicPresenter != null) {
            myPagePicPresenter.detachView();
            myPagePicPresenter = null;
        }
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
            mLoadingDialog = null;
        }
    }

    @Override
    public void OnMyPagePic(List<TTChooseFile> datas) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showPicData(datas);
    }
}
