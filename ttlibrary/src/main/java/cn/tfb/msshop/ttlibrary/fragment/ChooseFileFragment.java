package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
import android.media.MediaMetadataRetriever;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.mvp.base.fragment.BaseFragment;

import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.common.view.MToast;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTVideoEditerImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoEditerAct;
import cn.tfb.msshop.ttlibrary.ugccommon.TCVideoEditUtil;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.adapter.TTChooseFileAdapter;
import cn.tfb.msshop.ttlibrary.entity.TTChooseFile;
import cn.tfb.msshop.ttlibrary.presenter.IChoosePresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.ChooseFilePresenterImpl;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.view.IChooseView;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;
import cn.tfb.msshop.ttlibrary.widget.entity.TTChoosEvent;

public class ChooseFileFragment extends BaseFragment<IChoosePresenter> implements IChooseView {

    private static final String KEY_NAME = "choose_type";


    RecyclerView recyclerView;
    ProgressActivity progressLayout;

    private TTChooseFileAdapter mAdapter;

    private boolean isFirst = true;

    private int type = ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO;

    private TTConstant.VideoFrom videoFrom;


    private boolean hasLoad;


    public static ChooseFileFragment newInstance(int type, TTConstant.VideoFrom videoFrom) {
        Bundle args = new Bundle();
        ChooseFileFragment fragment = new ChooseFileFragment();
        args.putInt(KEY_NAME, type);
        args.putSerializable(TTConstant.EDITER_VIDEO_TYPE,videoFrom);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        type = getArguments().getInt(KEY_NAME, ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO);
        videoFrom = (TTConstant.VideoFrom) getArguments().getSerializable(TTConstant.EDITER_VIDEO_TYPE);
        if (videoFrom == null) videoFrom = TTConstant.VideoFrom.RECODE;
        Log.e("videoFrom",videoFrom.getExplain());
    }

    @Override
    protected void initView() {
        recyclerView = mView.findViewById(R.id.recycler_view);
        progressLayout = mView.findViewById(R.id.progress_layout);
        mAdapter = new TTChooseFileAdapter(type);
        RvUtils.with(getContext())
                .gridLayout(4)
                .adapter(mAdapter)
                .into(recyclerView);
        ((SimpleItemAnimator) recyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        recyclerView.addOnItemTouchListener(new OnItemClickListener() {
            @Override
            public void onSimpleItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (type == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO){
                    mAdapter.selector(position);
                    if (mAdapter.getSelectorSize()>0)
                        doSelect();
                }else {
                    mAdapter.selector(position);
                }
            }
        });
        progressLayout.showLoading();
        isFirst = true;
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isFirst) {
            isFirst = false;
            if (mBasePresenter != null) {
                mBasePresenter.getFileList();
            } else hasLoad = true;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_fragment_recycler_layout;
    }

    @Override
    protected IChoosePresenter createPresenter() {
        return new ChooseFilePresenterImpl(this, type);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        if (hasLoad) {
            hasLoad = !hasLoad;
            mBasePresenter.getFileList();
        }
    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void onFileResult(List<TTChooseFile> list) {
        mAdapter.setNewData(list);
        if (list == null || list.size() < 1) {
            progressLayout.showEmpty(null, null, "暂无数据");
        } else {
            progressLayout.showContent();
        }
    }

    public void getSelectSize() {
        EventBus.getDefault().post(new TTChoosEvent(type, mAdapter.getSelectorSize()));
    }

    public void doSelect() {
        Intent intent;

        List<TTChooseFile> pictureList = mAdapter.getSelectorList();
        if (pictureList == null || pictureList.size() == 0) {
            if (type == ChooseFilePresenterImpl.TYPE_CHOOSE_PIC) {
                MToast.show(getActivity(), "请选择三张以上图片");
            } else {
                MToast.show(getContext(), "请选择视频文件");
            }
            return;
        }
        if (pictureList.size() < 3 && type == ChooseFilePresenterImpl.TYPE_CHOOSE_PIC) {
            MToast.show(getActivity(), "必须选择三张以上图片");
            return;
        }

        ArrayList<String> picturePathList = new ArrayList<>();

        for (TTChooseFile info : pictureList) {
            File file = new File(info.filePath);
            if (!file.exists()) {
                TCVideoEditUtil.showErrorDialog(getActivity(), "选择的文件不存在");
                return;
            }

            if (type == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO && isVideoDamaged(info)) {
                TCVideoEditUtil.showErrorDialog(getActivity(), "该视频文件已经损坏");
                return;
            }
            picturePathList.add(info.filePath);
        }
        if (type == ChooseFilePresenterImpl.TYPE_CHOOSE_PIC) {
//            intent = new Intent(getActivity(), TTVideoEditerActivity.class);
            intent = new Intent(getActivity(), TTVideoEditerAct.class);
            intent.putExtra(TCConstants.INTENT_KEY_MULTI_PIC_CHOOSE, true);
            intent.putStringArrayListExtra(TCConstants.INTENT_KEY_MULTI_PIC_LIST, picturePathList);
            intent.putExtra(TTConstant.EDITER_VIDEO_TYPE,videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE?TTConstant.VideoFrom.SEND_GIFT_IMG:TTConstant.VideoFrom.IMG_LIST);
        } else {
//            intent = new Intent(getActivity(), TTVideoPreprocessActivity.class);
            intent = new Intent(getActivity(), TTVideoEditerAct.class);
            intent.putExtra(TCConstants.VIDEO_EDITER_IMPORT, true);
            intent.putExtra(TCConstants.VIDEO_EDITER_PATH, picturePathList.get(0));
            intent.putExtra(TTConstant.EDITER_VIDEO_TYPE,videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE?TTConstant.VideoFrom.SEND_GIFT_VIDEO:TTConstant.VideoFrom.VIDEO_LIST);
        }
        startActivity(intent);
//        getActivity().finish();
    }

    public boolean isVideoDamaged(TTChooseFile info) {
        if (info.duration == 0) {
            //数据库获取到的时间为0，使用Retriever再次确认是否损坏
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            try {
                retriever.setDataSource(info.filePath);
            } catch (Exception e) {
                return true;//无法正常打开，也是错误
            }
            String duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            retriever.release();
            if (TextUtils.isEmpty(duration))
                return true;
            return Integer.valueOf(duration) == 0;
        }
        return false;
    }
}
