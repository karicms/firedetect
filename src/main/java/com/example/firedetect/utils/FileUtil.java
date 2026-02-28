package com.example.firedetect.utils;



import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author ：dzp
 * @date ：Created in 2022/5/12 16:18
 * @description：
 */
public class FileUtil {

    /**
     * 读取文件
     */
    public static String fileReader(String url) throws IOException {
        File file = new File(url);
        StringBuilder result = new StringBuilder();

        //构造一个BufferedReader类来读取文件
        BufferedReader br = new BufferedReader(new FileReader(file));
        String s = null;
        //使用readLine方法，一次读一行
        while ((s = br.readLine()) != null) {
            result.append(s);
        }
        br.close();
        return result.toString();
    }
    /**
     * 读取文件
     */
    public static String fileReader(ClassPathResource classPathResource )  {
        InputStream fis= null;
        ByteArrayOutputStream baos=null;
        try {
             fis = classPathResource.getInputStream();
            byte[] buffer = new byte[1024];
             baos = new ByteArrayOutputStream();
            int len = 0;
            while((len = fis.read(buffer)) != -1){
                baos.write(buffer,0,len);
            }
            return baos.toString();
        }catch (Exception e) {
            // 未读取到数据
           e.printStackTrace();
        }finally {
            try {
                if(fis != null)fis.close();
                if(baos != null)baos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }

        }
        //todo 未读取到数据
        return null;
    }

    /**
     * 写入数据
     * @param path
     * @param data
     * @return
     */
    public static boolean readInputStream(String path,byte[] data)  {
        //得到图片的二进制数据，以二进制封装得到数据，具有通用性
        FileOutputStream outStream=null;
        try {
            //new一个文件对象用来保存图片，默认保存当前工程根目录
            File imageFile = new File(path);

            //创建输出流
             outStream = new FileOutputStream(imageFile);
            //写入数据
            outStream.write(data);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            //关闭输出流
           if(outStream!= null) {
               try {
                   outStream.close();
               } catch (IOException e) {
                   e.printStackTrace();
               }
           }
        }
        return false;

    }




}
