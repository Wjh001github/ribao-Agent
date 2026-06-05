package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.DailyReportDao;
import com.bisp.asiainfo.entity.DailyReport;
import com.bisp.asiainfo.service.ReportService;
import org.springframework.stereotype.Service;

@Service
public class ReportServiceImpl extends ServiceImpl<DailyReportDao, DailyReport> implements ReportService {
}
