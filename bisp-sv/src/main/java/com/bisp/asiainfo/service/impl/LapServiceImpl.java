package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.LapDao;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.LapInfo;
import com.bisp.asiainfo.service.DepartmentService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.service.LapService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class LapServiceImpl extends ServiceImpl<LapDao, LapInfo> implements LapService {

    @Autowired
    private LapDao lapDao;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private DepartmentService departmentService;


    @Override
    public boolean add(LapInfo lap) {
        return lapDao.add(lap);
    }


    @Override
    public Boolean delete(int lapId) {
        return lapDao.deleteById(lapId) > 0;
    }


    @Override
    public int update(LapInfo lap) {
        QueryWrapper<LapInfo> lapInfoQueryWrapper = new QueryWrapper<>();
        lapInfoQueryWrapper.eq("lap_id", lap.getLapId());
        return lapDao.update(lap, lapInfoQueryWrapper);
    }

    @Override
    public AjaxResult get(String ntNumber) {

        if (ntNumber != null) {
            QueryWrapper<LapInfo> lapInfoQueryWrapper = new QueryWrapper<LapInfo>().eq("nt_number", ntNumber);
            return (AjaxResult) lapDao.selectList(lapInfoQueryWrapper);
        }
        return AjaxResult.error("ntNumber不能为空");
    }


    @Override
    public List<LapInfo> getAll() {


        return lapDao.getAll();
    }

    @Override
    public List<LapInfo> getAllWithReviewerName() {
        List<LapInfo> lapInfos = lapDao.getAll();
        for (LapInfo lap : lapInfos) {
            String reviewerName = getReviewerName(Math.toIntExact(lap.getReviewerId()));
            lap.setReviewerName(reviewerName); // 假设 LapInfo 类中有 setReviewerName 方法
        }
        return lapInfos;
    }

    @Override
    public List<LapInfo> getAllWithReviewerNameAndDept() {
        List<LapInfo> lapInfos = lapDao.getAll();
        for (LapInfo lap : lapInfos) {
            String reviewerName = getReviewerName(Math.toIntExact(lap.getReviewerId()));
            String deptName = getDeptName(lap.getPostId());
            lap.setReviewerName(reviewerName);
            lap.setDeptName(deptName);
        }
        return lapInfos;
    }

    @Override
    public List<LapInfo> getByntNumber(String ntNumber) {

        return lapDao.getByntNumber(ntNumber);
    }

    private String getDeptName(Long postId) {
        QueryWrapper<DepartmentPosition> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", postId);
        DepartmentPosition position = departmentService.getOne(queryWrapper);
        return position.getDept();
    }


    private String getReviewerName(int reviewerId) {
        QueryWrapper<Employee> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", reviewerId);
        Employee employee = employeeService.getOne(queryWrapper);
        return employee.getName();
    }
}


