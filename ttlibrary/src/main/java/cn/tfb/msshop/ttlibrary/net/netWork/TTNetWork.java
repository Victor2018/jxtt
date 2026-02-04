package cn.tfb.msshop.ttlibrary.net.netWork;

import android.icu.text.UFormat;
import android.net.Uri;
import android.util.Log;

import org.greenrobot.greendao.annotation.Id;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import cn.tfb.msshop.ttlibrary.BuildConfig;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.net.encryanddecry.HmacAttributes;
import okhttp3.Cache;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.Headers;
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

public class TTNetWork {
    private static String TAG = "Network";
    private static TngouApi tngouApi;
    private static final Converter.Factory gsonConverterFactory = GsonConverterFactory.create();
    private static final CallAdapter.Factory rxJavaCallAdapterFactory = RxJava2CallAdapterFactory.create();
    private static final Cache mCache = new Cache(new File("", "HttpCache"), 1024 * 1024 * 16);
    public static boolean refreshRetrofit = false;

    public synchronized static TngouApi getTngouApi() {
        if (tngouApi == null || refreshRetrofit) {
            refreshRetrofit = false;
            tngouApi = getRetrofit().create(TngouApi.class);
        }
        return tngouApi;
    }

    private static Retrofit getRetrofit() {
        return new Retrofit.Builder()
                .client(getOkHttpClient())
                .baseUrl(getBaseUrl())
//                .addConverterFactory(EDConverterFactory.create())
                .addConverterFactory(gsonConverterFactory)
                .addCallAdapterFactory(rxJavaCallAdapterFactory)
                .build();
    }

    /**
     * H5页面host
     *
     * @return
     */
    public static String getWebHost() {
        if (TTConfig.netType.isRelease()) {
            return "http://jxtt.dg-mall.com/";
        } else {
            if (TTConfig.netType == TTConstant.NetType.UAT) {
                return "http://uatjxtt.dg-mall.com/";
            } else if (TTConfig.netType == TTConstant.NetType.TEST) {
                return "http://192.168.11.171:8081/";
            } else {
                return "http://192.168.11.170:8081/";
            }
        }
    }

    /**
     * 通盟H5 host
     * @return
     */
    private static String getToneMengHost(){
        if (TTConfig.netType.isRelease()) {
            return "https://tongmeng.dg-mall.com/#/";
        } else if (TTConfig.netType.getType() == TTConstant.NetType.DEV.getType()){
            return "http://tongmeng.dg-tom.com:54120/#/";
        }else{
            return "http://tongmeng.dg-tom.com/#/";
        }
    }

    /**
     * 拼接通盟H5页面地址
     * @param url
     * @param params
     * @return
     */
    public static String getTongMengUrl(String url,Map<String, String> params) {
        StringBuilder webUrl = new StringBuilder(getToneMengHost() + url);
        if (params == null) return webUrl.toString();

        if (!webUrl.toString().endsWith("?")){
            webUrl.append("?");
        }
        for (int i = 0; i < params.keySet().size(); i++) {
            String key = (String) params.keySet().toArray()[i];
            if (i!=0){
                webUrl.append("&");
            }
            webUrl.append(key).append("=").append(params.get(key));
        }
        return webUrl.toString();
    }

    /**
     * 拼接家乡头条页面H5地址
     * @param url
     * @param params
     * @return
     */
    public static String getWebUrl(String url, Map<String, String> params) {
        String webUrl = getWebHost() + url;
        if (params == null) return webUrl;
        Uri.Builder builder = Uri.parse(webUrl).buildUpon();
        for (String s : params.keySet()) {
            builder.appendQueryParameter(s, params.get(s));
        }
        return builder.build().toString();
    }


    /**
     * 为web  url 添加参数
     * @param url
     * @param params
     * @return
     */
    public static String addParamsToUrl(String url,Map<String,String> params){
        Uri.Builder builder = Uri.parse(url).buildUpon();
        for (String s : params.keySet()) {
            builder.appendQueryParameter(s, params.get(s));
        }
        return builder.build().toString();
    }

    /**
     * 为web url 添加登录信息
     * @param url
     * @return
     */
    public static String urlAddUserLoginInfo(String url){
        Map<String,String> params = new HashMap<>();
        params.put("userId",TTConfig.getUserId() == null?"":TTConfig.getUserId());
        params.put("loginToken",TTConfig.getUserLoginToken() == null?"":TTConfig.getUserLoginToken());
        return addParamsToUrl(url,params);
    }

    public static String getBaseUrl() {

        Log.e("baseUrl", "userJenkins:" + BuildConfig.USE_JENKINS + " host:" + BuildConfig.BASE_HOST);

        if (TTConfig.useJenkinsConfig && BuildConfig.USE_JENKINS) {
            if (BuildConfig.BASE_HOST.endsWith(".com")) {
                return "https://" + BuildConfig.BASE_HOST + "/dg-mall-news/";
            }
            return "http://" + BuildConfig.BASE_HOST + "/dg-mall-news/";
        }

        return TTConfig.netType.getHost() + "/dg-mall-news/";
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

        builder.addInterceptor(new EncryptionInterceptor());
//        if (TTConfig.netType.getType() != TTConstant.NetType.RELEASE.getType()) {
            HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {
                @Override
                public void log(String message) {
                    Log.e(TAG, "OkHttp====message " + message);
                }
            });
            interceptor.setLevel(TTConfig.netType.isRelease() ? HttpLoggingInterceptor.Level.NONE : HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(interceptor);
            builder.addInterceptor(new RetrofitLogInterceptor());
//        builder.addInterceptor(new HttpBaseParamsLoggingInterceptor());
//        builder.addNetworkInterceptor(new EncryptionInterceptor());
//        }
        return builder.build();
    }

    static class EncryptionInterceptor implements Interceptor {

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            if ("GET".equals(request.method())) return chain.proceed(request);
            RequestBody oldBody = request.body();
            Buffer buffer = new Buffer();
            if (oldBody!=null) {
                oldBody.writeTo(buffer);
            }
            String strOldBody = buffer.readUtf8();
            MediaType mediaType = MediaType.parse("text/json; charset=utf-8");
            String date = String.valueOf(new Date().getTime());
            RequestBody body = RequestBody.create(mediaType, strOldBody);
            request = request.newBuilder()
                    .addHeader(HmacAttributes.X_HMAC_AUTH_METHOD, "HmacMD5")
                    .addHeader(HmacAttributes.X_HMAC_AUTH_DATE, date)
                    .addHeader("appName", "dgmall")
                    .addHeader("appVersion", BuildConfig.VERSION_NAME)
                    .addHeader("systemType", "Android")
                    .addHeader(HmacAttributes.X_HMAC_AUTH_VERSION, BuildConfig.VERSION_NAME)
                    .method(request.method(), body)
                    .build();
            Headers headers = request.headers();
            return chain.proceed(request);
        }
    }

    static class HttpBaseParamsLoggingInterceptor implements Interceptor {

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

        private static String bodyToString(final RequestBody request) {
            try {
                final RequestBody copy = request;
                final Buffer buffer = new Buffer();
                if (copy != null)
                    copy.writeTo(buffer);
                else
                    return "";
                return buffer.readUtf8();
            } catch (final IOException e) {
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
