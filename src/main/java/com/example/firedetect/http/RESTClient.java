package com.example.firedetect.http;



import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.NoHttpResponseException;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HttpContext;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import java.io.IOException;
import java.net.ConnectException;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Http请求客户端
 * @author ChenYongHeng
 * @since 2019/5/27
 */
public class RESTClient {


    private static Logger log = LoggerFactory.getLogger(RESTClient.class);



    private volatile static RESTClient HttpClientConnectionPool;

    private static final String USERAGENT = "SZ-JAVA";
    private static final String CHARSET = "UTF-8";

    private static final int MAX_TOTAL_CONNECTIONS = 1000;
    private static final int MAX_ROUTE_CONNECTIONS = 500;


    /**
     * 连接时间
     */
    private static final int CONNECT_TIMEOUT = 3000;
    /**
     * 获取内容时间
     */
    private static final int SOCKET_TIMEOUT = 1000;

    private static PoolingHttpClientConnectionManager cm = null;


    private static CloseableHttpClient HTTP_CLIENTS;

    /**
     * 初始化连接池
     */
    static{
        try {
            cm = new PoolingHttpClientConnectionManager();
            cm.setMaxTotal(MAX_TOTAL_CONNECTIONS);
            // 默认设置为2
            cm.setDefaultMaxPerRoute(MAX_ROUTE_CONNECTIONS);
            // 客户端请求的默认设置
            RequestConfig defaultRequestConfig = RequestConfig.custom()
                    .setSocketTimeout(SOCKET_TIMEOUT)
                    .setConnectTimeout(CONNECT_TIMEOUT)
                    .setConnectionRequestTimeout(CONNECT_TIMEOUT)
                    .setRedirectsEnabled(false)
                    .setCookieSpec(CookieSpecs.STANDARD_STRICT)
                    .build();

            // 请求重试处理
            HttpRequestRetryHandler httpRequestRetryHandler = new HttpRequestRetryHandler() {
                @Override
                public boolean retryRequest(IOException exception,
                                            int executionCount, HttpContext context) {
                    // 如果超过最大重试次数，那么就不要继续了
                    if (executionCount >= 2) {
                        return false;
                    }

                    // 如果服务器丢掉了连接，那么就重试
                    if (exception instanceof NoHttpResponseException) {
                        return true;
                    }
                    // 不要重试SSL握手异常
                    if (exception instanceof SSLHandshakeException) {
                        return false;
                    }
                    HttpRequest request = (HttpRequest) context.getAttribute(HttpClientContext.HTTP_REQUEST);
                    boolean idempotent = !(request instanceof HttpEntityEnclosingRequest);
                    // 如果请求被认为是幂等的，那么就重试
                    if (idempotent) {
                        return true;
                    }

                    return false;
                }

            };
            // https 信任所有
            SSLContext sslContext = new SSLContextBuilder().loadTrustMaterial(null, (chain, authType) -> true).build();
            HostnameVerifier hostnameVerifier = NoopHostnameVerifier.INSTANCE;
            SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, hostnameVerifier);

            HTTP_CLIENTS = HttpClients.custom()
                    .setConnectionManager(cm)
                    .setDefaultRequestConfig(defaultRequestConfig)
                    .setRetryHandler(httpRequestRetryHandler)
                    //https
                    .setSSLSocketFactory(sslSocketFactory)
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }




    private RESTClient(){}

    /**
     * 获取HttpClientConnectionPool对象，这是单例方法
     *
     * @return
     */
    public static RESTClient getClientConnectionPool() {
        if (HttpClientConnectionPool == null) {
            synchronized (RESTClient.class) {
                if (HttpClientConnectionPool == null) {
                    HttpClientConnectionPool = new RESTClient();
                }
            }
        }
        return HttpClientConnectionPool;
    }




    /**
     * 一般情况下是AuthToken使用
     * @param url
     * @param xmlFileName
     * @return
     */
    public  HttpResponseBean postXML(String url,String xmlFileName){
        return postXML( url, xmlFileName,"");
    }



    /**
     * 一般情况下是DigestBean使用
     * @param url
     * @param xmlFileName
     * @param auth
     * @return
     */
    public  HttpResponseBean postXML(String url,String xmlFileName,String auth){
        HttpPost httpPost = new HttpPost(url);
        String seqNum = String.valueOf(System.currentTimeMillis());
        httpPost.setHeader(HttpHeaders.CONTENT_TYPE, "application/soap+xml; charset=utf-8");
        if(StringUtils.hasLength(xmlFileName))httpPost.setEntity(new StringEntity(xmlFileName, ContentType.APPLICATION_JSON));
        if(StringUtils.hasLength(auth)) httpPost.setHeader("Authorization",auth);
        log.info(seqNum+">>> "+httpPost.toString());
        log.info(seqNum+"Body>>> " +xmlFileName);
        return httpPost(httpPost,seqNum);
    }

    /**
     * Post方法封装，发送post请求，获取响应内容
     */
    public String fetchByPostMethod(String url, String jsonStr) {
        String resultStr = null;
        HttpPost httpPost = httpPostAddHeader(url, jsonStr);
        String seqNum = String.valueOf(System.currentTimeMillis());
        log.info(seqNum + ">>> " + httpPost.toString());
        log.info(seqNum + "Body>>> " + jsonStr);
        HttpResponse response;
        try {
            response = HTTP_CLIENTS.execute(httpPost);
            HttpEntity entity = response.getEntity();
            resultStr = EntityUtils.toString(entity, CHARSET);
            EntityUtils.consume(entity);
        } catch (IOException ce) {// 服务器请求失败
            log.error(ce.getMessage());
        } finally {
            httpPost.abort();
        }
        log.info(seqNum + "<<< " + resultStr);
        return resultStr;
    }

    /**
     * 添加头部信息
     * @param url
     * @param jsonStr
     * @return
     */
    private HttpPost httpPostAddHeader(String url, String jsonStr){
        HttpPost httpPost = new HttpPost(url);
        httpPost.setEntity(new StringEntity(jsonStr, ContentType.APPLICATION_JSON));
        httpPost.addHeader(HttpHeaders.USER_AGENT, USERAGENT);
        httpPost.addHeader(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        return httpPost;
    }




    /**
     * httppost
     * @param httpPost
     * @param seqNum
     * @return
     */
    private  HttpResponseBean httpPost(HttpPost httpPost, String seqNum ) {
        String resultStr = null;
        HttpResponse response = null;
        try{
            response = HTTP_CLIENTS.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();
            if(statusCode == HttpStatus.SC_UNAUTHORIZED) {
                //如果是401直接返回
                return new HttpResponseBean(null, Arrays.asList(response.getAllHeaders()),response.getStatusLine().getStatusCode());
            }
            HttpEntity entity = response.getEntity();
            resultStr = EntityUtils.toString(entity,CHARSET);
            EntityUtils.consume(entity);
        }catch (ConnectException ce){// 服务器请求失败
            log.error("ConnectException  fetchByPostMethod---->>>{}",ce.getMessage());
        } catch (IOException e) {
            log.error("IOException  fetchByPostMethod---->>>{}",e.getMessage());
        }finally {
            httpPost.abort();
        }
        log.info(seqNum+"<<< "+resultStr);
        if(response != null) return new HttpResponseBean(resultStr, Arrays.asList(response.getAllHeaders()),response.getStatusLine().getStatusCode());
        return null;
    }




    /**
     * 正则获取字符编码
     * @param content_type
     * @return
     */
    private static String getCharSetFromContentType(String content_type){
        String regex = "charset=\\s*(\\S*[^;])";
        Pattern pattern = Pattern.compile(regex,Pattern.DOTALL);
        Matcher matcher = pattern.matcher(content_type);
        if(matcher.find()){
            return matcher.group(1);

        }else{
            return null;
        }
    }



}
