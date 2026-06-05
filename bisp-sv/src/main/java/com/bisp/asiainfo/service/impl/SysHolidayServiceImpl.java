package com.bisp.asiainfo.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.SysHolidayDao;
import com.bisp.asiainfo.entity.SysHoliday;
import com.bisp.asiainfo.service.SysHolidayService;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysHolidayServiceImpl extends ServiceImpl<SysHolidayDao, SysHoliday> implements SysHolidayService {

    @Autowired
    private SysHolidayDao sysHolidayDao;

    @Override
    public List<SysHoliday> getHolidayByDates(LocalDate startDate, LocalDate endDate) {
        List<SysHoliday> dates = sysHolidayDao.selectList(new QueryWrapper<SysHoliday>().between("date", startDate, endDate));
        return dates;
    }

    @Override
    public List<SysHoliday> getWorkDays(LocalDate startDate, LocalDate endDate) {
        List<SysHoliday> dates = sysHolidayDao.selectList(new QueryWrapper<SysHoliday>()
                    .between("date", startDate, endDate).eq("type", "WORKDAY"));
        return dates;
    }

    @Override
    public void saveHoliday(int year) {
        String url = "http://timor.tech/api/holiday/year/";
        String rsa = null;
        try {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet request = new HttpGet(url);
            CloseableHttpResponse response = httpClient.execute(request);
            // 正常处理响应
            rsa = EntityUtils.toString(response.getEntity());
            System.out.println(rsa);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Map map = JSONObject.parseObject(rsa, Map.class);
        // 查询正常周六周末休息日
        List<LocalDate> weekendDates = new ArrayList<>();
        LocalDate startOfYear = LocalDate.of(year, 1, 1);
        LocalDate endOfYear = LocalDate.of(year, 12, 31);
//        LocalDate startOfYear = LocalDate.now().with(TemporalAdjusters.firstDayOfYear());
//        LocalDate endOfYear = LocalDate.now().with(TemporalAdjusters.lastDayOfYear());

        LocalDate currentDate = startOfYear;

        List<SysHoliday> holidayInfoList = new ArrayList<>();
        while (currentDate.isBefore(endOfYear) || currentDate.isEqual(endOfYear)) {
            if (currentDate.getDayOfWeek() == DayOfWeek.SATURDAY || currentDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
                weekendDates.add(currentDate);
                SysHoliday sysHoliday = new SysHoliday();
                sysHoliday.setDate(Date.from(currentDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                sysHoliday.setType("WEEKEND");
                holidayInfoList.add(sysHoliday);
            }
            currentDate = currentDate.plusDays(1);
        }
        // 处理返回的节假日以及补班信息
        if (map != null) {
            Integer code = (Integer) map.get("code");
            if (code == 0) {
                JSONObject holidayJson = (JSONObject) map.get("holiday");
                Set<Map.Entry<String, Object>> entrySet = holidayJson.entrySet();

                for (Map.Entry<String, Object> entry : entrySet) {
                    Object value = entry.getValue();
                    cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(value);
                    SysHoliday holidayRawInfo = JSONUtil.toBean(jsonObject, SysHoliday.class);
                    // 过滤掉与周末重合的日期
                    holidayInfoList = holidayInfoList.stream()
                            .filter(info -> !info.getDate().equals(holidayRawInfo.getDate()))
                            .collect(Collectors.toList());
                    if (holidayRawInfo.getHoliday()){
                        holidayRawInfo.setType("HOLIDAY");
                        holidayInfoList.add(holidayRawInfo);
                    }
                }

                List<LocalDate> holidaysDate = holidayInfoList.stream()
                        .map(holiday -> holiday.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
                        .collect(Collectors.toList());

                List<LocalDate> allDays = new ArrayList<>();
                for (LocalDate d = startOfYear; !d.isAfter(endOfYear); d = d.plusDays(1)) {
                    allDays.add(d);
                }

                List<LocalDate> workDays = allDays.stream()
                        .filter(d -> !holidaysDate.contains(d)) // 过滤掉法定节假日及周末
                        .collect(Collectors.toList());

                for (LocalDate workDay : workDays) {
                    SysHoliday sysHoliday = new SysHoliday();
                    sysHoliday.setDate(Date.from(workDay.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                    sysHoliday.setType("WORKDAY");
                    holidayInfoList.add(sysHoliday);
                }
                // 根据日期排序升序
                List<SysHoliday> collect = holidayInfoList.stream().sorted(Comparator.comparing(SysHoliday::getDate)).collect(Collectors.toList());

                this.saveBatch(collect);

//                // 打印排序后的列表中的日期
//                System.out.println("排序后的日期:");
//                collect.forEach(holiday -> System.out.println(holiday.getDate()));
            }
        }
    }
}
