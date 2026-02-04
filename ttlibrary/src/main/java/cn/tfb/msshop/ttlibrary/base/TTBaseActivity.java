package cn.tfb.msshop.ttlibrary.base;

import android.os.Bundle;
import android.text.TextUtils;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.util.ActivityUtil;

import cn.tfb.msshop.ttlibrary.util.ActManager;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;

/**
 * @author AJY
 * @date 2019/3/25
 * @description
 */
public abstract class TTBaseActivity<T extends BasePresenter> extends BaseActivity<T> {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!TextUtils.isEmpty(getPAGE()) && AutoAddPointPath()){
            PointPathListManage.addPath(this,getPAGE());
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (AutoAddPointPath() && !TextUtils.isEmpty(getPAGE())){
            PointPathListManage.removePath(this);
        }
    }


    public String getPAGE(){
        return  "default";
    }

    public boolean AutoAddPointPath(){
        return true;
    }
}
