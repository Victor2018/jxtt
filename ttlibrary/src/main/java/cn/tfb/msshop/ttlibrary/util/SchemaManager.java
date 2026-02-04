package cn.tfb.msshop.ttlibrary.util;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;

import cn.tfb.msshop.ttlibrary.ui.MyLevelActivity;
import cn.tfb.msshop.ttlibrary.ui.WebActivity;

/**
 * schema跳转模块
 */
public class SchemaManager {
    private static String TAG = "SchemaManager";

    /**
     * 用户等级页面
     */
    public static final String DOMAIN_APP_INDEX = "toAppIndex";
    public static final String DOMAIN_USER_GRADE = "toUserGrade";


    /**
     * 打开外部地址
     */
    public static final String DOMAIN_OPEN_URL = "openurl";


    /**
     * 当前界面传入
     *
     * @param ctx
     * @param uri
     */
    public static void dispatchSchema(Activity ctx, Uri uri) {
        Log.e(TAG,"dispatchSchema()-uri = " + uri);
        if (uri == null)
            return;
        final String domain = uri.getAuthority();
        try {
            switch (domain) {
                case DOMAIN_APP_INDEX:
//                    String source = uri.getQueryParameter("source");
                    //用户等级页面
//                    if ("userGrade".equals(source)) {
                        TTVideoActUtils.exitAll();
//                    }
                    break;
                case DOMAIN_USER_GRADE:
                    MyLevelActivity.intentStart(ctx);
                    break;
                case DOMAIN_OPEN_URL:
                    //打开浏览器
                    schemaWeb(ctx, uri,"");
                    break;
            }
        } catch (UnsupportedOperationException e) {
            e.printStackTrace();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    /**
     * 从App内部点击进入
     *
     * @param uri
     */

    private static void schemaWeb(Context context,Uri uri,String title) {
        String url = uri.getQueryParameter("url");
        if (TextUtils.isEmpty(url))
            return;
        WebActivity.newInstance(context,title,url);
    }


}
