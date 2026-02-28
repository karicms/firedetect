package com.example.firedetect.http;



import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.http.Header;
import org.apache.http.HttpStatus;

import java.util.List;

/**
 * @author ：dzp
 * @date ：Created in 2022/5/12 16:50
 * @description：
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class HttpResponseBean {
    private String body;
    private  List<Header> headers;
    private Integer status;

    /**
     * 获取头部信息。
     * @param name
     * @return
     */
    public Header getFirstHeader(final String name) {
        for (int i = 0; i < this.headers.size(); i++) {
            final Header header = this.headers.get(i);
            if (header.getName().equalsIgnoreCase(name)) {
                return header;
            }
        }
        return null;
    }

    /***
     * 判断是否成功
     */
    public static boolean isSuccess(HttpResponseBean httpResponseBean){
        return httpResponseBean!= null && HttpStatus.SC_OK ==httpResponseBean.getStatus();
    }


    /***
     * 判断是否是401
     */
    public static boolean isUnAuthorzied(HttpResponseBean httpResponseBean){
        return httpResponseBean!= null && HttpStatus.SC_UNAUTHORIZED ==httpResponseBean.getStatus();
    }

    public HttpResponseBean(String body) {
        this.body = body;
    }
}
