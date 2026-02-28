package com.example.firedetect.controller;

import com.example.firedetect.entity.Fence;
import com.example.firedetect.entity.Point;
import com.example.firedetect.entity.Vifence;
import com.example.firedetect.mapper.FenceMapper;
import com.example.firedetect.result.Result;
import com.example.firedetect.services.FenceService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@Slf4j // 显示日志
@RestController // 将类转换成JSON格式
@RequestMapping("firedetect/api/fence")
public class FenceController {

    @Autowired
    private FenceService fenceService;

    @Autowired
    private FenceMapper fenceMapper;
    private final ObjectMapper json = new ObjectMapper();

    @PostMapping("/create")
    public Result createFence(@RequestBody Vifence vifence) throws JsonProcessingException {
        // 创建新的围栏并将围栏数据保存到数据库中
        log.info("createFence");
        List<Point> fencePoints = vifence.getPoints();
        fencePoints.forEach(point -> System.out.println("Point: (" + point.getX() + ", " + point.getY() + ")"));
        Date date = new Date();
        String jsonPoints= json.writeValueAsString(fencePoints);
        // 将坐标点数据封装到 Fence 对象中
        Fence fence = new Fence();
        fence.setPoints(jsonPoints);
        fence.setCreatedAt(date);
        fence.setUpdatedAt(date);
        // 调用服务层保存围栏
        fenceService.createFence(fence);
        return Result.success("电子围栏创建成功");
    }

    @GetMapping("/all")
    public Result getAllFences() {
        // 获取所有围栏
        List<Fence> fences = fenceService.getAllFences();
        return Result.success(fences);
    }

    @GetMapping("/{id}")
    public Result getFenceById(@PathVariable int id) {
        // 获取指定 ID 的围栏
        Fence fence = fenceService.getFenceById(id);
        return fence != null ? Result.success(fence) : Result.fail("围栏不存在");
    }

    @PutMapping("/update")
    public Result updateFence(@RequestBody Fence fence) {
        // 更新围栏
        fenceService.updateFence(fence);
        return Result.success("电子围栏更新成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteFence(@PathVariable int id) {
        // 删除围栏
        fenceService.deleteFence(id);
        return Result.success("电子围栏删除成功");
    }
}
