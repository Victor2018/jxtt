package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.DateUtil;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.widget.LoopView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: DateTimePickerDlg.java
 * Author: Victor
 * Date: 2019/9/23 9:13
 * Description:
 * -----------------------------------------------------------------
 */
public class DateTimePickerDlg extends AbsBottomDialog implements View.OnClickListener {
    private String TAG = "DateTimePickerDlg";

    private ImageView mIvClose;
    private LoopView mDatePicker,mHourPicker,mMinutePicker;
    private TextView mTvConfirm;

    public static SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private OnDateSelectListener mOnDateSelectListener;

    private List<String> dateList = new ArrayList();
    private List<String> hourList = new ArrayList();
    private List<String> minList = new ArrayList();

    private int datePos = 0;
    private int hourPos = 0;
    private int minPos = 0;

    private static final int DEFAULT_MIN_YEAR = 1900;
    private int minYear = DEFAULT_MIN_YEAR;
    private int maxYear = Calendar.getInstance().get(Calendar.YEAR)+1;

    public DateTimePickerDlg(Context context) {
        super(context);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 9 / 10;
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_date_time_picker;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
        initData();
    }

    protected void initialize() {
        mIvClose = findViewById(R.id.iv_close);
        mDatePicker = findViewById(R.id.picker_date);
        mHourPicker = findViewById(R.id.picker_hour);
        mMinutePicker = findViewById(R.id.picker_minute);
        mTvConfirm = findViewById(R.id.tv_confirm);

        mIvClose.setOnClickListener(this);
        mTvConfirm.setOnClickListener(this);

        mDatePicker.setLoopListener(new LoopView.LoopScrollListener() {
            @Override
            public void onItemSelect(int item) {
                datePos = item;
                initHourPicker();
                initMinPicker();
            }
        });
        mHourPicker.setLoopListener(new LoopView.LoopScrollListener() {
            @Override
            public void onItemSelect(int item) {
                hourPos = item;
                initMinPicker();
            }
        });
        mMinutePicker.setLoopListener(new LoopView.LoopScrollListener() {
            @Override
            public void onItemSelect(int item) {
                minPos = item;
                Loger.e(TAG,"minPos = " + minPos);
            }
        });

    }

    private void initData() {
        initDatePicker();
        initHourPicker();
        initMinPicker();
    }

    private void initDatePicker () {
        //设置日期view
        if (dateList != null) {
            dateList.clear();
        }
        String today = DateUtil.getDateOfToday();
        String tomorrow = DateUtil.getDateOfTomorrow();
        String afterTomorrow = DateUtil.getDateAfterTomorrow();

        dateList.add(today);
        dateList.add(tomorrow);
        dateList.add(afterTomorrow);

        mDatePicker.setDataList(dateList);
        mDatePicker.setInitPosition(datePos);
    }

    private void initHourPicker () {
        Loger.e(TAG,"initHourPicker()......");
        if (hourList != null) {
            hourList.clear();
        }
        int startHourIndex = 0;
        hourPos = DateUtil.getHour();
        if (datePos == 0) {
            startHourIndex = DateUtil.getHour();
            if (DateUtil.getMinute() + 5 > 50) {
                startHourIndex += 1;
            }
        }
        for (int i=startHourIndex;i<24;i++) {
            if (i <10) {
                hourList.add("0" + i + "点");
            } else {
                hourList.add(i + "点");
            }
        }

        for (int i=0;i<hourList.size();i++) {
            String strH = hourList.get(i).replace("点","");
            int h = Integer.parseInt(strH);
            if (h == DateUtil.getHour()) {
                hourPos = i;
                break;
            }
        }


        mHourPicker.setDataList(hourList);
        if (DateUtil.getMinute() + 5 > 50) {
            hourPos = 0;
        }
        Loger.e(TAG,"initHourPicker()-hourPos = " + hourPos);
        mHourPicker.setInitPosition(hourPos);
    }

    private void initMinPicker () {
        if (minList != null) {
            minList.clear();
        }
        int min = DateUtil.getMinute() + 5;

        int startIndex = 0;

        if (datePos == 0 && hourPos == 0) {
            startIndex = min % 10 == 0 ? min/10 : min/10 + 1;
            Loger.e(TAG,"initMinPicker-startIndex = " + startIndex);
            if (startIndex >= 6) {
                minList.add("00分");
            }
        }

        //此时小时已经去掉了第一个时间所以分钟从0开始
        if (min > 50) {
            minList.clear();
            startIndex = 0;
        }

        for (int i=startIndex;i<6;i++) {
            if (i == 0) {
                minList.add("00分");
            } else {
                minList.add((i* 10) + "分");
            }
        }
        mMinutePicker.setDataList(minList);


        minPos = min % 10 == 0 ? min/10 : min/10 + 1;
        if (min < 10) {
            minPos = 0;
        }
        if (min > 50) {
            minPos = 0;
        }
        if (hourPos == 0) {
            minPos = 0;
        }
        Loger.e(TAG,"initMinPicker-minPos = " + minPos);
        mMinutePicker.setInitPosition(minPos);
    }

    private String getSelectDate (boolean isDate) {
        String date = "";
        if (datePos == 0) {
            date = "今天";
        } else if (datePos == 1) {
            date = DateUtil.getTomorrowDate();
        } else if (datePos == 2) {
            date = DateUtil.getAfterTomorrowDate();
        }
        date += hourList.get(hourPos).replace("点","") + ":";
        Loger.e(TAG,"getSelectDate-minPos = " + minPos);
        String min = minList.get(minPos).replace("分","");

        date += min;
        Loger.e(TAG,"getSelectDate-date = " + date);

        String year = DateUtil.getYear() + "";
        String month = String.valueOf(DateUtil.getMonth());
        String day = String.valueOf(DateUtil.getDay() + datePos);

        String dateStr = year + "-" + month + "-" + day + " " + hourList.get(hourPos).replace("点","") + ":" + min;
        Loger.e(TAG,"getSelectDate-dateStr = " + dateStr);
        String parmDate = DateUtil.transDate(dateStr,"yyyy-MM-dd HH:mm","yyyyMMddHHmmss");
        return isDate ? parmDate : date;
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.tv_confirm) {
            if (mOnDateSelectListener != null) {
                mOnDateSelectListener.OnDateSelect(getSelectDate(false),getSelectDate(true));
            }
            dismiss();
        }
    }

    @Override
    public void onDestroy() {

    }

    public void setOnDateSelectListener(OnDateSelectListener listener){
        mOnDateSelectListener = listener;
    }

    public interface OnDateSelectListener{
        void OnDateSelect(String dateTimeText,String date);
    }

}
