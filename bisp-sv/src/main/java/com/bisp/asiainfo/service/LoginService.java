package com.bisp.asiainfo.service;

import com.alibaba.fastjson.JSONObject;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.base.core.domain.AjaxResult;

import java.util.HashMap;
import java.util.Map;

public interface LoginService {

	AjaxResult login(String ntNumber, String password);

	AjaxResult updatePassword(String ntNumber, String password);

	AjaxResult updatePassword(String ntNumber,String oldPassword, String newPassword);

}
