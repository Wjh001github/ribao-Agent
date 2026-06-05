package com.bisp.cmcc.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.bisp.cmcc.dao.master.TableDao;
import com.bisp.cmcc.service.ITableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TableServiceImpl implements ITableService {

    @Autowired
    private TableDao tableDao;

    @Override
    public JSONObject findTableExits(long tableId) {
        JSONObject table = tableDao.findTableById(tableId);
        return table;
    }
}
