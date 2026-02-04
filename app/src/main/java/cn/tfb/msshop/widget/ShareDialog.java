package cn.tfb.msshop.widget;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

import com.mvp.base.util.UmengEventUtils;

import java.io.File;

import butterknife.ButterKnife;
import butterknife.OnClick;
import cn.tfb.msshop.R;
import cn.tfb.msshop.util.ShareUtil;

/**
 * @author cjl
 * @version V1.0
 * @Title: SelectItemDialog.java
 * @Package com.inter.trade.view.dialog
 * @Description: 选项dialog
 * @date 2015年1月12日 下午9:45:15
 */

public class ShareDialog extends Dialog {

    private Context mContext;
    String title;
    String desc;
    String url;
    String pic;
    File file;
    private CallBack callBack;
    private OnShareListener onShareListener;

    public void setOnShareListener(OnShareListener onShareListener) {
        this.onShareListener = onShareListener;
    }

    public ShareDialog(Context context, final String title, final String desc, final String url, final String pic) {
        super(context, R.style.BottomDialog);
        mContext = context;
        this.title = title;
        this.desc = desc;
        this.url = url;
        this.pic = pic;
        init(context);
    }

    public interface CallBack {
        void onClickItem(int index);
    }

    public ShareDialog(Context context, final String title, final String desc, final String url, final String pic, CallBack callBack) {
        this(context,title,desc,url,pic);
        this.callBack = callBack;
    }


    public ShareDialog(Context context, String title, File file) {
        super(context, R.style.BottomDialog);
        mContext = context;
        this.title = title;
        this.file = file;
        init(context);
    }

    private void init(Context context) {
        setCanceledOnTouchOutside(true);
        View view = View.inflate(context, R.layout.tt_video_widget_share_dialog,
                null);
        setContentView(view);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        params.width = context.getResources().getDisplayMetrics().widthPixels;
        view.setLayoutParams(params);
        setCanceledOnTouchOutside(true);
        getWindow().setGravity(Gravity.BOTTOM);
        getWindow().setWindowAnimations(R.style.BottomDialog_Animation);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        init(view);
    }

    private void init(View view) {
        ButterKnife.bind(this, view);
    }

    @OnClick({R.id.ll_wx, R.id.ll_wx_moment, R.id.ll_qq, R.id.iv_close})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.ll_wx:
                if(callBack != null) {
                    callBack.onClickItem(1);
                }
                UmengEventUtils.onClick(mContext, "share_wechat_friend_click");
                if (file != null) {
                    ShareUtil.shareToWeChat(mContext, true, title, file);
                    break;
                }
                ShareUtil.shareToWeChat(mContext, true, title, desc, url, pic);
                if (onShareListener != null) {
                    onShareListener.onClickShare();
                }
                break;
            case R.id.ll_wx_moment:
                if(callBack != null) {
                    callBack.onClickItem(0);
                }
                UmengEventUtils.onClick(mContext, "share_wechat_click");
                if (file != null) {
                    ShareUtil.shareToWeChat(mContext, false, title, file);
                    break;
                }
                ShareUtil.shareToWeChat(mContext, false, title, desc, url, pic);
                if (onShareListener != null) {
                    onShareListener.onClickShare();
                }
                break;
            case R.id.ll_qq:
                if(callBack != null) {
                    callBack.onClickItem(2);
                }
                UmengEventUtils.onClick(mContext, "share_qq_click");
                if (file != null) {
                    ShareUtil.shareToQQ(mContext, file.getAbsolutePath());
                    break;
                }
                ShareUtil.shareToQQ(mContext, title, desc, url, pic);
                if (onShareListener != null) {
                    onShareListener.onClickShare();
                }
                break;
            case R.id.iv_close:
                break;
        }

        dismiss();
    }

    public interface OnShareListener {
        void onClickShare();
    }
}
