package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.DepartmentPositionDao;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.dao.ProblemFeedbackDao;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.ProblemFeedback;
import com.bisp.asiainfo.service.ProblemFeedbackService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ProblemFeedbackServiceImpl extends ServiceImpl<ProblemFeedbackDao, ProblemFeedback>
        implements ProblemFeedbackService {

    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    private DepartmentPositionDao departmentPositionDao;

    @Override
    public boolean canAccessSupervisorView(Long employeeId) {
        Integer count = employeeDao.selectCount(
                new QueryWrapper<Employee>().eq("reviewer_id", employeeId).eq("status", 1));
        return count != null && count > 0;
    }

    @Override
    public List<ProblemFeedback> listVisible(Long employeeId) {
        if (canAccessSupervisorView(employeeId)) {
            return baseMapper.listByDirectLeader(employeeId);
        }
        return baseMapper.selectList(
                new QueryWrapper<ProblemFeedback>().eq("employee_id", employeeId)
                        .orderByDesc("created_at"));
    }

    @Override
    public AjaxResult submit(ProblemFeedback feedback, Long employeeId) {
        Employee emp = employeeDao.selectById(employeeId);
        if (emp == null) {
            return AjaxResult.error("提交失败：当前登录用户无效", null);
        }
        if (feedback.getTitle() == null || feedback.getTitle().trim().isEmpty()) {
            return AjaxResult.error("请填写反馈标题", null);
        }
        if (feedback.getContent() == null || feedback.getContent().trim().isEmpty()) {
            return AjaxResult.error("请填写反馈内容", null);
        }
        DepartmentPosition position = departmentPositionDao.selectById(emp.getPostId());
        feedback.setEmployeeId(employeeId);
        feedback.setSubmitterName(emp.getName());
        feedback.setSubmitterNt(emp.getNtNumber());
        feedback.setDepartment(position != null ? position.getDept() : "");
        feedback.setStatus(0);
        feedback.setCreatedAt(new Date());
        feedback.setUpdatedAt(new Date());
        save(feedback);
        return AjaxResult.success("提交成功", feedback);
    }

    @Override
    public AjaxResult markHandled(Long id, Long handlerId, String comment) {
        ProblemFeedback row = getById(id);
        if (row == null) {
            return AjaxResult.error("反馈记录不存在", null);
        }
        Employee handler = employeeDao.selectById(handlerId);
        if (handler == null || !canAccessSupervisorView(handlerId)) {
            return AjaxResult.error("仅上级可处理下属的反馈", null);
        }
        Employee submitter = employeeDao.selectById(row.getEmployeeId());
        if (submitter == null || !handlerId.equals(submitter.getReviewerId())) {
            return AjaxResult.error("您无权处理该条反馈", null);
        }
        row.setStatus(1);
        row.setHandlerId(handlerId);
        row.setHandlerComment(comment);
        row.setUpdatedAt(new Date());
        updateById(row);
        return AjaxResult.success("已标记为已处理", row);
    }
}
