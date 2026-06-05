package com.bisp.cmcc.service;

import com.alibaba.fastjson.JSONObject;

public interface ITableService {
    JSONObject findTableExits(long tableId);
}
