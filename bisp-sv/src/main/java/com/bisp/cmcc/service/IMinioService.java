package com.bisp.cmcc.service;

import com.alibaba.fastjson.JSONObject;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * @Author duanxp@asiainfo.com
 * @Description // 调用远程提供的各种服务
 * @Date 9:47 2021/10/8
 * @Param
 * @return
 **/
public interface IMinioService {

    String minIOUpload(JSONObject jsonParam, MultipartFile file)throws Exception ;

    Map<String,Object> minIODownload(JSONObject jsonParam)throws Exception ;

    void minIODelete(JSONObject jsonParam) throws Exception;

}
