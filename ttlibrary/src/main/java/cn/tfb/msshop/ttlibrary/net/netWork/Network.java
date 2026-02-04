package cn.tfb.msshop.ttlibrary.net.netWork;


import android.util.Log;

import com.mvp.base.util.Logger;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.tfb.msshop.ttlibrary.BuildConfig;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.net.encryanddecry.HmacAttributes;
import cn.tfb.msshop.ttlibrary.net.factory.EDConverterFactory;
import cn.tfb.msshop.ttlibrary.util.CipherUtils;
import okhttp3.Cache;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import okio.Buffer;
import retrofit2.CallAdapter;
import retrofit2.Converter;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * by y on 2016/4/28.
 */
public class Network {
    private static String TAG = "Network";
    private static TngouApi tngouApi;
    private static final Converter.Factory gsonConverterFactory = GsonConverterFactory.create();
    private static final CallAdapter.Factory rxJavaCallAdapterFactory = RxJava2CallAdapterFactory.create();
    private static final Cache mCache = new Cache(new File("", "HttpCache"), 1024 * 1024 * 16);

    public synchronized static TngouApi getTngouApi() {
        if (tngouApi == null) {
            tngouApi = getRetrofit().create(TngouApi.class);
        }
        return tngouApi;
    }


    private static Retrofit getRetrofit() {
        return new Retrofit.Builder()
                .client(getOkHttpClient())
                .baseUrl("https://mall.dg-mall.com/mall-api/")
                .addConverterFactory(EDConverterFactory.create())
//                .addConverterFactory(gsonConverterFactory)
                .addCallAdapterFactory(rxJavaCallAdapterFactory)
                .build();
    }

    private static OkHttpClient getOkHttpClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder().
                connectTimeout(30, TimeUnit.SECONDS).
                writeTimeout(30, TimeUnit.SECONDS).
                readTimeout(30, TimeUnit.SECONDS).
                retryOnConnectionFailure(false).
                cache(mCache).
                cookieJar(new CookieJar() {
                    private final HashMap<HttpUrl, List<Cookie>> cookieStore = new HashMap<HttpUrl, List<Cookie>>();
                    @Override
                    public void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
                        cookieStore.put(url, cookies);
                    }

                    @Override
                    public List<Cookie> loadForRequest(HttpUrl url) {
                        List<Cookie> cookies = cookieStore.get(url);
                        return cookies != null ? cookies : new ArrayList<Cookie>();
                    }
                });
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {
            @Override
            public void log(String message) {
                Log.e(TAG, "OkHttp====message " + message);
            }
        });
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        builder.addInterceptor(interceptor);
//        builder.addInterceptor(new HttpBaseParamsLoggingInterceptor());
        builder.addNetworkInterceptor(new EncryptionInterceptor());
        return builder.build();
    }

    static class EncryptionInterceptor implements Interceptor {

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            RequestBody oldBody = request.body();
            Buffer buffer = new Buffer();
            oldBody.writeTo(buffer);
            String strOldBody = buffer.readUtf8();
            MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
            String strNewBody = null;
            try {
                strNewBody = CipherUtils.Encrypt(strOldBody);
            } catch (Exception e) {
                e.printStackTrace();
            }
            RequestBody body = RequestBody.create(mediaType, strNewBody);
            String userId = "";
            String userName = "";
            String agentId = "";
            String agentLevel = "";
            String loginToken = "";
            if (TTConfig.getUserId() != null) {
                userId = TTConfig.getUserId();
                userName = TTConfig.getUserName();
                agentId = TTConfig.getAgentId();
                agentLevel = TTConfig.getAgentLevel();
                loginToken = TTConfig.getUserLoginToken();
            }
            request = request.newBuilder()
                    .header("Content-Type", body.contentType().toString())
                    .header("Content-Length", String.valueOf(body.contentLength()))
                    .addHeader("userId", userId)
                    .addHeader("userName", userName)
                    .addHeader("agentId", agentId)
                    .addHeader("agentLevel", agentLevel)
                    .addHeader("loginToken", loginToken)
                    .addHeader("appName", "dgmall")
                    .addHeader("appVersion", BuildConfig.VERSION_NAME)
                    .addHeader("systemType", "Android")
                    .addHeader(HmacAttributes.X_HMAC_AUTH_VERSION, BuildConfig.VERSION_NAME)
                    .method(request.method(), body)
                    .build();
            Logger.getInstance().Logi("header:" + request.headers().toString());
            return chain.proceed(request);
        }
    }

    static class HttpBaseParamsLoggingInterceptor implements Interceptor{

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            Request.Builder requestBuilder = request.newBuilder();
            if (TTConfig.getUserId() != null) {
                request = requestBuilder
                        .addHeader("userId", TTConfig.getUserId())
                        .addHeader("userName", TTConfig.getUserName())
                        .addHeader("agentId", TTConfig.getAgentId())
                        .addHeader("agentLevel", TTConfig.getAgentLevel())
                        .addHeader("loginrToken", TTConfig.getUserLoginToken())
                        .build();
            }
            return chain.proceed(request);
        }

        private static String bodyToString(final RequestBody request){
            try {
                final RequestBody copy = request;
                final Buffer buffer = new Buffer();
                if(copy != null)
                    copy.writeTo(buffer);
                else
                    return "";
                return buffer.readUtf8();
            }
            catch (final IOException e) {
                return "did not work";
            }
        }
    }

    public static MultipartBody.Part prepareFilePart(String partName, String path) {
        File file = new File(path);
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        return MultipartBody.Part.createFormData(partName, file.getName(), requestFile);
    }
}
