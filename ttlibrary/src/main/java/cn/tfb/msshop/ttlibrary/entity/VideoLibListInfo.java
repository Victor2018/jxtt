package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

/**
 * @author Xiang.bill
 * @date 2019/5/10
 * @description 视频库列表对象
 */

public class VideoLibListInfo implements Serializable {

    private List<VideoLibListItemInfo> videolibs;
    private List<VideoLibListItemTagInfo> tags;
    private int useLimit;//控制数量
    private int dybtn;//是否显示去水印按钮

    public int getDybtn() {
        return dybtn;
    }

    public void setDybtn(int dybtn) {
        this.dybtn = dybtn;
    }

    public List<VideoLibListItemInfo> getVideolibs() {
        return videolibs;
    }

    public void setVideolibs(List<VideoLibListItemInfo> videolibs) {
        this.videolibs = videolibs;
    }

    public List<VideoLibListItemTagInfo> getTags() {
        return tags;
    }

    public void setTags(List<VideoLibListItemTagInfo> tags) {
        this.tags = tags;
    }

    public int getUseLimit() {
        return useLimit;
    }

    public void setUseLimit(int useLimit) {
        this.useLimit = useLimit;
    }

    public class VideoLibListItemInfo implements Serializable {
        private int id;//视频主键Id
        private int checkStatus;//审核状态
        private int isHot;//是否是热门
        private int selectStatus;//选用状态 0 == 未选用 1 == 选用
        private int collectionClassId;//采集分类id
        private int collectionSource;//采集来源
        private int userId;//创建人id
        private String videoPath;//视频完整路径
        private String createTime;//创建时间
        private String videoPic;//视频封面
        private int videoLength;//视频长度 单位秒

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getCheckStatus() {
            return checkStatus;
        }

        public void setCheckStatus(int checkStatus) {
            this.checkStatus = checkStatus;
        }

        public int getIsHot() {
            return isHot;
        }

        public void setIsHot(int isHot) {
            this.isHot = isHot;
        }

        public int getSelectStatus() {
            return selectStatus;
        }

        public void setSelectStatus(int selectStatus) {
            this.selectStatus = selectStatus;
        }

        public int getCollectionClassId() {
            return collectionClassId;
        }

        public void setCollectionClassId(int collectionClassId) {
            this.collectionClassId = collectionClassId;
        }

        public int getCollectionSource() {
            return collectionSource;
        }

        public void setCollectionSource(int collectionSource) {
            this.collectionSource = collectionSource;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getVideoPath() {
            return videoPath;
        }

        public void setVideoPath(String videoPath) {
            this.videoPath = videoPath;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getVideoPic() {
            return videoPic;
        }

        public void setVideoPic(String videoPic) {
            this.videoPic = videoPic;
        }

        public int getVideoLength() {
            return videoLength;
        }

        public void setVideoLength(int videoLength) {
            this.videoLength = videoLength;
        }
    }

    public class VideoLibListItemTagInfo implements Serializable {
        private int id;
        private int userId;
        private String name;
        private String createTime;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }


    }
}
