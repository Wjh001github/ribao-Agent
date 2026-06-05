package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.DailyWorkDetailDao;
import com.bisp.asiainfo.entity.DailyWorkDetail;
import com.bisp.asiainfo.service.DailyWorkDetailService;
import org.springframework.stereotype.Service;

@Service
public class DailyWorkDetailServiceImpl extends ServiceImpl<DailyWorkDetailDao,DailyWorkDetail> implements DailyWorkDetailService {
}
