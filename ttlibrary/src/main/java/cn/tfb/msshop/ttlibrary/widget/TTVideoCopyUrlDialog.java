package cn.tfb.msshop.ttlibrary.widget;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.support.v4.app.FragmentManager;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.CopyVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.TTWechatHelper;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;

/**
 * @author AJY
 * @date 2019/11/19
 * @description
 */
public class TTVideoCopyUrlDialog<T> extends BaseDialog implements View.OnClickListener {

    private T info;

    private int type;

    private String url;
    private ImageView mBtnClose;
    private TextView mTvTitle;
    private TextView mTvUrl;
    private TextView mBtnCopy;
    private ControlDrawableTextView mTvWechat;
    private ControlDrawableTextView mTvMoments;
    private ControlDrawableTextView mTvQq;


    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_copy_video_url_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        setCancelable(false);
        mBtnClose = view.findViewById(R.id.btn_close);
        mTvTitle = view.findViewById(R.id.tv_title);
        mTvUrl = view.findViewById(R.id.tv_url);
        mBtnCopy = view.findViewById(R.id.btn_copy);
        mTvWechat = view.findViewById(R.id.tv_wechat);
        mTvMoments = view.findViewById(R.id.tv_moments);
        mTvQq = view.findViewById(R.id.tv_qq);


        mBtnClose.setOnClickListener(this);
        mBtnCopy.setOnClickListener(this);
        mTvWechat.setOnClickListener(this);
        mTvMoments.setOnClickListener(this);
        mTvQq.setOnClickListener(this);

        String title = "";
        if (info instanceof TTVideoInfo) {
            title = ((TTVideoInfo) info).getVideoExplain();
            if (title.length()>20) title = title.substring(20)+"...";
        }
        mTvTitle.setText(String.format(getString(R.string.tt_string_video_url_copy_title), title));
        mTvUrl.setText(String.format(getString(R.string.tt_string_video_url_copy_url),url));
    }

    @Override
    public void setLayoutParams(WindowManager.LayoutParams lp) {
        lp.width = (int) (ScreenUtil.getScreenWidth() * 76.1F / 100);
    }

    public void show(FragmentManager manager, T info, String url){
        if (info instanceof TTVideoInfo) {
//            this.videoInfo = (TTVideoInfo) info;
            this.type = TTVideoShareDialog.TYPE_VIDEO;
        }else if (info instanceof TTPhotoInfo){
//            this.photoInfo = (TTPhotoInfo) info;
            this.type = TTVideoShareDialog.TYPE_PHOTO;
        }
        this.info = info;
        this.url = url;
        super.show(manager,"TTVideoCopyUrlDialog");
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_close){
            dismiss();
        }else if (id == R.id.btn_copy){
            copySuccess();
        }else if (id == R.id.tv_wechat){
            TTWechatHelper.get(getContext()).sendText(getShareString(),true);
        }else if (id == R.id.tv_moments){
            TTWechatHelper.get(getContext()).sendText(getShareString(),false);
        }else if (id == R.id.tv_qq){
            startQQ();
        }
    }

    public void copySuccess(){
        StringBuilder builder = new StringBuilder();
        ClipboardManager systemService = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (systemService != null) {
            systemService.setPrimaryClip(ClipData.newPlainText("", getShareString()));
            PromptHelper.showToast(getContext(), "复制成功");
        }
    }

    private String getShareString(){
        return String.valueOf(mTvTitle.getText()) + "\n" + "---------------------------" + "\n" + mTvUrl.getText();
    }

    private void startQQ(){
        try{
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "分享");
            intent.putExtra(Intent.EXTRA_TEXT,getShareString());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setComponent(new ComponentName("com.tencent.mobileqq","com.tencent.mobileqq.activity.JumpActivity"));
            startActivity(intent);
        }catch (Exception e){
            PromptHelper.showToast(getContext(), "您需要安装QQ客户端");
        }
    }
}
