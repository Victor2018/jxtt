package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.fragment.SquareFragment;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;

public class SquareActivity extends BaseActivity<BasePresenter> {
    private String TAG = "SquareActivity";

    private SquareFragment mSquareFragment;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_square;
    }

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, SquareActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void switchFragment(SquareFragment fragment) {
        if (mSquareFragment == null || !fragment.getClass().getName().equals(mSquareFragment.getClass().getName())) {
            getSupportFragmentManager().beginTransaction().replace(R.id.container, fragment).commit();
            mSquareFragment = fragment;
        }
    }


    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        switchFragment(SquareFragment.newInstance());
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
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
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (mSquareFragment != null) {
            mSquareFragment.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

}
