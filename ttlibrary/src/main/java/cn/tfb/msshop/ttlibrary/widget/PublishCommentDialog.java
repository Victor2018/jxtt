package cn.tfb.msshop.ttlibrary.widget;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.VideoCommentEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoReplyEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.widget.entity.CommentEvent;

/**
 * @author cjl
 * @version V1.0
 * @Title: SelectItemDialog.java
 * @Package com.inter.trade.view.dialog
 * @Description: 选项dialog
 * @date 2015年1月12日 下午9:45:15
 */

public class PublishCommentDialog extends Dialog implements View.OnClickListener, DialogInterface.OnShowListener {

    private Context mContext;
    private EditText et_comment;
    private TextView iv_send;

    private CommentEvent event;

    public PublishCommentDialog(Context context) {
        super(context, R.style.BottomInputDialog);
        mContext = context;
        init(context);
    }

    private void init(Context context) {
        setCanceledOnTouchOutside(true);
        View view = View.inflate(context, R.layout.tt_widget_publish_comment_dialog,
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
        setEvent();
    }

    public void setData(CommentEvent event){
        this.event = event;
        if (event.type == CommentEvent.TYPE_ADD_REPLY||event.type == CommentEvent.TYPE_ADD_REPLY_SECOND){
            et_comment.setHint(String.format("回复%s",event.toUserName));
        }else{
            et_comment.setHint("留下你的精彩评论吧");
        }
    }

    private void init(View view) {
        et_comment = view.findViewById(R.id.et_comment);
        iv_send = view.findViewById(R.id.iv_send);
//        EdUtils.setDisableEmoji(et_comment);

    }

    private void setEvent() {
        et_comment.requestFocus();
        iv_send.setOnClickListener(this);
        setOnKeyListener(new OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialogInterface, int keyCode, KeyEvent keyEvent) {
                if (keyCode == KeyEvent.KEYCODE_BACK && keyEvent.getRepeatCount() == 0)
                    cancel();
                return false;
            }
        });
        setOnShowListener(this);
    }

    public void onClick(View view) {
        if (TextUtils.isEmpty(et_comment.getText().toString().trim())) {
            PromptHelper.showToast(mContext, "请输入评论内容");
            return;
        }

        if (event.type == CommentEvent.TYPE_ADD_COMMENT) {
            addVideoComment();
        }else if (event.type == CommentEvent.TYPE_ADD_REPLY||event.type == CommentEvent.TYPE_ADD_REPLY_SECOND){
            addReply();
        }
    }


    @Override
    public void onShow(DialogInterface dialogInterface) {

    }

    private void addVideoComment() {
        Map params = new HashMap();
        params.put("videoId", event.videoId);
        params.put("content", et_comment.getText().toString());
        params.put("userId", TTConfig.getUserId());
        params.put("username",TTConfig.getUserName());
        params.put("location",LocationUtil.getInstance().getLocation());
        params.put("businessType",event.businessType);
        NetWorkRequest.addVideoComment(mContext, params, new IResponseListener<VideoCommentEntity>() {
            @Override
            public void onSuccess(VideoCommentEntity entity) {
//                PromptHelper.showToast(mContext, "评论");
                et_comment.setText("");
                event.commentEntity = entity;
                EventBus.getDefault().post(event);
                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                LogUtils.e(retMsg+"  code:"+retCode);
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    private void addReply(){
        Map params = new HashMap();
        params.put("videoId", event.videoId);
        params.put("content", et_comment.getText().toString());
        params.put("userId", TTConfig.getUserId());
        params.put("fCommentId",event.fromCommentId);
        if (event.type == CommentEvent.TYPE_ADD_REPLY_SECOND) {
            params.put("toCommentId", event.toCommentId);
            params.put("toUserId", event.toUserId);
        }
        params.put("location",LocationUtil.getInstance().getLocation());
        NetWorkRequest.addVideoCommentReply(mContext, params, new IResponseListener<VideoReplyEntity>() {
            @Override
            public void onSuccess(VideoReplyEntity o) {
                et_comment.setText("");
                if (o!=null) {
                    event.entity = o;
                    EventBus.getDefault().post(event);
                }

                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                LogUtils.e(retMsg+"  code:"+retCode);
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }
}
