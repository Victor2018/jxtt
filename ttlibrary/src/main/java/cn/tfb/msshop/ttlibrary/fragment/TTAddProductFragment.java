package cn.tfb.msshop.ttlibrary.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.mvp.base.activity.ActivityManager;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.victor.okhttp.library.annotation.OnClick;

import org.w3c.dom.Text;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTProductAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TTProductServiceAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseFragment;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTAddProductPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.ProductAdditionActivity;
import cn.tfb.msshop.ttlibrary.ui.ProductTitleEditingActivity;
import cn.tfb.msshop.ttlibrary.ui.TTPublishActivity;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.ui.dialog.GoMallTipDialog;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTAddProductView;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

/**
 * @author AJY
 * @date 2019/10/18
 * @description
 */
public class TTAddProductFragment extends TTBaseFragment<TTAddProductPresenterImpl> implements ITTAddProductView, View.OnClickListener {
    public static final int TYPE_HOT = 0;
    public static final int TYPE_SERVICE = 1;
    public static final int TYPE_COLLECT = 2;
    private static final String KEY_TYPE_NAME = "key_type";
    private static final String KEY_SOURCE_NAME = "key_add_type"; //来源
    private int type;   //fragment加载数据类型
    private int source; //来源
    private SmartRefreshLayout mSmartRefresh;
    private RecyclerView mRecyclerView;
    private TTProductAdapter mAdapter;
    private TTProductServiceAdapter serviceAdapter;
    private TextView mTvGoMall;
    private StatusLayout mStatusLayout;

    public static TTAddProductFragment newInstance(int type, int source) {
        Bundle args = new Bundle();
        args.putInt(KEY_TYPE_NAME, type);
        args.putInt(KEY_SOURCE_NAME, source);
        TTAddProductFragment fragment = new TTAddProductFragment();
        fragment.setArguments(args);
        return fragment;
    }

    public int getType() {
        return type;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_fragment_add_product_layout;
    }


    @Override
    protected void initView() {
        if (getArguments() != null) {
            type = getArguments().getInt(KEY_TYPE_NAME, 0);
            source = getArguments().getInt(KEY_SOURCE_NAME, 0);
        }
        mStatusLayout = mView.findViewById(R.id.status_layout);
        mSmartRefresh = mView.findViewById(R.id.smart_refresh);
        mRecyclerView = mView.findViewById(R.id.recycler_view);
        mTvGoMall = mView.findViewById(R.id.tv_go_mall);

        mTvGoMall.setOnClickListener(this);
    }

    @Override
    protected TTAddProductPresenterImpl createPresenter() {
        return new TTAddProductPresenterImpl(this);
    }

    @Override
    protected void initData() {
        if (type == TYPE_HOT) {
            initRecycler();
        }
    }


    @Override
    protected void lazyInitData() {
        if (type != TYPE_HOT) {
            initRecycler();
        }
    }

    private void initRecycler() {
        if (type == TYPE_SERVICE) {
            serviceAdapter = new TTProductServiceAdapter(mRecyclerView);
            serviceAdapter.setEnableLoadMore(true);
            serviceAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                @Override
                public void onLoadMoreRequested() {
                    loadData(true);
                }
            }, mRecyclerView);
            serviceAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    ServiceInfo serviceInfo = serviceAdapter.getData().get(position);
                    if (null != serviceInfo && source != ProductAdditionActivity.TYPE_SOURCE_PUBLISH_VIDEO) {
                        TTConfig.openWebView(mActivity, TTNetWork.urlAddUserLoginInfo(serviceInfo.serviceUrl));
                    }
                }
            });
            serviceAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                    int id = view.getId();
                    if (id == R.id.tv_add) {
                        if (source != ProductAdditionActivity.TYPE_SOURCE_SHOW_WINDOW) {
                            ProductTitleEditingActivity.intentStart(getActivity(), serviceAdapter.getItem(position));
                        } else {
                            DataObservable.getInstance().setData(serviceAdapter.getItem(position));
                            if (getActivity() != null) {
                                getActivity().finish();
                            }
                        }
                    }
                }
            });
            RvUtils.with(getContext()).adapter(serviceAdapter).into(mRecyclerView);
        } else {
            mAdapter = new TTProductAdapter(mRecyclerView);
            mAdapter.setEnableLoadMore(true);
            mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                @Override
                public void onLoadMoreRequested() {
                    loadData(true);
                }
            }, mRecyclerView);
            mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    ProductInfo info = mAdapter.getData().get(position);
                    if (null != info && source != ProductAdditionActivity.TYPE_SOURCE_PUBLISH_VIDEO) {
                        TTConfig.openProductDetailPage(getContext(),info.mprodId,info.productId,null);
                    }
                }
            });
            mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                    int id = view.getId();
                    if (id == R.id.tv_add) {
                        if (source != ProductAdditionActivity.TYPE_SOURCE_SHOW_WINDOW) {
                            ProductTitleEditingActivity.intentStart(getActivity(), mAdapter.getItem(position));
                        } else {
                            DataObservable.getInstance().setData(mAdapter.getItem(position));
                            if (getActivity() != null) {
                                getActivity().finish();
                            }
                        }
                    }
                }
            });
            RvUtils.with(getContext()).adapter(mAdapter).into(mRecyclerView);
        }
        mSmartRefresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                loadData(false);
            }
        });
        View view = mView.findViewById(R.id.go_mall_layout);
        if (view.getParent() != null) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
        if (type == TYPE_COLLECT) {
            view.setVisibility(View.VISIBLE);
            mAdapter.addHeaderView(view);
            mAdapter.setLoadMoreView(new LoadMoreView() {
                @Override
                public int getLayoutId() {
                    return R.layout.view_map_video_load_more;
                }

                @Override
                protected int getLoadingViewId() {
                    return R.id.load_more_loading_view;
                }

                @Override
                protected int getLoadFailViewId() {
                    return R.id.load_more_load_fail_view;
                }

                @Override
                protected int getLoadEndViewId() {
                    return R.id.load_more_load_end_view;
                }
            });
            mStatusLayout.getEmptyViewChild(R.id.empty_btn).setOnClickListener(this);
        } else {
            if (type == TYPE_SERVICE) {
                mStatusLayout.setEmptyView(R.layout.view_empty_service);
            } else {
                mStatusLayout.getEmptyViewChild(R.id.empty_btn).setVisibility(View.GONE);
                ((TextView) mStatusLayout.getEmptyViewChild(R.id.empty_tv)).setText("暂无可添加商品");
            }
        }
        mStatusLayout.setStatus(StatusLayout.LOADING);
        loadData(false);
    }

    private void loadData(boolean isMore) {
        if (type == TYPE_COLLECT) {
            if (mBasePresenter != null)
                mBasePresenter.getCollectList(isMore);
        } else if (type == TYPE_HOT) {
            if (mBasePresenter != null)
                mBasePresenter.getHotList(isMore);
        } else if (type == TYPE_SERVICE) {
            mBasePresenter.getServiceList(isMore);
        }
    }

    @Override
    public void getProductListSuccess(List<ProductInfo> list, boolean isMore) {
        if (!isMore) {
            mSmartRefresh.finishRefresh(true);
            if (list != null && list.size() > 0) {
                mStatusLayout.setStatus(StatusLayout.CONTENT);
            } else {
                mStatusLayout.setStatus(StatusLayout.EMPTY);
            }
        }
        if (mAdapter != null) {
            BrvahUtils.setData(mAdapter, list, isMore, mBasePresenter.getPageSize());
        }
    }

    @Override
    public void getProductListFail(String msg, boolean isMore) {
        if (mAdapter != null) {
            if (isMore) {
                mAdapter.loadMoreFail();
            } else {
                mSmartRefresh.finishRefresh(false);
                mStatusLayout.setStatus(StatusLayout.NET_ERROR);
            }
        }
    }

    @Override
    public void getServiceListSuccess(ListEntity<ServiceInfo> list, boolean isMore) {
        if (!isMore) {
            mSmartRefresh.finishRefresh(true);
            if (list != null && list.data != null && list.data.size() > 0) {
                mStatusLayout.setStatus(StatusLayout.CONTENT);
            } else {
                mStatusLayout.setStatus(StatusLayout.EMPTY);
            }
        }
        if (serviceAdapter != null && list != null) {
            BrvahUtils.setData(serviceAdapter, list.data, isMore, mBasePresenter.getPageSize());
        }
    }

    @Override
    public void getServiceListFail(String msg, boolean isMore) {
        if (mAdapter != null) {
            if (isMore) {
                mAdapter.loadMoreFail();
            } else {
                mSmartRefresh.finishRefresh(false);
                mStatusLayout.setStatus(StatusLayout.NET_ERROR);
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_go_mall) {
            goMall();
        } else if (id == R.id.empty_btn) {
            goMall();
        }
    }

    //    GoMallTipDialog goMallTipDialog;
    private void goMall() {
//        goMallTipDialog = new GoMallTipDialog();
//        goMallTipDialog.setConfirmClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                DataObservable.getInstance().setData(TTPublishActivity.ABANDON_PUBLISH);
//                getContext().sendBroadcast(new Intent("switch.main.action"));
//                goMallTipDialog.dismiss();
//                try {
//                    Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
//                    ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
//                } catch (ClassNotFoundException e) {
//                    e.printStackTrace();
//                    TTVideoActUtils.exitAll();
//                }
//            }
//        });
//        goMallTipDialog.show(getChildFragmentManager(),"GoMallTipDlg");
        if (source != ProductAdditionActivity.TYPE_SOURCE_SHOW_WINDOW) {
            final TTMsgDialog unFollowConfirmDialog = new TTMsgDialog()
                    .setMsg(getString(R.string.tt_string_go_mall_collect));
            unFollowConfirmDialog.setConfirmClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startMall();
                    unFollowConfirmDialog.dismiss();
                }
            });
            unFollowConfirmDialog.show(getChildFragmentManager(), "GoMallTipDlg");
        } else {
            startMall();
        }
    }

    private void startMall() {
        DataObservable.getInstance().setData(TTPublishActivity.ABANDON_PUBLISH);
        TTConfig.openMallMain(getContext());

    }
}
