package com.bisp.asiainfo.entity.vo;


import com.bisp.asiainfo.entity.DailyReport;
import com.bisp.asiainfo.entity.DailyWorkDetail;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
public class DailyReportVO{
	DailyReport dailyReport;
	List<DailyWorkDetail> dailyWorkDetailList;
}
