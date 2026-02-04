package cn.tfb.msshop.util.dokit;

import android.content.Context;

import com.didichuxing.doraemonkit.kit.Category;
import com.didichuxing.doraemonkit.kit.IKit;

import cn.tfb.msshop.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;

/**
 * @author AJY
 * @date 2019/11/27
 * @description
 */
public class WebKit implements IKit {
    @Override
    public int getCategory() {
        return Category.BIZ;
    }

    @Override
    public int getName() {
        return R.string.tt_tcml_h5;
    }

    @Override
    public int getIcon() {
        return R.mipmap.ic_launcher;
    }

    @Override
    public void onClick(Context context) {
        if (!TTConfig.hasLogin()){
            ToastUtils.show(context,"请先登录");
        }else {
            WebActivity2.newInstance(context,"特产名录","http://192.168.11.159:9528/main?token="+TTConfig.getUserLoginToken()+"&userId="+TTConfig.getUserId()+"&userName="+TTConfig.getUserName());
        }
    }

    @Override
    public void onAppInit(Context context) {

    }
}
