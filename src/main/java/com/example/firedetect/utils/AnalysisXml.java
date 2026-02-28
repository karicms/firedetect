package com.example.firedetect.utils;




import org.apache.commons.lang3.StringEscapeUtils;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ：dzp
 * @date ：Created in 2022/5/16 16:31
 * @description：解析xml
 */
public class AnalysisXml {


    /**
     * 解析xml[Profiles] 获取 token
     * @param resultStr
     * @return
     */
    public static List<String> analysisTokens(String resultStr){
        // 解析body
        // 转换返回结果中的特殊字符，返回的结果中会将xml转义，此处需要反转移
        String xmlStr = StringEscapeUtils.unescapeXml(resultStr);
        SAXReader reader = new SAXReader();
        try {
            Document document = reader.read(new ByteArrayInputStream(xmlStr.getBytes(StandardCharsets.UTF_8)));
            Element root = document.getRootElement();
            List<Element> elements = root.element("Body").element("GetProfilesResponse").elements("Profiles");
            return  elements.stream().map(element -> element.attribute("token").getText()).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    /**
     * 解析xml[ProfilesName] 获取 token
     * @param resultStr
     * @return
     */
    public static List<String> analysisProfiles(String resultStr){
        // 解析body
        // 转换返回结果中的特殊字符，返回的结果中会将xml转义，此处需要反转移
        String xmlStr = StringEscapeUtils.unescapeXml(resultStr);
        SAXReader reader = new SAXReader();
        try {
            Document document = reader.read(new ByteArrayInputStream(xmlStr.getBytes(StandardCharsets.UTF_8)));
            Element root = document.getRootElement();
            List<Element> elements = root.element("Body").element("GetProfilesResponse").elements("Profiles");
            return  elements.stream().map(element -> element.element("Name").getText()
            ).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    /**
     * 解析xml[MediaUri] 获取 token
     * @param resultStr
     * @return
     */
    public static String analysisSnapshotUrl(String resultStr){
        // 解析body
        // 转换返回结果中的特殊字符，返回的结果中会将xml转义，此处需要反转移
        String xmlStr = StringEscapeUtils.unescapeXml(resultStr).replace("&", "&amp;");
        SAXReader reader = new SAXReader();
        try {
            Document document = reader.read(new ByteArrayInputStream(xmlStr.getBytes(StandardCharsets.UTF_8)));
            Element rootElement = document.getRootElement();
            Element element = rootElement.element("Body").element("GetSnapshotUriResponse").element("MediaUri");
            return String.valueOf(element.elements("Uri").get(0).getData());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 解析xml[MediaUri] 获取 streamUrl
     * @param resultStr
     * @return
     */
    public static String analysisStreamUrl(String resultStr){
        // 解析body
        // 转换返回结果中的特殊字符，返回的结果中会将xml转义，此处需要反转移
        String xmlStr = StringEscapeUtils.unescapeXml(resultStr).replace("&", "&amp;");
        SAXReader reader = new SAXReader();
        try {
            Document document = reader.read(new ByteArrayInputStream(xmlStr.getBytes(StandardCharsets.UTF_8)));
            Element rootElement = document.getRootElement();
            Element element = rootElement.element("Body").element("GetStreamUriResponse").element("MediaUri");
            return String.valueOf(element.elements("Uri").get(0).getData());
        } catch (Exception e) {
           e.printStackTrace();
        }
        return null;
    }



    /**
     * 解析ProbeMatches 获取 ProbeMatch
     * @param resultStr
     * @return
     */
    public static String analysisDeviceInfo(String resultStr){
        // 解析body
        // 转换返回结果中的特殊字符，返回的结果中会将xml转义，此处需要反转移
        String xmlStr = StringEscapeUtils.unescapeXml(resultStr).replace("&", "&amp;");
        SAXReader reader = new SAXReader();
        try {
            Document document = reader.read(new ByteArrayInputStream(xmlStr.getBytes(StandardCharsets.UTF_8)));
            Element rootElement = document.getRootElement();
            Element element = rootElement.element("Body").element("ProbeMatches").element("ProbeMatch");
            return String.valueOf(element.elements("XAddrs").get(0).getData());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
