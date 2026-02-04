package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;
import cn.tfb.msshop.ttlibrary.ugccommon.TCVideoFileInfo;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTChooseFile;

public interface IChooseView extends BaseView {

    void onFileResult(List<TTChooseFile> list);

}
