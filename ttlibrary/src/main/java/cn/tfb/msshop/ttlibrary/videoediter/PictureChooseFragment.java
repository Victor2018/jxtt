package cn.tfb.msshop.ttlibrary.videoediter;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.common.view.MToast;
import cn.tfb.msshop.ttlibrary.ugccommon.TCVideoEditUtil;
import cn.tfb.msshop.ttlibrary.ugccommon.TCVideoEditerListAdapter;
import cn.tfb.msshop.ttlibrary.ugccommon.TCVideoEditerMgr;
import cn.tfb.msshop.ttlibrary.ugccommon.TCVideoFileInfo;

import java.io.File;
import java.util.ArrayList;

/**
 * Created by liyuejiao on 2018/6/14.
 */

public class PictureChooseFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = "VideoChooseFragment";
    private RecyclerView mRecyclerView;
    private TCVideoEditerListAdapter mAdapter;
    private Button mBtnOk;
    private boolean reload;

    private boolean isFirst = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(cn.tfb.msshop.ttlibrary.R.layout.ugc_fragment_picture_edit, null);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        initView();
       isFirst = true;
    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getUserVisibleHint()){
            loadPictureList();
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isFirst && isVisibleToUser){
            loadPictureList();
        }
    }

    private void initView() {
        mBtnOk = (Button) getView().findViewById(cn.tfb.msshop.ttlibrary.R.id.btn_ok);
        mBtnOk.setOnClickListener(this);

        mRecyclerView = (RecyclerView) getView().findViewById(cn.tfb.msshop.ttlibrary.R.id.recycler_view);
        mRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 4));
        mAdapter = new TCVideoEditerListAdapter(getActivity(),TCVideoEditerListAdapter.TYPE_CHOOS_PIC);
        mRecyclerView.setAdapter(mAdapter);
    }

    public void loadPictureList() {

        if (getActivity() == null) {
            reload = true;
            return;
        }
        ArrayList<TCVideoFileInfo> fileInfoArrayList = TCVideoEditerMgr.getAllPictrue(getActivity());

        Message msg = new Message();
        msg.obj = fileInfoArrayList;
        mMainHandler.sendMessage(msg);
    }

    private Handler mMainHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            ArrayList<TCVideoFileInfo> fileInfoArrayList = (ArrayList<TCVideoFileInfo>) msg.obj;
            mAdapter.addAll(fileInfoArrayList);
        }
    };

    @Override
    public void onClick(View v) {
        if (v.getId() == cn.tfb.msshop.ttlibrary.R.id.btn_ok) {
            doSelect();
        }
    }

    public void doSelect() {
        Intent intent = new Intent(getActivity(), TCVideoEditerActivity.class);
        ArrayList<TCVideoFileInfo> pictureList = mAdapter.getInOrderMultiSelected();
        if (pictureList == null || pictureList.size() == 0) {
            MToast.show(getActivity(), "请选择三张以上图片");
            return;
        }
        if (pictureList.size() < 3) {
            MToast.show(getActivity(), "必须选择三张以上图片");
            return;
        }
        ArrayList picturePathList = new ArrayList();
        for (TCVideoFileInfo info : pictureList) {
            File file = new File(info.getFilePath());
            if (!file.exists()) {
                TCVideoEditUtil.showErrorDialog(getActivity(), "选择的文件不存在");
                return;
            }
            picturePathList.add(info.getFilePath());
        }
        intent.putExtra(TCConstants.INTENT_KEY_MULTI_PIC_CHOOSE, true);
        intent.putStringArrayListExtra(TCConstants.INTENT_KEY_MULTI_PIC_LIST, picturePathList);
        startActivity(intent);
        getActivity().finish();
    }

}
