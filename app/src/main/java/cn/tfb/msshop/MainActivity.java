package cn.tfb.msshop;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.mvp.base.util.StatusBarUtils;

import java.util.ArrayList;

import butterknife.ButterKnife;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.fragment.SquareFragment;
import cn.tfb.msshop.ttlibrary.fragment.TouTiaoFragment;
import cn.tfb.msshop.ttlibrary.ucg.TTBGMNewActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoEditerAct;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.widget.TTTabCentreBar;

public class MainActivity extends AppCompatActivity {

    private final int[] darkTabBarIcon = {R.drawable.tt_icon_tab_home_dark,R.drawable.tt_icon_tab_home_dark, R.drawable.tt_icon_tab_sort_dark, R.drawable.tt_icon_tab_shop_cat_dark, R.drawable.tt_icon_tab_me_dark};
    private final String[] tabTitle = {"广场", "家乡头条", "商城","消息", "我的"};

    private TouTiaoFragment touTiaoFragment;

    private SquareFragment squareFragment;

    private TestFragment thirdlyFragment;

    private TestFragment fourthlyFragment;

    private TestFragment fifthFragment;

    private TTTabCentreBar mTabBar;

    private boolean SIMULATION_LEVEL = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);
        StatusBarUtils.transparencyBar(this);
        mTabBar = findViewById(R.id.tab_bar);

        mTabBar.setOnTabLoad((view, position) -> {
            ImageView iv = view.findViewById(R.id.tab_icon);
            TextView tv = view.findViewById(R.id.tab_tv);
            iv.setImageResource(darkTabBarIcon[position] );
            tv.setText(tabTitle[position]);
        });

        mTabBar.setOnTabClick(new TTTabCentreBar.onTabClick() {
            @Override
            public boolean onTabClick(View view, int position) {
                if (position>1){
                    showTestFragment(position+1);
//                    startEditer();
//                    startBGM();
                    return false;
                }else{
                    if (position == 0){
                        StatusBarUtil.setTranslucentBar(MainActivity.this,true,false);
                        showSquare();
                    }else{
                        StatusBarUtil.setTranslucentBar(MainActivity.this,true,true);
                        showTouTiaoFragment();
                    }
                }
                return false;
            }

            @Override
            public void onCentreClick(View view) {

            }
        });

        mTabBar.setTabSelector(0);
//        showTouTiaoFragment();
        showSquare();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BroadcastAction.ACTION_SWITCH_TT_MAIN);
        intentFilter.addAction(BroadcastAction.ACTION_SQUARE_USER_SUCCESS);
        intentFilter.addAction(BroadcastAction.ACTION_SQUARE_SHOP_SUCCESS);
        intentFilter.addAction(BroadcastAction.ACTION_SWITCH_TT_SQUARE);
        intentFilter.addAction(BroadcastAction.ACTION_LOGIN_SUCCESS);
        mBroadcastReceiver = new BaseBroadcastReceiver();
        // 注册广播
       registerReceiver(mBroadcastReceiver, intentFilter);
       setReceiverListener(intent -> {
           if (BroadcastAction.ACTION_SWITCH_TT_MAIN.equals(intent.getAction())){
               showTouTiaoFragment();
                if (mTabBar!=null)
                    mTabBar.setTabSelector(1);
               touTiaoFragment.setBundle(intent.getExtras());
           }else if (BroadcastAction.ACTION_SQUARE_USER_SUCCESS.equals(intent.getAction())){
               showSquare();
               //跳转用户
               ArrayList<SearchUserResultInfo> list = (ArrayList<SearchUserResultInfo>) intent.getSerializableExtra(SearchActivity2.USER_RESULT_INFOS);
               if (list != null && list.size()>0) {
                   squareFragment.showFindUserInSquareData(list);//显示搜索的用户
               }
           }else if (BroadcastAction.ACTION_SQUARE_SHOP_SUCCESS.equals(intent.getAction())){
               showSquare();
               //跳转广场店铺
               ShopDetailData shopDetailData = (ShopDetailData) intent.getSerializableExtra(SearchActivity2.SHOP_RESULT_INFO);
               if (shopDetailData!=null  && shopDetailData.canInSquareFlg == 1){
                   squareFragment.showSquareStoreInfoDlg(shopDetailData);
               }
           }else if (BroadcastAction.ACTION_SWITCH_TT_SQUARE.equals(intent.getAction())){
               showSquare();
               if (intent.getExtras()!=null)
               squareFragment.grantGiftSuccess(intent.getExtras());
           }else if (BroadcastAction.ACTION_LOGIN_SUCCESS.equals(intent.getAction()) && SIMULATION_LEVEL){
               showTestFragment(3);
           }
       });

       mTabBar.postDelayed(new Runnable() {
           @Override
           public void run() {
               if (!TTConfig.hasLogin() || !SIMULATION_LEVEL) return;
               showTestFragment(3);
           }
       },1000);
    }

    private void showTouTiaoFragment(){
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        if (touTiaoFragment == null) {
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("mainFragment");
            if (!(fragment instanceof TouTiaoFragment)) {
                touTiaoFragment = TouTiaoFragment.newInstance(false);
            }else{
                touTiaoFragment = (TouTiaoFragment) fragment;
            }
            if (!touTiaoFragment.isAdded()) {
                ft.add(R.id.content_layout, touTiaoFragment, "mainFragment");
            }
        }else{
            if (touTiaoFragment.isVisible()){
                return;
            }
        }
        if (touTiaoFragment.isVisible()) return;
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            ft.hide(fragment);
        }
        ft.show(touTiaoFragment);
        ft.commitAllowingStateLoss();
        mTabBar.setTabSelector(0);
    }

    private void showTestFragment(int index){
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        Fragment fragment = getSupportFragmentManager().findFragmentByTag("testFragment"+index);
        if (fragment == null) {
            fragment = new TestFragment();
        }
        if (!fragment.isAdded()){
            ft.add(R.id.content_layout, fragment, "testFragment"+index);
        }

        if (fragment.isVisible()) return;
        for (Fragment fr : getSupportFragmentManager().getFragments()) {
            ft.hide(fr);
        }
        ft.show(fragment);
        ft.commitAllowingStateLoss();
        mTabBar.setTabSelector(index);
    }

    private void showSquare(){
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        if (squareFragment == null) {
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("squareFragment");
            if (!(fragment instanceof SquareFragment)) {
                squareFragment = squareFragment.newInstance();
            }else{
                squareFragment = (SquareFragment) fragment;
            }
            if (!squareFragment.isAdded()) {
                ft.add(R.id.content_layout, squareFragment, "squareFragment");
            }
        }else {
            if (squareFragment.isVisible()) {
                return;
            }
        }
        if (squareFragment.isVisible()) return;
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            ft.hide(fragment);
        }
        ft.show(squareFragment);
        ft.commitAllowingStateLoss();
        mTabBar.setTabSelector(0);
    }



    private void startEditer(){
        Intent intent = new Intent(this, TTVideoEditerAct.class);
        intent.putExtra(TCConstants.VIDEO_RECORD_RESOLUTION, 2);
        intent.putExtra(TCConstants.RECORD_CONFIG_BITE_RATE, TTConstant.RECORD_VIDEO_BITRATE);
        intent.putExtra(TCConstants.VIDEO_RECORD_TYPE, TCConstants.VIDEO_RECORD_TYPE_UGC_RECORD);
        intent.putExtra(TCConstants.VIDEO_EDITER_PATH, "/sdcard/JXTT/RECORD/TTUGC_20190813_155118050.mp4");
//        intent.putExtra(TCConstants.VIDEO_RECORD_COVERPATH, result.coverPath);
        intent.putExtra(TTConstant.VIDEO_FROM_RECORD, true);
        intent.putExtra(TTConstant.EDITER_VIDEO_TYPE, TTConstant.VideoFrom.RECODE);
        startActivity(intent);
    }

    private void startBGM(){
        TTBGMNewActivity.start(this);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(mBroadcastReceiver);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    private OnReceiverCallbackListener mReceiverListener;

    /**
     * 定义一个数据更新广播接收类
     */
    private BroadcastReceiver mBroadcastReceiver;

    class BaseBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (mReceiverListener!=null) {
                mReceiverListener.receiverUpdate(intent);
            }
        }
    }


    /**
     * 实现一个广播回调监听，只有只类才能实现，用于activity之间刷新界面数据的时候用
     * @author ZH-SW-Mengyf
     * @version 1.0.0
     */
    public interface OnReceiverCallbackListener{

        /**
         * 广播刷新数据的时候使用
         * @param intent
         */
        void receiverUpdate(Intent intent);
    }

    /**
     * 设置广播回调监听
     */
    public void setReceiverListener(OnReceiverCallbackListener receiverListener) {
        this.mReceiverListener=receiverListener;
    }
}
