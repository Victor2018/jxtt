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

public class VideoChooseFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = "VideoChooseFragment";
    private RecyclerView mRecyclerView;
    private TCVideoEditerListAdapter mAdapter;
    private boolean mLoad;
    private boolean reload;
    private Button mBtnImport;
    private Button mBtnFastImport;

    private boolean isFirstLoad = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(cn.tfb.msshop.ttlibrary.R.layout.ugc_fragment_video_edit, null);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initView();
        isFirstLoad = true;
    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getUserVisibleHint()){
            loadVideoList();
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isFirstLoad && isVisibleToUser){
            loadVideoList();
        }
    }

    private void initView() {
        mBtnImport = (Button) getView().findViewById(cn.tfb.msshop.ttlibrary.R.id.btn_import);
        mBtnImport.setOnClickListener(this);
        mBtnFastImport = (Button) getView().findViewById(cn.tfb.msshop.ttlibrary.R.id.btn_fast_import);
        mBtnFastImport.setOnClickListener(this);

        mRecyclerView = (RecyclerView) getView().findViewById(cn.tfb.msshop.ttlibrary.R.id.recycler_view);
        mRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 4));
        mAdapter = new TCVideoEditerListAdapter(getActivity(),TCVideoEditerListAdapter.TYPE_CHOOS_VIDEO);
        mRecyclerView.setAdapter(mAdapter);
    }

    public void loadVideoList() {
        isFirstLoad = false;
        if (getActivity() == null) {
            reload = true;
            return;
        }
        ArrayList<TCVideoFileInfo> fileInfoArrayList = TCVideoEditerMgr.getAllVideo(getActivity());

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
        boolean needProcessVideo = false;
        if (v.getId() == cn.tfb.msshop.ttlibrary.R.id.btn_fast_import) {
            needProcessVideo = false;
        } else if (v.getId() == cn.tfb.msshop.ttlibrary.R.id.btn_import) {
            needProcessVideo = true;
        }
        doSelect(needProcessVideo);
    }

    public void doSelect(boolean needProcessVideo) {
        Intent intent = new Intent(getActivity(), TCVideoPreprocessActivity.class);
        ArrayList<TCVideoFileInfo> list = mAdapter.getInOrderMultiSelected();
        if (list == null && list.size()<1) {
            MToast.show(getContext(),"请选择视频文件");
            return;
        }
        TCVideoFileInfo fileInfo = list.get(0);
        if (TCVideoEditUtil.isVideoDamaged(fileInfo)) {
            TCVideoEditUtil.showErrorDialog(getActivity(), "该视频文件已经损坏");
            return;
        }

        File file = new File(fileInfo.getFilePath());
        if (!file.exists()) {
            TCVideoEditUtil.showErrorDialog(getActivity(), "选择的文件不存在");
            return;
        }

//        if ((fileInfo.getDuration() / 1000) < 3) {
//            TCVideoEditUtil.showErrorDialog(getActivity(), "该视频文件已经损坏");
//            return;
//        }

        intent.putExtra(TCConstants.VIDEO_EDITER_IMPORT, needProcessVideo);
        intent.putExtra(TCConstants.VIDEO_EDITER_PATH, fileInfo.getFilePath());
        startActivity(intent);
        getActivity().finish();
    }
}
