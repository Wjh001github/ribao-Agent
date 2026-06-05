package com.bisp.cmcc.controller;

import com.alibaba.fastjson.JSONObject;
import com.bisp.cmcc.service.IMinioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/minio/{appId}")
public class MinioController {
    private final Logger log = LoggerFactory.getLogger(MinioController.class);
    private String appIdStr = "appId";
    private String businessId = "businessId";
    private String objectNameStr = "objectName";
    private String bucketNameStr = "bucketName";

    @Autowired
    IMinioService minioService;

    @PostMapping("/upload")
    public JSONObject MinIOUpload(@PathVariable String appId, MultipartFile file) {
        JSONObject jsonObject = new JSONObject();
        if (file.isEmpty() || file.getSize() == 0) {
            jsonObject.put("code", 1);
            jsonObject.put("msg", "文件为空");
            return jsonObject;
        }

        String bucketName = "xxx";
        String objectName = "";
        String returnVal = "";
        try {
            String fileName = file.getOriginalFilename();
            objectName = "image/" + UUID.randomUUID().toString().replaceAll("-", "")
                    + fileName.substring(fileName.lastIndexOf("."));

            JSONObject jsonParam = new JSONObject();
            jsonParam.put(appIdStr, appId);
            jsonParam.put(businessId, "uploadObject");
            jsonParam.put(objectNameStr,objectName);
            jsonParam.put(bucketNameStr,bucketName);
            returnVal = minioService.minIOUpload(jsonParam,file);

            jsonObject.put("code", 0);
            jsonObject.put("msg", returnVal);
            return jsonObject;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            jsonObject.put("code", 1);
            jsonObject.put("msg", "上传失败");
            return jsonObject;
        }
    }

    @PostMapping(value = "/download")
    public void downloadFileServe(HttpServletRequest request, HttpServletResponse response, @PathVariable String appId) {
        String objectName = request.getParameter(objectNameStr);
        String bucketName = request.getParameter(bucketNameStr);

        InputStream in = null;
        OutputStream out = null;
        try {
            JSONObject param = new JSONObject();
            param.put(objectNameStr, objectName);
            param.put(bucketNameStr, bucketName);
            param.put(appIdStr, appId);
            param.put(businessId, "downloadObject");
            Map<String,Object> minioMap = minioService.minIODownload(param);

            in = (InputStream)minioMap.get("inputStream");
            String contentType = (String)(minioMap.get("contentType"));
            String filename = objectName.substring(objectName.lastIndexOf("/") + 1);
            response.reset();
            response.setContentType(contentType); // 下载类型
            //纯下载方式 文件名应该编码成UTF-8
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(filename, "UTF-8"));

            //获取输出流对象（用于写文件）
            out = response.getOutputStream();

            // 开始下载
            FileCopyUtils.copy(in,out);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
//            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e1) {
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                }
            }
        }
    }

    @PostMapping("/delete")
    public String deleteFileServe(@PathVariable String appId, @RequestBody JSONObject param) {
        try {
            param.put(appIdStr, appId);
            param.put(businessId, "deleteObject");
            minioService.minIODelete(param);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
//            e.printStackTrace();
            return "删除出现异常";
        }
        // 返回成功
        return "删除成功";
    }

}
