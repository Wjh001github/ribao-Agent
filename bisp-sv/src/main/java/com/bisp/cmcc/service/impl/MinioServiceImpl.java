package com.bisp.cmcc.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.bisp.base.annotation.RemoteLog;
import com.bisp.cmcc.component.MinioComponent;
import com.bisp.cmcc.service.IMinioService;
import io.minio.ObjectStat;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author duanxp@asiainfo.com
 * @Description // 调用 远端服务 的服务实现类
 * @Date 10:52 2021/10/8
 * @Param
 * @return
 **/
@Service
public class MinioServiceImpl implements IMinioService {
    private static transient Log log = LogFactory.getLog(MinioServiceImpl.class);

    @Autowired
    private MinioComponent minioUtil;
    private String bucketNameStr = "bucketName";
    private String objectNameStr = "objectName";

    @RemoteLog(type = "uploadObject")
    @Override
    public String minIOUpload(JSONObject jsonParam, MultipartFile file) throws Exception {
        String objectName = jsonParam.getString(objectNameStr);
        String bucketName = jsonParam.getString(bucketNameStr);

        if (!minioUtil.bucketExists(bucketName)) {
            minioUtil.makeBucket(bucketName);
        }

        InputStream inputStream = file.getInputStream();
        minioUtil.putObject(bucketName, objectName, inputStream);
        inputStream.close();

        return minioUtil.getObjectUrl(bucketName, objectName);
    }

    @RemoteLog(type = "downloadObject")
    @Override
    public Map<String, Object> minIODownload(JSONObject jsonParam) throws Exception {
        Map<String, Object> rtnMap = new HashMap<String, Object>();

        String objectName = jsonParam.getString(objectNameStr);
        String bucketName = jsonParam.getString(bucketNameStr);

        ObjectStat statObject = minioUtil.statObject(bucketName, objectName);
        if (statObject != null && statObject.length() > 0) {
            InputStream inputStream = minioUtil.getObject(bucketName, objectName, 0L, null);
            String contentType = statObject.contentType();

            rtnMap.put("inputStream", inputStream);
            rtnMap.put("contentType", contentType);
        }

        return rtnMap;
    }

    @RemoteLog(type = "deleteObject")
    @Override
    public void minIODelete(JSONObject jsonParam) throws Exception {
        String objectName = jsonParam.getString(objectNameStr);
        String bucketName = jsonParam.getString(bucketNameStr);
        minioUtil.removeObject(bucketName, objectName);
    }
}
