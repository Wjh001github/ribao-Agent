package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.DailyWorkDetailDao;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.dao.PositionPlanDao;
import com.bisp.asiainfo.dao.UserHabitDao;
import com.bisp.asiainfo.entity.*;
import com.bisp.asiainfo.entity.vo.DailyReportVO;
import com.bisp.asiainfo.service.DailyReportService;
import com.bisp.asiainfo.service.DailyWorkDetailService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.service.UserHabitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserHabitServiceImpl extends ServiceImpl<UserHabitDao, UserHabit> implements UserHabitService {

    @Autowired
    EmployeeService employeeService;
    @Autowired
    DailyReportService dailyReportService;
    @Autowired
    DailyWorkDetailService dailyWorkDetailService;
    @Autowired
    PositionPlanDao positionPlanDao;

    @Override
    public void updateUserHabits() {
        // 查询所有用户
        List<Employee> list = employeeService.list();
        for (Employee employee : list) {
            // 查询用户近七天内所有提交的日报主体
            List<DailyReportVO> dailyReportList = dailyReportService.getDailyReportOneWeek(employee.getNtNumber());
            if (dailyReportList != null && dailyReportList.size() > 0){
                // 统计用户最近提交内容
                for (DailyReportVO dailyReportVO : dailyReportList) {
                    List<DailyWorkDetail> dailyWorkDetailList = dailyReportVO.getDailyWorkDetailList();
                    for (DailyWorkDetail dailyWorkDetail : dailyWorkDetailList) {
                        // 查询该用户是否有该习惯数据
                        UserHabit userHabit = this.getOne(new QueryWrapper<UserHabit>().eq("user_id", employee.getId()).eq("content",dailyWorkDetail.getContent()));
                        if (userHabit == null){
                            userHabit = new UserHabit();
                            userHabit.setUserId(employee.getId());
                            userHabit.setContent(dailyWorkDetail.getContent());
                            PositionPlan plan = positionPlanDao.selectOne(new QueryWrapper<PositionPlan>()
                                    .eq("classify", dailyWorkDetail.getContent()).eq("post_id", employee.getPostId()));
                            userHabit.setCode(plan.getCode());
                            userHabit.setSubCount(1);
                            this.save(userHabit);
                        }else {
                            userHabit.setSubCount(userHabit.getSubCount() + 1);
                            this.updateById(userHabit);
                        }
                    }
                }
            }
        }
    }
}
