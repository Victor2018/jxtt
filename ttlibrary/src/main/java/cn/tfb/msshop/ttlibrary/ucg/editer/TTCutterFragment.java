package cn.tfb.msshop.ttlibrary.ucg.editer;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.RangeSliderViewContainer;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressController;
import com.tencent.ugc.TXVideoEditer;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoEditerActivity;

/**
 * Created by hans on 2017/11/6.
 * <p>
 * 视频裁剪的Fragment
 */
public class TTCutterFragment extends Fragment {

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
        return inflater.inflate(R.layout.tt_fragment_cutter, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        wrapper = TCVideoEditerWrapper.getInstance();
        mTXVideoEditer = wrapper.getEditer();
        mVideoDuration = wrapper.getTXVideoInfo().duration;
        mActivityVideoProgressController = ((TTVideoEditerActivity) getActivity()).getVideoProgressViewController();
        initViews(view);
    }

    private void initViews(View view) {
        mTvTip = (TextView) view.findViewById(R.id.cutter_tv_tip);
        long a = mVideoDuration;
        if (a>30*1000) a =30*1000;
        mTvTip.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ",String.valueOf(formatVideoLength(a)) ,formatDuration(0), formatDuration(a)));
        initRangeSlider();
    }

    private void initRangeSlider() {
        mCutterRangeSliderView = new RangeSliderViewContainer(getActivity());
        mCutterRangeSliderView.init(mActivityVideoProgressController, 0, mVideoDuration, mVideoDuration>TTConstant.MAX_RECORD_TIME ? TTConstant.MAX_RECORD_TIME :mVideoDuration);
        mCutterRangeSliderView.setDurationChangeListener(mOnDurationChangeListener);
        mActivityVideoProgressController.addRangeSliderView(mCutterRangeSliderView);
    }

    private RangeSliderViewContainer.OnDurationChangeListener mOnDurationChangeListener = new RangeSliderViewContainer.OnDurationChangeListener() {
        @Override
        public void onDurationChange(long startTime, long endTime) {
            if (mTXVideoEditer != null) {
                mTXVideoEditer.setCutFromTime(startTime, endTime);
            }
            mTvTip.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ",String.valueOf(formatVideoLength(endTime-startTime)) ,formatDuration(startTime), formatDuration(endTime)));
            TCVideoEditerWrapper.getInstance().setCutterStartTime(startTime, endTime);
        }
    };

    private String formatDuration(long durationMs){
        if (durationMs%1000>500)durationMs+=500;
        return TCUtils.duration(durationMs);
    }

    private int formatVideoLength(long ms){
        if (ms%1000>500) return (int) (ms/1000)+1;
        return (int) (ms/1000);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mTXVideoEditer = null;
    }
}
