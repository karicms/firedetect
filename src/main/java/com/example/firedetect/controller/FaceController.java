package com.example.firedetect.controller;
import com.example.firedetect.entity.Face;
import com.example.firedetect.result.Result;
import com.example.firedetect.services.FaceService;
import com.example.firedetect.services.Impl.FaceServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;


@Slf4j //显示日志
@RestController //将类转换成json格式
@RequestMapping("/firedetect/face")
@CrossOrigin(origins = "http://localhost:5173") // 允许的前端源
public class FaceController {

    @Autowired//作用是将IPoiService接口的实现类注入到PoiService中
    public FaceService faceService;

    //前端传送图片文件到后端，后端保存到本地
    @PostMapping("/saveFace")
    public Result saveFace(@RequestParam("file") MultipartFile file) //接收文件
    {
        log.info("saveFace");
        log.info("file={}",file.getName());
        String fileName=file.getOriginalFilename();//获取文件名
        String dir="D:/face/";//文件保存路径

        File dirFile = new File(dir);
        if (!dirFile.exists()) {
            dirFile.mkdirs(); // 创建文件夹，包括必要的父文件夹
        }

        File destinationfile=new File(dir+fileName);//创建文件对象
        try
        {
           file.transferTo(destinationfile);//将文件保存到本地

            Face face=new Face();
            face.setImageUrl(dir+fileName);
            faceService.saveFace(face);//将图片路径保存到数据库
            return Result.success("保存成功");

        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail();
        }
    }

}
