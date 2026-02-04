package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.AnnouncementData;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;

/**
 * @author AJY
 * @date 2019/10/21
 * @description
 */
public class TTNoticeActivity extends BaseActivity {
    private ImageView mIvBack;
    private TextView mTvTitle;
    private TextView mTvDate;
    private TextView mTvContext;
    private AnnouncementData data;

    public static void start(Context context,AnnouncementData data) {
        Intent starter = new Intent(context, TTNoticeActivity.class);
        starter.putExtra("data",data);
        context.startActivity(starter);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_notice_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        mIvBack = findViewById(R.id.iv_back);
        mTvTitle = findViewById(R.id.tv_title);
        mTvDate = findViewById(R.id.tv_date);
        mTvContext = findViewById(R.id.tv_context);
        mIvBack.setOnClickListener(this);
        data = (AnnouncementData) getIntent().getSerializableExtra("data");
        if (data == null){
            finish();
            return;
        }
        mTvTitle.setText(data.name);
        mTvContext.setText(data.content);
        mTvDate.setText(data.startTimeText);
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
        if (id == R.id.iv_back){
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }
}
