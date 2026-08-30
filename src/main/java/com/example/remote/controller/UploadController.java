package com.example.remote.controller;

import com.example.remote.entity.UpdateRecord;
import com.example.remote.entity.UserInfo;
import com.example.remote.service.DeviceService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping(value="/upload/{mac}", consumes = "multipart/form-data")
public class UploadController {

    @Autowired
    private DeviceService deviceService;

    @PostMapping(("/log/tttt"))
    public ResponseVO<String> uploadLog(@PathVariable String mac, @RequestParam("file") MultipartFile file) {
        // 1. 检查文件是否为空
        if (file.isEmpty()) {
            return Result.error("错误：上传的文件为空！", 400);
        }

        //检查mac今天是否上传过文件，仅支持上传一次
        // 检查是否有更新记录
        if (deviceService.findUpdateRecordByMac(mac) != null){
            return Result.success("该设备今天已上传过日志！");
        }

        // 2. 检查文件格式是否为.log
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.error("错误：请上传.log格式的文件！", 400);
        }

        ClassLoader classLoader = getClass().getClassLoader();
        String staticPath = classLoader.getResource("static").getPath();
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String fileName = mac+ "_" + timestamp + "_"+ originalFilename;
        Path filePath = Paths.get(staticPath+"/log", fileName);

        // 保存图片文件
        try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
            //将file转换成byte数组
            fos.write(file.getBytes());
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // 创建mysql记录
        UpdateRecord updateRecord = new UpdateRecord();
        updateRecord.setMac(mac);
        updateRecord.setCreateTime(System.currentTimeMillis());
        deviceService.saveUpdateRecord(updateRecord);
        return Result.success("成功：文件已保存至 " + filePath.toAbsolutePath().toString());
    }

}
