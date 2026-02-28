package com.example.firedetect.entity;



import com.example.firedetect.constant.Const;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author ：dzp
 * @date ：Created in 2022/5/13 16:45
 * @description：
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OnvifBean {


    private String ip;

    private Integer port;

    private String userName;

    private String passWord;



    public static  String getRequestUrl(OnvifBean requestOnvifBean) {
        return String.format(Const.REQUEST_ONVIF_URL,requestOnvifBean.getIp(),requestOnvifBean.getPort());
    }

    public static  String getPtzUrl(OnvifBean requestOnvifBean) {
        return String.format(Const.REQUEST_PTZ_ONVIF_URL,requestOnvifBean.getIp(),requestOnvifBean.getPort());
    }


    public OnvifBean(String ip, Integer port) {
        this.ip = ip;
        this.port = port;
    }
}
