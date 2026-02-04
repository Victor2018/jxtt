package cn.tfb.msshop.ttlibrary.fragment;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.adapter.TTHomeTownPeopleListAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.HometownerInfo;
import cn.tfb.msshop.ttlibrary.entity.MultiPeopleEntity;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTHomeTownPeoplePresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.HometownActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHomeCircleActivity;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTHomeTownPeopleView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;
import cn.tfb.msshop.ttlibrary.widget.stickyitemdecoration.OnStickyChangeListener;
import cn.tfb.msshop.ttlibrary.widget.stickyitemdecoration.StickyHeadContainer;
import cn.tfb.msshop.ttlibrary.widget.stickyitemdecoration.StickyItemDecoration;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public class TTHomeTownPeopleFragment extends TTBaseFragment<TTHomeTownPeoplePresenterImpl> implements ITTHomeTownPeopleView,View.OnClickListener {
    private LinearLayout mLlNewMessage;
    private TextView mTvMessageSum;
    private RecyclerView mRecyclerView;
    private StickyHeadContainer mShc;
    private TextView mTvTitleName;
    private TextView mTvMore;
    private StatusLayout mStatusLayout;


    private TTHomeTownPeopleListAdapter mAdapter;

    private int stikyIndex ;
    private MessageCountBroadcastReceiver messageCountBroadcastReceiver;

    @Override
    protected void initView() {
        mLlNewMessage = mView.findViewById(R.id.ll_new_message);
        mTvMessageSum = mView.findViewById(R.id.tv_messageSum);
        mRecyclerView = mView.findViewById(R.id.recycler_view);
        mShc = mView.findViewById(R.id.shc);
        mTvTitleName = mView.findViewById(R.id.tv_title_name);
        mTvMore = mView.findViewById(R.id.tv_more);
        mStatusLayout = mView.findViewById(R.id.status_layout);

        mLlNewMessage.setOnClickListener(this);
        mTvMore.setOnClickListener(this);
        mView.findViewById(R.id.btn_town_friend).setOnClickListener(this);
        mView.findViewById(R.id.btn_work_friend).setOnClickListener(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_fragment_home_town_people_layout;
    }

    @Override
    protected TTHomeTownPeoplePresenterImpl createPresenter() {
        return new TTHomeTownPeoplePresenterImpl(this);
    }

    @Override
    protected void initData() {
        mStatusLayout.setStatus(StatusLayout.LOADING);
        if (mLlNewMessage.getParent() != null) {
            ((ViewGroup) mLlNewMessage.getParent()).removeView(mLlNewMessage);
        }
        mLlNewMessage.setVisibility(View.VISIBLE);
        mAdapter = new TTHomeTownPeopleListAdapter();
        mAdapter.addHeaderView(mLlNewMessage);

        mShc.setDataCallback(new StickyHeadContainer.DataCallback() {
            @Override
            public void onDataChange(int pos) {
                stikyIndex = pos-mAdapter.getHeaderLayoutCount();
                MultiPeopleEntity entity = mAdapter.getData().get(pos - mAdapter.getHeaderLayoutCount());
                if (entity.getItemType() == MultiPeopleEntity.TYPE_HEAD){
                    mTvTitleName.setText(entity.headName);
                }
            }
        });

        StickyItemDecoration stickyItemDecoration = new StickyItemDecoration(mShc, MultiPeopleEntity.TYPE_HEAD);
        stickyItemDecoration.setOnStickyChangeListener(new OnStickyChangeListener() {
            @Override
            public void onScrollable(int offset) {
                mShc.scrollChild(offset);
                mShc.setVisibility(View.VISIBLE);
            }

            @Override
            public void onInVisible() {
                mShc.reset();
                mShc.setVisibility(View.INVISIBLE);
            }
        });

        RvUtils.with(getActivity())
                .itemDecoration(stickyItemDecoration)
                .adapter(mAdapter).into(mRecyclerView);
        mBasePresenter.getCirclePeopleList();

        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                MultiPeopleEntity entity = mAdapter.getData().get(position);
                if (entity.getItemType() != MultiPeopleEntity.TYPE_HEAD) {
                    OtherPageActivity.intentStart(getActivity(), entity.info.userId, entity.isNearby?OtherPageActivity.SOURCE_NEARBY_HOME_TOWN_USER:OtherPageActivity.SOURCE_HOME_TOWN_USER);
                }
            }
        });

        mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                int id = view.getId();
                if (id == R.id.tv_more){
                    lookMore(position);
                }else if (id == R.id.btn_chat){
                    MultiPeopleEntity entity = mAdapter.getData().get(position);
                    if (entity.getItemType() != MultiPeopleEntity.TYPE_HEAD) {
                        addFriendOrOpenChat(entity.info,position);
                    }
                }
            }
        });
        registerMsgCountReceiver();
    }

    private void addFriendOrOpenChat(HometownerInfo info, final int position){
        if (!TTConfig.hasLogin()) {
            TTConfig.noUserLoginDo(mContext);
            return;
        }
        if (info != null) {
            if (info.imType != 1 && info.imType != 4) {
                TTConfig.intentImAct(mContext, info.mbphn, info.realName, info.headportrait);
            } else if (info.imType == 1){
                showLoading();
                TTConfig.addFriends(info.userId, info.mbphn, new TTIMListener() {
                    @Override
                    public void onImResult(boolean bool, int i, String msg) {
                        dismissLoading();
                        if (bool || i == 4) {
                            ToastUtils.show(mContext,"好友申请发送成功");
                            MultiPeopleEntity entity = mAdapter.getData().get(position);
                            if (entity.getItemType() != MultiPeopleEntity.TYPE_HEAD) {
                                mAdapter.getData().get(position).info.imType = 4;
                                mAdapter.notifyDataSetChanged();
                            }
                        }else if (i == 2){
                            TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                            dialog.show(getChildFragmentManager(), "TTAddFriendFullDialog");
                        }else{
                            ToastUtils.show(mContext,msg);
                        }
                    }
                });
            }
        }
    }

    private LoadingDialog mLoadingDialog;

    private void showLoading() {
        if (mLoadingDialog == null)
            mLoadingDialog = new LoadingDialog(getContext());
        mLoadingDialog.show();
    }

    private void dismissLoading() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }



    @Override
    public void onPeopleList(HometownCircleData data) {
        Activity ac = getActivity();
        if (ac instanceof TTHomeCircleActivity){
            ((TTHomeCircleActivity) ac).updatePeoPleNum(data.count);
        }
        mergePeopleData(data);
    }


    public void  mergePeopleData(HometownCircleData data){
        if (data == null) mStatusLayout.setStatus(StatusLayout.EMPTY);
        List<MultiPeopleEntity> list = new ArrayList<>();
        if (data.data.nearbyHomeList !=null && data.data.nearbyHomeList.size()>0){
            list.add(new MultiPeopleEntity("附近家乡人"));
            for (HometownerInfo hometownerInfo : data.data.nearbyHomeList) {
                list.add(new MultiPeopleEntity(hometownerInfo,true));
            }
        }
        if (data.data.sceneHomeList !=null && data.data.sceneHomeList.size() >0){
            list.add(new MultiPeopleEntity("到场家乡人"));
            for (HometownerInfo hometownerInfo : data.data.sceneHomeList) {
                list.add(new MultiPeopleEntity(hometownerInfo));
            }
        }

        if (list.size()>0){
            mStatusLayout.setStatus(StatusLayout.CONTENT);
            mAdapter.setNewData(list);
        }else{
            mStatusLayout.setStatus(StatusLayout.CONTENT);
        }
    }

    @Override
    public void onPeopleFail() {
        mStatusLayout.setStatus(StatusLayout.NET_ERROR);
    }

    @Override
    public void onDynamicList(List<TTTownDynamicInfo> list, boolean isMore) {

    }

    @Override
    public void onDynamicFail(boolean isMore) {

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_more){
            lookMore(stikyIndex);
        }else if (id == R.id.btn_town_friend){
            TTConfig.intentImListAct(getContext());
        }else if (id == R.id.btn_work_friend){
            TTConfig.intentImListAct(getContext());
        }else if (id == R.id.ll_new_message){
            TTConfig.intentImListAct(getContext());
        }
    }


    private void lookMore(int position){
        MultiPeopleEntity entity = mAdapter.getData().get(position);
        if ("附近家乡人".equals(entity.headName)){
            HometownActivity.intentStart(getActivity(),true);
        }else if ("到场家乡人".equals(entity.headName)){
            HometownActivity.intentStart(getActivity(),false);
        }
    }

    private void registerMsgCountReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BroadcastAction.ACTION_MSG_COUNT_ACTION);
        messageCountBroadcastReceiver = new MessageCountBroadcastReceiver();
        getContext().registerReceiver(messageCountBroadcastReceiver, intentFilter);
    }

    /**
     * 未读消息数量接受广播
     */
    public class MessageCountBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (null != intent) {
                int data = intent.getIntExtra("data", 0);
                if (data > 0) {
                    mTvMessageSum.setVisibility(View.VISIBLE);
                    mTvMessageSum.setText(data + "");
                }else{
                    mTvMessageSum.setVisibility(View.GONE);
                }
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        getContext().unregisterReceiver(messageCountBroadcastReceiver);
    }
}
