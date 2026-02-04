package cn.tfb.msshop.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import com.mvp.base.listener.ISelectItemListener;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.R;
import cn.tfb.msshop.widget.ShareDialog;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/5/9)
 */

public class ShareUtil {

    public static void share(final Context context, final String title, final String desc, final String url, final String pic) {
        ShareDialog dialog = new ShareDialog(context, title, desc, url, pic);
        dialog.show();
    }
    public static void share(final Context context, final String title, final String desc, final String url, final String pic, ShareDialog.CallBack callBack) {
        ShareDialog dialog = new ShareDialog(context, title, desc, url, pic,callBack);
        dialog.show();
    }

    public static void shareFile(final Context context, final String title, File file) {
        ShareDialog dialog = new ShareDialog(context, title, file);
        dialog.show();
    }

    public static void shareToWeChat(final Context context, final boolean isToWechat, final String title, final String desc, final String url, final String pic) {
        if (WechatHelper.get(context).checkWXAppISInstalled()) {
            new Thread(new Runnable() {

                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    WechatHelper.get(context).sendwebpage(
                            title,
                            desc,
                            url,
                            pic,
                            isToWechat);
                }
            }).start();
        } else {
            List<String> items = new ArrayList<String>();
            items.add("立即前往下载");
            PromptHelper.showSelectItemDialog(context,
                    "检测到你的手机还没有安装微信,是否现在安装?", items, true,
                    new ISelectItemListener() {

                        @Override
                        public void onSelectItem(String value, int position) {
                            // TODO Auto-generated method stub
                            Uri uri = Uri
                                    .parse("market://details?provinceid=com.tencent.mm");
                            Intent it = new Intent(Intent.ACTION_VIEW, uri);
                            context.startActivity(it);
                        }
                    });
        }
    }

    public static void shareToQQ(Context context, String title, String desc, String url, String pic) {
        QQHelper.getInstance(context).share(
                url,
                title,
                pic,
                desc, null);
    }

    public static void shareToQQ(final Context context, String filePath) {
        if (QQHelper.getInstance(context).isQQClientAvailable(context)) {
            QQHelper.getInstance(context).shareImg(filePath, null);
        } else {
            PromptHelper.showTipDialog(context, "", "您没有安装QQ客户端", "前往下载", "取消", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (view.getId() == R.id.dialog_btn_sure) {
                        // TODO Auto-generated method stub
                        Uri uri = Uri.parse("market://details?id=com.tencent.qq");
                        Intent it = new Intent(Intent.ACTION_VIEW, uri);
                        context.startActivity(it);
                    }
                }
            });
        }
    }

    public static void shareToWeChat(final Context context, final boolean isToWechat, String title, File file) {
        WechatHelper wechatUtils = WechatHelper.get(context);
        if (!wechatUtils.checkWXAppISInstalled()) {
            List<String> items = new ArrayList<String>();
            items.add("立即前往下载");
            PromptHelper.showSelectItemDialog(context,
                    "检测到你的手机还没有安装微信,是否现在安装?",
                    items, true, new ISelectItemListener() {

                        @Override
                        public void onSelectItem(String value, int position) {
                            Uri uri = Uri
                                    .parse("market://details?provinceid=com.tencent.mm");
                            Intent it = new Intent(Intent.ACTION_VIEW, uri);
                            context.startActivity(it);
                        }
                    });
            return;
        }

        WechatHelper
                .get(context)
                .sendCustomImageReq(
                        title,
                        file,
                        isToWechat);
    }
}
