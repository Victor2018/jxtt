package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.BottomSheetLayout;

/**
 * Created by Victor on 2017/11/24.
 */

public class MyPageImagesContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_DELETE_CLICK = 1;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public TextView mTvMyPageLable,mTvPlayCount,mTvAuditErrorMsg;
    public ImageView mIvPoster,mIvRanking,mIvCollapseStatus,mIvDeleteImg;
    public LinearLayout mLlHeader;
    public BottomSheetLayout mBottomSheetLayout;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public MyPageImagesContentViewHolder(View view) {
        super(view);
        mIvPoster = view.findViewById(R.id.iv_poster);
        mIvRanking = view.findViewById(R.id.iv_ranking);
        mTvMyPageLable = view.findViewById(R.id.tv_my_page_lable);
        mTvPlayCount = view.findViewById(R.id.tv_play_count);
        mTvAuditErrorMsg = view.findViewById(R.id.tv_audit_error_msg);
        mLlHeader = view.findViewById(R.id.ll_header);
        mBottomSheetLayout = view.findViewById(R.id.bottomSheetLayout);
        mIvCollapseStatus = view.findViewById(R.id.iv_collapse_status);
        mIvDeleteImg = view.findViewById(R.id.iv_delete_img);

        mLlHeader.setOnClickListener(this);
        mBottomSheetLayout.setOnClickListener(this);
        mTvMyPageLable.setOnClickListener(this);
        mIvDeleteImg.setOnClickListener(this);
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
        } else if (id == R.id.iv_delete_img) {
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
