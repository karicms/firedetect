package com.example.firedetect.constant;

/**
 * @author ：dzp
 * @date ：Created in 2022/5/12 15:28
 * @description：
 */
public interface Const {


    /**
     * 请求onvifurl拼接
     */
    String REQUEST_ONVIF_URL = "http://%s:%d/onvif/media_service";


    /**
     * ptz的
     */
    String REQUEST_PTZ_ONVIF_URL = "http://%s:%d/onvif/PTZ";

    /**
     * 请求onvifurl拼接
     */
    String REQUEST_DEVICE_ONVIF_URL = "http://%s:%d/onvif/device_service";

    /**
     *返回的respon 中的headers
     */
    String HEADERS_ONVIF_WWW_AUTHENTICATE= "WWW-Authenticate"; //Digest realm="IP Camera(C6A)", nonce="00000001Y0b4ca51


    /**
     * token
     */
    String EQUEST_ONVIF_TOKEN="Digest username=\"%s\", realm=\"%s\", qop=\"%s\", algorithm=\"%s\", uri=\"%s\", nonce=\"%s\", nc=%s, cnonce=\"%s\", opaque=\"%s\", response=\"%s\"";


}
