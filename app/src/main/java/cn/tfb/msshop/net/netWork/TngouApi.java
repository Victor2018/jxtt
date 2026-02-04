package cn.tfb.msshop.net.netWork;


import com.mvp.base.bean.RequestEntity;

import java.util.LinkedList;
import java.util.List;

import cn.tfb.msshop.module.login.entity.LoginEntity;
import cn.tfb.msshop.net.entity.JavaRequestEntity;
import cn.tfb.msshop.widget.entity.CodeAreaEntity;
import cn.tfb.msshop.widget.entity.FourLevelEntity;
import io.reactivex.Observable;
import okhttp3.RequestBody;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * by y on 2016/5/17.
 */
public interface TngouApi {

    @POST(Api.LOGIN_URL)
    Observable<RequestEntity<LoginEntity>> login(@Body RequestBody body);

    @POST(Api.GET_LOGIN_SMS_CODE_URL)
    Observable<RequestEntity> getLoginSmsCode(@Body RequestBody body);

    @POST(Api.SMSLOGIN_URL)
    Observable<RequestEntity<LoginEntity>> smsLogin(@Body RequestBody body);

    @POST(Api.LOGOUT_URL)
    Observable<RequestEntity> logout(@Body RequestBody body);


    @POST(Api.WECHAT_LOGIN_URL)
    Observable<RequestEntity<LoginEntity>> wxlogin(@Body RequestBody body);

    @POST(Api.REGISTER_URL)
    Observable<RequestEntity> register(@Body RequestBody body);

    @POST(Api.DIAN_SHOP_GET_PROVINCE_URL)
    Observable<JavaRequestEntity<LinkedList<FourLevelEntity>>> getProvince(@Body RequestBody body);

    @POST(Api.DIAN_SHOP_GET_CODE_AREA_URL)
    Observable<JavaRequestEntity<LinkedList<CodeAreaEntity>>> getCodeArea(@Body RequestBody body);

    @POST(Api.SET_HOMEADDRESS_URL)
    Observable<JavaRequestEntity> setHomeAddress(@Body RequestBody body);


    @POST(Api.STATISTICS_EVENT_URL)
    Observable<JavaRequestEntity> statisticsEventUrl(@Body RequestBody body);

    @POST(Api.SET_DETAIL_TIME_URL)
    Observable<JavaRequestEntity> setDetailTimeUrl(@Body RequestBody body);

    @POST(Api.SET_SHARE_LOG_URL)
    Observable<JavaRequestEntity> setShareLogUrl(@Body RequestBody body);


    @POST(Api.VIDEO_PUBLISH_URL)
    Observable<JavaRequestEntity> videoPublish(@Body RequestBody body);


    @POST(Api.ADD_VIDEO_LIKE_URL)
    Observable<JavaRequestEntity> addVideoLike(@Body RequestBody body);

    @POST(Api.CREATESIGNATURE_URL)
    Observable<JavaRequestEntity<String>> createSignature(@Body RequestBody body);

    @POST(Api.ADD_VIDEO_COMMENT_URL)
    Observable<JavaRequestEntity> addVideoComment(@Body RequestBody body);

    @POST(Api.VIDEO_COMMENT_LIKE_URL)
    Observable<JavaRequestEntity> videoCommentLike(@Body RequestBody body);


    @POST(Api.GETCOMPLETIONSUGGEST_URL)
    Observable<JavaRequestEntity<List<String>>> getCompletionSuggest(@Body RequestBody body);


    @POST(Api.VIDEO_DELETE_URL)
    Observable<JavaRequestEntity> videoDelete(@Body RequestBody body);


    @POST(Api.VIDEO_SHARE_URL)
    Observable<JavaRequestEntity> videoShareStatistics(@Body RequestBody body);

    @POST(Api.VIDEO_DETAIL_STATISTICS_URL)
    Observable<JavaRequestEntity> videoDetailStatistics(@Body RequestBody body);

}
