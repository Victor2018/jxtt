package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.BottomSheetLayout;
import cn.tfb.msshop.ttlibrary.widget.UMExpandLayout;

/**
 * Created by Victor on 2017/11/24.
 */

public class MyPageVideoContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_DELETE_CLICK = 1;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public TextView mTvMyPageLable,mTvPlayCount,mTvAuditErrorMsg;
    public ImageView mIvPoster,mIvRanking,mIvCollapseStatus,mIvDeleteVideo,mIvVideoBindStatus;
    public LinearLayout mLlHeader;
    public BottomSheetLayout mBottomSheetLayout;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public MyPageVideoContentViewHolder(View view) {
        super(view);
        mIvPoster = view.findViewById(R.id.iv_poster);
        mIvRanking = view.findViewById(R.id.iv_ranking);
        mTvMyPageLable = view.findViewById(R.id.tv_my_page_lable);
        mTvPlayCount = view.findViewById(R.id.tv_mypage_play_count);
        mTvAuditErrorMsg = view.findViewById(R.id.tv_audit_error_msg);
        mLlHeader = view.findViewById(R.id.ll_header);
        mBottomSheetLayout = view.findViewById(R.id.bottomSheetLayout);
        mIvCollapseStatus = view.findViewById(R.id.iv_collapse_status);
        mIvDeleteVideo = view.findViewById(R.id.iv_delete_video);
        mIvVideoBindStatus = view.findViewById(R.id.iv_video_bind_status);
        mLlHeader.setOnClickListener(this);
        mBottomSheetLayout.setOnClickListener(this);
        mIvDeleteVideo.setOnClickListener(this);
        view.setOnClickListener(this);

        mBottomSheetLayout.setOnProgressListener(new BottomSheetLayout.OnProgressListener() {
            @Override
            public void onProgress(float progress) {
                mIvCollapseStatus.setRotation(-180 * progress);
            }
        });
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.ll_header) {
            mBottomSheetLayout.toggle();
        } else if (id == R.id.iv_delete_video) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_DELETE_CLICK);
            }
        } else {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_CLICK);
            }
        }
    }


}
