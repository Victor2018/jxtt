package cn.tfb.msshop.ttlibrary.entity;

import android.os.Parcel;
import android.os.Parcelable;

public class TTChooseFile implements Parcelable {
    public static final int FILE_TYPE_VIDEO = 0;
    public static final int FILE_TYPE_PICTURE = 1;

    public int fileId;
    public String filePath;
    public String fileName;
    public String thumbPath;
    public long duration;

    public long time;
    public boolean checked;

    public int fileType = FILE_TYPE_VIDEO;

    public TTChooseFile() {
    }

    public TTChooseFile(String filePath, String fileName, int fileType,long time) {
        this.filePath = filePath;
        this.fileName = fileName;
        this.fileType = fileType;
        this.time = time;
    }

    public TTChooseFile(String filePath, String fileName, long duration,long time) {
        this.filePath = filePath;
        this.fileName = fileName;
        this.duration = duration;
        this.time = time;
    }

    @Override
    public String toString() {
        return "TCVideoFileInfo{" +
                "fileId=" + fileId +
                ", filePath='" + filePath + '\'' +
                ", fileName='" + fileName + '\'' +
                ", thumbPath='" + thumbPath + '\'' +
                ", duration=" + duration +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.fileId);
        dest.writeString(this.filePath);
        dest.writeString(this.fileName);
        dest.writeString(this.thumbPath);
        dest.writeLong(this.duration);
        dest.writeLong(this.time);
        dest.writeByte(this.checked ? (byte) 1 : (byte) 0);
        dest.writeInt(this.fileType);
    }

    protected TTChooseFile(Parcel in) {
        this.fileId = in.readInt();
        this.filePath = in.readString();
        this.fileName = in.readString();
        this.thumbPath = in.readString();
        this.duration = in.readLong();
        this.time = in.readLong();
        this.checked = in.readByte() != 0;
        this.fileType = in.readInt();
    }

    public static final Parcelable.Creator<TTChooseFile> CREATOR = new Parcelable.Creator<TTChooseFile>() {
        @Override
        public TTChooseFile createFromParcel(Parcel source) {
            return new TTChooseFile(source);
        }

        @Override
        public TTChooseFile[] newArray(int size) {
            return new TTChooseFile[size];
        }
    };
}
