package com.example.firedetect.services.Impl;


import com.example.firedetect.entity.DigestBean;
import com.example.firedetect.entity.OnvifAuthBean;
import com.example.firedetect.entity.OnvifBean;
import com.example.firedetect.http.HttpResponseBean;
import com.example.firedetect.http.RESTClient;
import com.example.firedetect.utils.AnalysisXml;
import com.example.firedetect.utils.FileUtil;



import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.example.firedetect.constant.Const.HEADERS_ONVIF_WWW_AUTHENTICATE;

@Service
public class OnvifService {
    //随机
    private static final Random random = new SecureRandom();

    //ip4
    private static final String MULTICAST_ADDRESS_IPV4 = "239.255.255.250";
    //ip6
    private static final String MULTICAST_ADDRESS_IPV6 = "[FF02::C]";


    /**
     * 控制云台的移动
     * @param direction 控制方向：上、下、左、右
     * @throws Exception
     */
    public void movePTZ(String ip,Integer port,String user,String password,String direction,Integer time) throws Exception {
        OnvifAuthBean onvifBean=new OnvifAuthBean(ip,port,user,password);

        String auth = getAuthorization("digest",onvifBean, "digest/GetProfiles.wsdl", OnvifBean.getRequestUrl(onvifBean));

        List<String> profileTokens = getProfileTokens(onvifBean, auth);
        if(CollectionUtils.isEmpty(profileTokens))return;
        double x=0.00;
        double y=0.00;
        // 控制云台的方向
        switch (direction) {
            case "left":
                x=-1.00;
                break;
            case "right":
                x=1.00;
                break;
            case "up":
                y=1.00;
                break;
            case "down":
               y=-1.00;
                break;
        }
        onvifBean.setAuth(auth);
        goPtzTimeStop(profileTokens.get(0), onvifBean, x, y, time);

    }

    /**
     * 云台控制
     * @param profileToken
     * @param requestOnvifBean
     * @param x  表示水平平移（Pan）的速度
     * @param y 表示垂直俯仰（Tilt）的速度值
     * @param time 多久调用停止
     * @return
     */
    public static boolean goPtzTimeStop(String profileToken,OnvifAuthBean requestOnvifBean,double x,double y,Integer time) {
        String ptzUrl = OnvifBean.getPtzUrl(requestOnvifBean);
        //参数
        // 读取GetProfiles.wsdl
        String goPtz = FileUtil.fileReader(new ClassPathResource("digest/GoPtz.wsdl"));
        //x表示水平平移（Pan）的速度  y表示垂直俯仰（Tilt）的速度值
        HttpResponseBean httpResponseBean = RESTClient.getClientConnectionPool()
                .postXML(ptzUrl, String.format(goPtz,profileToken,String.valueOf(x),String.valueOf(y)),requestOnvifBean.getAuth());
        if(httpResponseBean.getStatus() == 200) {
            if(time==0)return true;
            long timeMillis = System.currentTimeMillis();
            try {
                Thread.sleep(time*1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            String stopPtz = FileUtil.fileReader(new ClassPathResource("digest/StopPtz.wsdl"));
            //PanTilt 表示停止云台的 平移（Pan） 和 俯仰（Tilt） 操作
            //Zoom 停止变焦操作
            RESTClient.getClientConnectionPool()
                    .postXML(ptzUrl, String.format(stopPtz,profileToken,String.valueOf("true"),String.valueOf("false")),requestOnvifBean.getAuth());
            if(httpResponseBean.getStatus() == 200) {
                return true;
            }

        }
        return false;
    }

    public  static List<String> getProfileTokens(OnvifBean requestOnvifBean,String auth) {
        //请求url
        String requestUrl = OnvifBean.getRequestUrl(requestOnvifBean);
        //参数
        // 读取GetProfiles.wsdl
        String getProfiles = FileUtil.fileReader(new ClassPathResource("digest/GetProfiles.wsdl"));
        HttpResponseBean httpResponseBean = RESTClient.getClientConnectionPool()
                .postXML(requestUrl, getProfiles,auth);
        if(httpResponseBean != null) {
            String resultStr = httpResponseBean.getBody();
            if (HttpResponseBean.isSuccess(httpResponseBean) && StringUtils.hasLength(resultStr)) {
                return AnalysisXml.analysisTokens(resultStr);
            }

        }
        return null;
    }


    /**
     * 获取头部验证信息。
     * @param authType
     * @param requestOnvifBean
     * @param wsdl
     * @param requestUrl
     * @return
     */
    public static  String getAuthorization(String authType,OnvifBean requestOnvifBean, String wsdl,String requestUrl) {
        //参数
        // 读取GetProfiles.wsdl
        String getProfiles = FileUtil.fileReader(new ClassPathResource(wsdl));
        HttpResponseBean httpResponseBean = RESTClient.getClientConnectionPool()
                .postXML(requestUrl, getProfiles);
        //如果是401的话  获取WWW-Authenticate 重新请求
        if (HttpResponseBean.isUnAuthorzied(httpResponseBean)) {
            DigestBean digestBean = new DigestBean().getDigestBean(authType,requestOnvifBean, httpResponseBean.getFirstHeader(HEADERS_ONVIF_WWW_AUTHENTICATE).getValue());
            return digestBean.getToken();
        }
        return null;
    }

    public List<String>  discoverOnvifDevices(Integer time) // 调用 OnvifDiscovery 获取设备列表
    {
        String soapMessage = "" +
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\" xmlns:wsa=\"http://schemas.xmlsoap.org/ws/2004/08/addressing\" xmlns:tns=\"http://schemas.xmlsoap.org/ws/2005/04/discovery\">\n" +
                "<soap:Header>\n" +
                "\t<wsa:Action>http://schemas.xmlsoap.org/ws/2005/04/discovery/Probe</wsa:Action>\n" +
                "\t<wsa:MessageID>urn:uuid:%s</wsa:MessageID>\n" +
                "\t<wsa:To>urn:schemas-xmlsoap-org:ws:2005:04:discovery</wsa:To>\n" +
                "</soap:Header>\n" +
                "<soap:Body>\n" +
                "\t<tns:Probe/>\n" +
                "</soap:Body>\n" +
                "</soap:Envelope>";
        List<InetAddress> addresses = getInterfaceAddresses();
        List<String> ips= new ArrayList<>();
        for (InetAddress address : addresses) {
            try {
                byte[] data = String.format(soapMessage, UUID.randomUUID().toString()).getBytes("UTF-8");
                int port = random.nextInt(20000) + 40000;
                DatagramSocket client = new DatagramSocket(port, address);
                client.setBroadcast(true);
                client.setSoTimeout(time*1000);

                if (address instanceof Inet4Address) {
                    client.send(new DatagramPacket(data, data.length, InetAddress.getByName(MULTICAST_ADDRESS_IPV4), 3702));
                } else {
                    //ipv6的  可以打开试试
                    //client.send(new DatagramPacket(data, data.length, InetAddress.getByName(MULTICAST_ADDRESS_IPV6), 3702));
                }
                long start = System.currentTimeMillis();
                while ((System.currentTimeMillis()-start)<=(time*1000)){
                    try {
                        DatagramPacket packet = new DatagramPacket(new byte[4096], 4096);
                        client.receive(packet);
                        String response = new String(packet.getData(), 0, packet.getLength());
                        ips.addAll(extractUrls(AnalysisXml.analysisDeviceInfo(response)));
                    }catch (SocketTimeoutException e) {
                        continue;
                    }
                }



            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return ips;
    }


    /**
     * 提取 http:// 和 /onvif/device_service 之间的部分
     * @param str
     * @return
     */
    private static List<String> extractUrls(String str) {
        List<String> result = new ArrayList<>();

        // 正则表达式，匹配 http:// 后面到 /onvif/device_service 之间的内容
        String regex = "http://([^/]+)(?=/onvif/device_service)";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(str);

        // 查找所有匹配项
        while (matcher.find()) {
            result.add(matcher.group(1).replace("[","").replace("]",""));  // 获取匹配到的内容
        }

        return result;
    }


    /**
     * 获取当前计算机上所有网络接口的 IP 地址
     * @return
     */
    private  static  List<InetAddress> getInterfaceAddresses() {
        List<InetAddress> addresses = new ArrayList<>();
        try {
            Enumeration interfaces = NetworkInterface.getNetworkInterfaces();

            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = (NetworkInterface) interfaces.nextElement();

                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue; // Don't want to broadcast to the loopback interface
                }

                for (InterfaceAddress address : networkInterface.getInterfaceAddresses()) {
                    addresses.add(address.getAddress());
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }

        return addresses;
    }


}
