package com.bisp.asiainfo.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.LapInfo;
import com.bisp.base.core.domain.AjaxResult;

import java.util.List;

public interface LapService extends IService<LapInfo> {


    Boolean delete(int lapId);

    int update(LapInfo lap);

    AjaxResult get(String ntNumber);

    List<LapInfo> getAll();

    boolean add(LapInfo lap);

    List<LapInfo> getAllWithReviewerName();

    List<LapInfo> getAllWithReviewerNameAndDept();

    List<LapInfo> getByntNumber(String ntNumber);
}
