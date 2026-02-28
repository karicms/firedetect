package com.example.firedetect.entity;


import lombok.AllArgsConstructor; //自动生成全参数构造函数
import lombok.Data; //自动生成get set toString
import lombok.EqualsAndHashCode; //自动生成equals和hashcode
import lombok.NoArgsConstructor; //自动生成无参数构造函数


/**
 * @author ：dzp
 * @date ：Created in 2022/5/19 9:28
 * @description：鉴权相关
 */
@EqualsAndHashCode(callSuper = true) //自动生成equals和hashcode
@Data //自动生成get set toString
@NoArgsConstructor //自动生成无参数构造函数
@AllArgsConstructor //自动生成全参数构造函数
public class OnvifAuthBean extends OnvifBean {

    /**
     * 自定义参数
     */
    private String auth;


    public OnvifAuthBean(String ip, Integer port, String userName, String passWord, String profileToken, String auth) {
        super(ip, port, userName, passWord);

        this.auth = auth;
    }

    public OnvifAuthBean(String ip, Integer port, String userName, String passWord)//构造函数
    {
        super(ip, port, userName, passWord);

    }

}
