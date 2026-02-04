package cn.tfb.msshop.ttlibrary.ucg;

import android.app.Activity;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.mvp.base.activity.BaseActivity;

import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.TTThumbnailAdapter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSetCoverPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTSetCoverView;

public class TTSetCoverActivity extends BaseActivity<TTSetCoverPresenterImpl> implements ITTSetCoverView {

    private static final String KEY_START_TIME = "start_time";
    private static final String KEY_STOP_TIME = "stop_time";
    private static final String KEY_IS_PIC_LIST = "is_pic_list";
    private static final String KEY_PIC_LIST = "pic_list";
    private static final String KEY_VIDEO_PATH = "video_path";

    public static final String KEY_COVER = "set_cover";

    TextView cancelBtn;
    TextView commitBtn;
    ImageView bigIv;
    RecyclerView recyclerView;
    ProgressBar pbView;
    TextView tvProgressMsg;

    private TTThumbnailAdapter mAdapter;

    private long startTime;
    private long stopTime;
    private boolean isPicList;
    private ArrayList<String> picList;
    private String videoPath;


    public static void start(Activity context, long startTime, long stopTime, String videoPath, int requestCode) {
        Intent starter = new Intent(context, TTSetCoverActivity.class);
        starter.putExtra(KEY_START_TIME, startTime);
        starter.putExtra(KEY_STOP_TIME, stopTime);
        starter.putExtra(KEY_VIDEO_PATH, videoPath);
        context.startActivityForResult(starter, requestCode);
    }

    public static void start(Activity activity, long startTime, long stopTime, boolean isPicList, ArrayList<String> picList, int requestCode) {
        Intent starter = new Intent(activity, TTSetCoverActivity.class);
        starter.putExtra(KEY_START_TIME, startTime);
        starter.putExtra(KEY_STOP_TIME, stopTime);
        starter.putExtra(KEY_IS_PIC_LIST, isPicList);
        starter.putStringArrayListExtra(KEY_PIC_LIST, picList);
        activity.startActivityForResult(starter, requestCode);
    }


    @Override
    protected TTSetCoverPresenterImpl createPresenter() {
        return new TTSetCoverPresenterImpl(this, isPicList, picList, videoPath);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_set_cover_layout;
    }

    @Override
    protected void initView() {
        cancelBtn = findViewById(R.id.cancel_btn);
        commitBtn = findViewById(R.id.commit_btn);
        bigIv = findViewById(R.id.big_iv);
        recyclerView = findViewById(R.id.recycler_view);
        pbView = findViewById(R.id.pb_view);
        tvProgressMsg = findViewById(R.id.tv_progress_msg);

        cancelBtn.setOnClickListener(this);
        commitBtn.setOnClickListener(this);

        TTVideoActUtils.addTTActivity(this);
        startTime = getIntent().getLongExtra(KEY_START_TIME, 0);
        stopTime = getIntent().getLongExtra(KEY_STOP_TIME, 0);
        isPicList = getIntent().getBooleanExtra(KEY_IS_PIC_LIST, false);
        if (isPicList) {
            picList = getIntent().getStringArrayListExtra(KEY_PIC_LIST);
        } else {
            videoPath = getIntent().getStringExtra(KEY_VIDEO_PATH);
        }
        mAdapter = new TTThumbnailAdapter();
        RvUtils.with(this).oriention(RvUtils.HORIZONTAL_LIST).adapter(mAdapter).into(recyclerView)
                .addOnItemTouchListener(new OnItemClickListener() {
                    @Override
                    public void onSimpleItemClick(BaseQuickAdapter adapter, View view, int position) {
                        TCVideoEditerWrapper.ThumbnailBitmapInfo info = mAdapter.getData().get(position);
                        LogUtils.e("获取封面时间点："+info.ptsMs);
                        mAdapter.setSelector(position);
                        mBasePresenter.getThumbnail(info, position);
                    }
                });
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.init(startTime, stopTime);
    }

    @Override
    protected void registerListener() {

    }

    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.cancel_btn) {
            finish();
        } else if (i == R.id.commit_btn) {
            showProgress("获取封面中...");
            mBasePresenter.saveCover();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    public void smallThumbnailResult(List<TCVideoEditerWrapper.ThumbnailBitmapInfo> list) {
        mAdapter.setNewData(list);
    }

    @Override
    public void smallThumbnailResult(TCVideoEditerWrapper.ThumbnailBitmapInfo info) {
        mAdapter.addData(info);
    }

    @Override
    public void bigThumbnailResult(final byte[] bytes, final String imgPath, final boolean isPicList) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                bigIv.setVisibility(View.VISIBLE);
                pbView.setVisibility(View.GONE);
                tvProgressMsg.setVisibility(View.GONE);
                if (isPicList)
                    Glide.with(TTSetCoverActivity.this).load(imgPath).into(bigIv);
                else
                    Glide.with(TTSetCoverActivity.this).load(bytes).into(bigIv);
            }
        });
    }

    @Override
    public void thumbnailError() {
        bigIv.setVisibility(View.GONE);
        pbView.setVisibility(View.GONE);
        tvProgressMsg.setVisibility(View.VISIBLE);
    }

    @Override
    public void startGetBigImg() {
        bigIv.setVisibility(View.GONE);
        Glide.with(this).load("").into(bigIv);
        pbView.setVisibility(View.VISIBLE);
        tvProgressMsg.setVisibility(View.GONE);
    }

    @Override
    public void saveCover(String path) {
        hideProgress();
        PromptHelper.showToast(this, "获取封面成功");
        Intent in = new Intent();
        in.putExtra(KEY_COVER, path);
        setResult(RESULT_OK, in);
        finish();
    }

    @Override
    public void saveError(String msg) {
        hideProgress();
        PromptHelper.showToast(this, msg);
    }
}
