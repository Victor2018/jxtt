package cn.tfb.msshop.ttlibrary.ucg;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressView;

import java.util.ArrayList;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.presenter.impl.VideoEditerPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.IVideoEditerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;

public class TTVideoEditerActivity2 extends BaseActivity<VideoEditerPresenterImpl> implements IVideoEditerView {
    private static final String KEY_IS_ALL = "is_all";
    private static final String KEY_IS_PIC_LIST = "is_pic_list";
    private static final String KEY_PIC_LIST = "pic_list";
    private static final String KEY_TYPE = "key_type";
    private static final String KEY_VIDEO_PATH = "video_path";
    private static final String KEY_VIDEO_RESOLUTION = "video_resolution";
    private static final String KEY_VIDEO_BITRATE = "video_bitrate";
    private static final String KEY_COVER_PATH = "cover_path";

    FrameLayout videoLayout;
    View statusBar;
    ImageView backBtn;
    TextView nextBtn;
    TextView editerVideoTime;
    VideoProgressView editerVideoProgressView;
    RelativeLayout editerRlVideoProgress;
    RelativeLayout editerVideoShade;
    Button playBtn;


    public static void startForPicSelector(Context context, ArrayList<String> picList) {
        Intent starter = new Intent(context, TTVideoEditerActivity2.class);
        starter.putExtra(KEY_IS_PIC_LIST, true);
        starter.putExtra(KEY_PIC_LIST, picList);
        context.startActivity(starter);
    }

    public static void startForVideoSelector(Context context, String videoPath) {
        Intent starter = new Intent(context, TTVideoEditerActivity2.class);
        starter.putExtra(KEY_IS_ALL, false);
        starter.putExtra(KEY_VIDEO_PATH, videoPath);
        context.startActivity(starter);
    }


    public static void startForRecord(Context context, int resolution, int bitrate, String coverPath, String videoPath) {
        Intent starter = new Intent(context, TTVideoEditerActivity2.class);
        starter.putExtra(KEY_VIDEO_RESOLUTION, resolution);
        starter.putExtra(KEY_VIDEO_BITRATE, bitrate);
        starter.putExtra(KEY_COVER_PATH, coverPath);
        starter.putExtra(KEY_VIDEO_PATH, videoPath);
        starter.putExtra(KEY_TYPE, 3);
        context.startActivity(starter);
    }


    @Override
    protected VideoEditerPresenterImpl createPresenter() {
        return new VideoEditerPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_video_edit_layout;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
    }


    @Override
    protected void initView() {
        videoLayout = findViewById(R.id.video_layout);
        statusBar = findViewById(R.id.status_bar);
        backBtn = findViewById(R.id.back_btn);
        nextBtn = findViewById(R.id.next_btn);
        editerVideoTime = findViewById(R.id.editer_video_time);
        editerVideoProgressView = findViewById(R.id.editer_video_progress_view);
        editerVideoShade = findViewById(R.id.editer_video_shade);
        playBtn = findViewById(R.id.play_btn);

        backBtn.setOnClickListener(this);
        nextBtn.setOnClickListener(this);
        playBtn.setOnClickListener(this);

        editerVideoShade.postDelayed(new Runnable() {
            @Override
            public void run() {

                int type = getIntent().getIntExtra(KEY_TYPE, 1);
                boolean isAll = getIntent().getBooleanExtra(KEY_IS_ALL, true);
                boolean isPicList = getIntent().getBooleanExtra(KEY_IS_PIC_LIST, false);
                ArrayList<String> picList = (ArrayList<String>) getIntent().getSerializableExtra(KEY_PIC_LIST);
                String videoPath = getIntent().getStringExtra(KEY_VIDEO_PATH);
                String coverPath = getIntent().getStringExtra(KEY_COVER_PATH);
                int videoResolution = getIntent().getIntExtra(KEY_VIDEO_RESOLUTION, -1);
                int videoBitrate = getIntent().getIntExtra(KEY_VIDEO_BITRATE, 0);
                mBasePresenter.init(isPicList, picList, isAll, type, videoBitrate, videoResolution, videoPath, coverPath);
            }
        }, 300);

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
    public void showError(String msg, boolean isFinish) {
        PromptHelper.showToast(this, msg);
        if (isFinish) finish();
    }

    @Override
    public void showProgress(int progress) {
        showProgress("正在处理中");
    }


    private LoadingDialog loadingDialog;

    @Override
    public void showProgress(String msg) {
        if (loadingDialog == null) {
            loadingDialog = new LoadingDialog(this);
        }
        loadingDialog.setMessage(msg);
        if (!loadingDialog.isShowing()) {
            loadingDialog.show();
        }
    }

    @Override
    public void hideProgress() {
        loadingDialog.dismiss();
    }

    @Override
    public void dismissProgress() {
        hideProgress();
    }

    @Override
    public void processComplete() {
        editerVideoShade.setVisibility(View.GONE);
    }

    @Override
    public VideoProgressView getProgressView() {
        return editerVideoProgressView;
    }

    @Override
    public FrameLayout getPlayerLayout() {
        return videoLayout;
    }

    @Override
    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.back_btn) {
            finish();
        } else if (i == R.id.next_btn) {

        } else if (i == R.id.play_btn) {
            mBasePresenter.playVideo(false);
        }
    }
}
