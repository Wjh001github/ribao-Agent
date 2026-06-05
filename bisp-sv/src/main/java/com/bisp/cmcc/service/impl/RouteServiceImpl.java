package com.bisp.cmcc.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.bisp.cmcc.dao.master.RouteDao;
import com.bisp.cmcc.service.IRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RouteServiceImpl implements IRouteService {

    @Autowired
    private RouteDao routeDao;

    @Override
    public List<JSONObject> findRouteInfo() {
        return routeDao.selectList();
    }

    @Override
    public JSONObject findRouteInfoForCurrent(String name) {
        return routeDao.findRouteInfoForCurrent(name);
    }
}
