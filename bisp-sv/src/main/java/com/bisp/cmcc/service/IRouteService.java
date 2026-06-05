package com.bisp.cmcc.service;

import com.alibaba.fastjson.JSONObject;

import java.util.List;

public interface IRouteService {
    List<JSONObject> findRouteInfo();

    JSONObject findRouteInfoForCurrent(String name);
}
