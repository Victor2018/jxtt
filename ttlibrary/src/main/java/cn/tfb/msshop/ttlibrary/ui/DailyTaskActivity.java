package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.UserVoteParm;
import cn.tfb.msshop.ttlibrary.entity.UserVoteReq;
import cn.tfb.msshop.ttlibrary.presenter.impl.UserVotePresenterImpl;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.UserVoteView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

public class DailyTaskActivity extends BaseActivity<BasePresenter> implements View.OnClickListener,
        UserVoteView<UserVoteReq> {
    private String TAG = "DailyTaskActivity";
    private static final String TOPIC_ID_KEY = "TOPIC_ID_KEY";

    private ImageView mIvBack;
    private TextView mTvListRules,mTvShareCountRemain,mTvLikeCountRemain,mTvCommentCountRemain;
    private Button mBtnInviteFriends,mBtnShareVideo,mBtnLikeVideo,mBtnCommentVideo;

    private UserVotePresenterImpl userVotePresenter;
    private TopicShareDialog mTopicShareDialog;
    private int topicId;

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_daily_task;
    }

    @Override
    protected void initView() {
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        if (TTConfig.hasLogin())
            sendUserVoteRequest();
    }

    @Override
    protected void registerListener() {

    }

    public static void intentStart(Context ctx, int topicId) {
        if (ctx == null) return;
        Intent intent = new Intent(ctx,DailyTaskActivity.class);
        intent.putExtra(TOPIC_ID_KEY,topicId);
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_daily_task);
        initialize();
    }

    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,false);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        userVotePresenter = new UserVotePresenterImpl(this);
        mTopicShareDialog = new TopicShareDialog();

        mIvBack = findViewById(R.id.iv_daily_task_back);
        mTvListRules = findViewById(R.id.tv_list_rules);
        mTvShareCountRemain = findViewById(R.id.tv_share_count_remain);
        mTvLikeCountRemain = findViewById(R.id.tv_like_count_remain);
        mTvCommentCountRemain = findViewById(R.id.tv_comment_count_remain);
        mBtnInviteFriends = findViewById(R.id.btn_invite_friends);
        mBtnShareVideo = findViewById(R.id.btn_share_video);
        mBtnLikeVideo = findViewById(R.id.btn_like_video);
        mBtnCommentVideo = findViewById(R.id.btn_comment_video);

        mIvBack.setOnClickListener(this);
        mTvListRules.setOnClickListener(this);
        mBtnInviteFriends.setOnClickListener(this);
        mBtnInviteFriends.setOnClickListener(this);
        mBtnShareVideo.setOnClickListener(this);
        mBtnLikeVideo.setOnClickListener(this);
        mBtnCommentVideo.setOnClickListener(this);

        topicId = getIntent().getIntExtra(TOPIC_ID_KEY,0);
    }

    private void sendUserVoteRequest () {
        if (userVotePresenter == null) return;
        Loger.e(TAG,"sendUserVoteRequest()......");
        UserVoteParm parm = new UserVoteParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());

        userVotePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.USER_VOTE_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
    }

    private void showUserVoteData (UserVoteReq data, String msg) {
        if (data == null) {
            ToastUtils.showShort(getApplicationContext(),msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.showShort(getApplicationContext(),msg);
            return;
        }
        mTvShareCountRemain.setText(String.format(Constant.GET_VOTES_REMAIN_FORMAT,10 - data.result.share, 10));
        mBtnShareVideo.setBackgroundResource(data.result.share > 0 ? R.drawable.bg_daily_task_btn : R.drawable.bg_daily_task_complete_btn);
        mBtnShareVideo.setText(data.result.share > 0 ? getString(R.string.share_now) : getString(R.string.complete));
        mBtnShareVideo.setTextColor(data.result.share > 0 ? getResources().getColor(R.color.white) : getResources().getColor(R.color.color_999999));
        mBtnShareVideo.setEnabled(data.result.share > 0);
        mBtnShareVideo.setPadding(0,0,0, (int) getResources().getDimension(R.dimen.dp_5));

        mTvLikeCountRemain.setText(String.format(Constant.GET_VOTES_REMAIN_FORMAT,5 - data.result.praise, 5));
        mBtnLikeVideo.setBackgroundResource(data.result.praise > 0 ? R.drawable.bg_daily_task_btn : R.drawable.bg_daily_task_complete_btn);
        mBtnLikeVideo.setText(data.result.praise > 0 ? getString(R.string.like_now) : getString(R.string.complete));
        mBtnLikeVideo.setTextColor(data.result.praise > 0 ? getResources().getColor(R.color.white) : getResources().getColor(R.color.color_999999));
        mBtnLikeVideo.setEnabled(data.result.praise > 0);
        mBtnLikeVideo.setPadding(0,0,0, (int) getResources().getDimension(R.dimen.dp_5));

        mTvCommentCountRemain.setText(String.format(Constant.GET_VOTES_REMAIN_FORMAT,5 - data.result.comment, 5));
        mBtnCommentVideo.setBackgroundResource(data.result.comment > 0 ? R.drawable.bg_daily_task_btn : R.drawable.bg_daily_task_complete_btn);
        mBtnCommentVideo.setText(data.result.comment > 0 ? getString(R.string.comment_now) : getString(R.string.complete));
        mBtnCommentVideo.setTextColor(data.result.comment > 0 ? getResources().getColor(R.color.white) : getResources().getColor(R.color.color_999999));
        mBtnCommentVideo.setEnabled(data.result.comment > 0);
        mBtnCommentVideo.setPadding(0,0,0, (int) getResources().getDimension(R.dimen.dp_5));


    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_list_rules) {
            WebActivity.newInstance(this,getString(R.string.list_rules),WebConfig.getH5Url(WebConfig.LIST_RULES_URL));
        } else if (id == R.id.iv_daily_task_back) {
            finish();
        } else if (id == R.id.btn_invite_friends) {
            mTopicShareDialog.show(getSupportFragmentManager(),TopicShareDialog.TOPIC_VOTING, topicId + "",R.drawable.tt_icon_bangdan_mrt);
        } else if (id == R.id.btn_share_video) {
            TTVideoActUtils.exitAll();
          /*  Intent intent = new Intent(this, TTTopicListActivity.class);
            intent.putExtra(TTTopicListActivity.TOPIC_ID,topicId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);*/
        } else if (id == R.id.btn_like_video) {
            TTVideoActUtils.exitAll();
            /*Intent intent = new Intent(this, TTTopicListActivity.class);
            intent.putExtra(TTTopicListActivity.TOPIC_ID,topicId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);*/
        } else if (id == R.id.btn_comment_video) {
            TTVideoActUtils.exitAll();
           /* Intent intent = new Intent(this, TTTopicListActivity.class);
            intent.putExtra(TTTopicListActivity.TOPIC_ID,topicId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);*/
        }
    }

    @Override
    public void OnUserVote(UserVoteReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showUserVoteData(data,msg);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (userVotePresenter != null) {
            userVotePresenter.detachView();
            userVotePresenter = null;
        }
    }
}
