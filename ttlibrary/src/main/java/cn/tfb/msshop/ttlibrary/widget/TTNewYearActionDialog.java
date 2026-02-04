package cn.tfb.msshop.ttlibrary.widget;

import android.support.annotation.Nullable;
import android.support.constraint.ConstraintLayout;
import android.support.v4.app.FragmentManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTDanmakuInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SoftKeyBoardUtils;

/**
 * @author AJY
 * @date 2019/12/10
 * @description
 */
public class TTNewYearActionDialog extends BaseDialog implements View.OnClickListener {
    private ImageView mUserPic;
    private ImageView mUserPicAdorn;
    private EditText mEtContent;
    private Button mBtnSend;
    private RecyclerView mRecyclerView;
    private ConstraintLayout rootLayout;
    private TextView mTvRvTitle;
    SoftKeyBoardUtils.SoftKeyBoardListener listener;

    MyAdornAdapter mAdapter;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_new_year_action_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setGravity(Gravity.BOTTOM);
        setAnimations(R.style.BottomDialogAnimShow);
        mUserPic = view.findViewById(R.id.usre_pic);
        mUserPicAdorn = view.findViewById(R.id.user_pic_adorn);
        mEtContent = view.findViewById(R.id.et_content);
        mBtnSend = view.findViewById(R.id.btn_send);
        mRecyclerView = view.findViewById(R.id.recycler_view);
        rootLayout = view.findViewById(R.id.root_layout);
        mTvRvTitle = view.findViewById(R.id.tv_rv_title);
        mBtnSend.setOnClickListener(this);
        mEtContent.setOnClickListener(this);
        mUserPicAdorn.setOnClickListener(this);
        mEtContent.requestFocus();
        if (TTConfig.userAccount != null)
            Glide.with(getContext()).load(TTConfig.userAccount == null?"":TTConfig.userAccount.getUserLog())
                    .placeholder(R.mipmap.tt_icon_base_user_pic)
                    .error(R.mipmap.tt_icon_base_user_pic)
                    .transform(new GlideCircleTransform(getContext()))
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(mUserPic);

        listener = SoftKeyBoardUtils.softKeyboardListener(getActivity(), new SoftKeyBoardUtils.SoftKeyBoardListener.OnSoftKeyBoardChangeInterface() {
            @Override
            public void keyBoardShow(int height) {
                hideRv();
            }

            @Override
            public void keyBoardHide(int height) {
                showRv();
                mEtContent.requestFocus();
            }
        });
    }

    public void hideRv(){
        mTvRvTitle.setVisibility(View.GONE);
        mRecyclerView.setVisibility(View.GONE);
    }

    public void showRv(){
        mTvRvTitle.setVisibility(View.VISIBLE);
        mRecyclerView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_send){
            if (TextUtils.isEmpty(mEtContent.getText())){
                PromptHelper.showToast(getContext(),"还没有输入祝福语哦");
                return;
            }
            SoftKeyBoardUtils.inputMethodService(mEtContent,false);
            mEtContent.requestFocus();
            sendDanmaku();
        }else if (id == R.id.et_content){
            hideRv();
        }else if (id == R.id.user_pic_adorn){
            SoftKeyBoardUtils.inputMethodService(mEtContent,false);
            mEtContent.requestFocus();
        }
    }

    @Override
    public void show(FragmentManager manager, String tag) {
        getAdornList();
        super.show(manager, tag);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listener !=null){
            listener.clear();
            listener = null;
        }
    }

    private void getAdornList(){
        Map map = new HashMap();
        map.put("type",2);
        NetWorkRequest.getPasterList(TTConfig.getApplication(), map, new IResponseListener<ListEntity<TTVideoPasterInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoPasterInfo> entity) {
                if (entity!=null)
                setRecyclerData(entity.data);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    private void setRecyclerData(List<TTVideoPasterInfo> list){
        mAdapter= new MyAdornAdapter(list);
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                mAdapter.select(i);
                setAdorn(mAdapter.getSelectPaster());
            }
        });
        RvUtils.with(getContext()).gridLayout(5)
                .itemDecoration(new GridSpacingItemDecoration(5,ScreenUtil.dip2px(12),true))
                .enableItemAnim(false)
                .adapter(mAdapter).into(mRecyclerView);
        if (list!=null && list.size()>0){
            setAdorn(list.get(0));
        }
    }


    private void setAdorn(TTVideoPasterInfo info){
        GlideUtils.load(getContext(),info.pasterUrl,mUserPicAdorn);
    }


    private void sendDanmaku(){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("ownerId",TTConfig.getUserId());
        map.put("ownerName",TTConfig.getUserName());
        map.put("headUrl",TTConfig.userAccount.getUserLog());
        if (mAdapter!=null && mAdapter.getSelectPaster() !=null)
        map.put("pasterUrl",mAdapter.getSelectPaster().pasterUrl);
        map.put("content",mEtContent.getText().toString());
        map.put("handle",1);
        map.put("pid",0);
        NetWorkRequest.sendDanmaku(getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object object) {
                PromptHelper.showToast(getContext(),"发送成功");
                TTDanmakuInfo info = new TTDanmakuInfo();
                info.content = mEtContent.getText().toString();
                info.headUrl = TTConfig.userAccount.getUserLog();
                if (mAdapter.getSelectPaster()!=null)
                    info.pasterUrl = mAdapter.getSelectPaster().pasterUrl;
                if (onSendDanmakuListener != null)
                    onSendDanmakuListener.onSendDanmaku(info);
                mEtContent.setText("");
                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }


    private OnSendDanmakuListener onSendDanmakuListener;

    public void setOnSendDanmakuListener(OnSendDanmakuListener onSendDanmakuListener) {
        this.onSendDanmakuListener = onSendDanmakuListener;
    }

    public interface OnSendDanmakuListener{
        void onSendDanmaku(TTDanmakuInfo info);
    }


    public static class MyAdornAdapter extends BaseQuickAdapter<TTVideoPasterInfo,BaseViewHolder>{

        int select = 0;

        public MyAdornAdapter(@Nullable List<TTVideoPasterInfo> data) {
                super(R.layout.tt_item_new_year_adorn_layout, data);
        }

        @Override
        protected void convert(BaseViewHolder holder, TTVideoPasterInfo info) {
            Glide.with(mContext).load(TTConfig.userAccount == null?"":TTConfig.userAccount.getUserLog())
                    .placeholder(R.mipmap.tt_icon_base_user_pic)
                    .error(R.mipmap.tt_icon_base_user_pic)
                    .transform(new GlideCircleTransform(mContext))
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into((ImageView) holder.getView(R.id.iv_pic));

            Glide.with(mContext).load(info.pasterUrl)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into((ImageView) holder.getView(R.id.iv_pic_adorn));
            holder.getView(R.id.rl_bg).setSelected(select == holder.getLayoutPosition());
        }

        public void select(int position){
            if (select == position) return;
            int old = select;
            this.select = position;
            notifyDataSetChanged();
        }

        public int getSelect(){
            return select;
        }

        public TTVideoPasterInfo getSelectPaster(){
            return getData().get(select);
        }
    }
}
