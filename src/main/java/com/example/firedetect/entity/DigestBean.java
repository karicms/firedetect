package com.example.firedetect.entity;



import com.example.firedetect.constant.Const;
import com.example.firedetect.utils.DigestsUtils;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;


/**
 * @author ：dzp
 * @date ：Created in 2022/5/12 13:58
 * @description：Authorization
 */
@Data
public class DigestBean {
    /**
     * 用户名
     */
    private String username;
    /**
     * 服务端401返回的 名称
     */
    private String realm;
    /**
     * auth
     */
    private String qop;
    /**
     * 加密方式 一般情况下是MD5
     */
    private String algorithm="MD5";
    /**
     *路径
     */
    private String uri="/onvif/media_service";
    /***
     * 服务端401返回的
     */
    private String nonce;
    /**
     * 16进制请求认证计数器,第一次 00000001
     */
    private String nc="00000001";
    /**
     * 客户端密码随机数
     */
    private String cnonce;
    /**
     * 默认为空
     */
    private String opaque="";
    /**
     * http_da_calc_HA1 获取的
     */
    private String response;




    /**
     * 获取DigestBean对象
     * @param onvifBean
     * @param value
     * @return
     */
    public  DigestBean getDigestBean(String authType,OnvifBean onvifBean,  String value){
        this.setUsername(onvifBean.getUserName());
       // Digest realm="Login to a81d6710d0de6749fcdba591802e3864",qop="auth",nonce="b252aWYtZGlnZXN0OjQzNDIyNTEwNTQw", opaque="", stale="false"
        //正则匹配
        this.setRealm(DigestsUtils.getStr(Pattern.compile("realm=\"(.*?)\""),value));
        this.setQop(DigestsUtils.getStr(Pattern.compile("qop=\"(.*?)\""),value));
        this.setNonce(DigestsUtils.getStr(Pattern.compile("nonce=\"(.*?)\""),value));
        this.setCnonce(DigestsUtils.getNonce(32));
        if("None".equalsIgnoreCase(authType)) {
            this.setResponse(getResponseHA1NoAuth(this, onvifBean.getPassWord()));
        }else {
            this.setResponse(getResponseHA1Auth(this, onvifBean.getPassWord()));
        }
        return this;
    }


    /**
     * 获取Response
     * @param pwd
     * @return
     */
    private static   String getResponseHA1Auth(DigestBean digestBean,String pwd){
        return  getResponseHA1(digestBean,pwd,"","POST");
    }

    /**
     * 获取Response
     * @param pwd
     * @return
     */
    private static   String getResponseHA1NoAuth(DigestBean digestBean,String pwd){
        return  getResponseHA1(digestBean,pwd,"","GET");
    }
    /**
     * 获取Response
     * @param pwd
     * @return
     */
    private static  String getResponseHA1(DigestBean digestBean,String pwd,String uri,String method){
        return  DigestsUtils.http_da_calc_HA1(digestBean.getUsername(), digestBean.getRealm(), pwd,
                digestBean.getNonce(), String.valueOf(digestBean.getNc()), digestBean.getCnonce(), digestBean.getQop(),
                method, StringUtils.hasLength(uri)?uri:digestBean.getUri(), "MD5");
    }


    /**
     * 获取token
     * @return
     */
    public  String getToken(){
        return String.format(Const.EQUEST_ONVIF_TOKEN,this.username, this.realm,
                this.qop,this.algorithm,this.uri,this.nonce, String.valueOf(this.nc),
                this.cnonce,this.opaque,this.response);
    }


}
