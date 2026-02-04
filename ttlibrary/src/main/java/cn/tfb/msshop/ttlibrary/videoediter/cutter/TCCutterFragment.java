package cn.tfb.msshop.ttlibrary.videoediter.cutter;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.R;
import com.tencent.ugc.TXVideoEditer;

import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerActivity;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.RangeSliderViewContainer;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressController;

/**
 * Created by hans on 2017/11/6.
 * <p>
 * 视频裁剪的Fragment
 */
public class TCCutterFragment extends Fragment {

    private static final String TAG = "TCCuterFragment";
    private TextView mTvTip;
    private VideoProgressController mActivityVideoProgressController;

    private long mVideoDuration;
    private TCVideoEditerWrapper wrapper;
    private TXVideoEditer mTXVideoEditer;
    private RangeSliderViewContainer mCutterRangeSliderView;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.ugc_fragment_cutter, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        wrapper = TCVideoEditerWrapper.getInstance();
        mTXVideoEditer = wrapper.getEditer();
        mVideoDuration = wrapper.getTXVideoInfo().duration;
        mActivityVideoProgressController = ((TCVideoEditerActivity) getActivity()).getVideoProgressViewController();
        initViews(view);
    }

    private void initViews(View view) {
        mTvTip = (TextView) view.findViewById(R.id.cutter_tv_tip);
        int a = (int) (mVideoDuration/1000);
        if (a>30) a =30;
        mTvTip.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ",String.valueOf(a) ,formatDuration(0), formatDuration(a)));
        initRangeSlider();
    }

    private void initRangeSlider() {
        mCutterRangeSliderView = new RangeSliderViewContainer(getActivity());
        mCutterRangeSliderView.init(mActivityVideoProgressController, 0, mVideoDuration, mVideoDuration>(30*1000)?(30*1000):mVideoDuration);
        mCutterRangeSliderView.setDurationChangeListener(mOnDurationChangeListener);
        mActivityVideoProgressController.addRangeSliderView(mCutterRangeSliderView);
    }


    private RangeSliderViewContainer.OnDurationChangeListener mOnDurationChangeListener = new RangeSliderViewContainer.OnDurationChangeListener() {
        @Override
        public void onDurationChange(long startTime, long endTime) {
            if (mTXVideoEditer != null) {
                mTXVideoEditer.setCutFromTime(startTime, endTime);
            }
            int a = (int) ((endTime-startTime)/1000);
            mTvTip.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ",String.valueOf(a) ,formatDuration(startTime), formatDuration(endTime)));
            TCVideoEditerWrapper.getInstance().setCutterStartTime(startTime, endTime);
        }
    };


    private String formatDuration(long durationMs){
        if (durationMs%1000>500)durationMs+=500;
        return TCUtils.duration(durationMs);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mTXVideoEditer = null;
    }
}
