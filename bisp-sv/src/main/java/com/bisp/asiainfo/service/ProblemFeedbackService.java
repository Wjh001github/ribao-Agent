package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.ProblemFeedback;
import com.bisp.base.core.domain.AjaxResult;

import java.util.List;

public interface ProblemFeedbackService extends IService<ProblemFeedback> {
    boolean canAccessSupervisorView(Long employeeId);

    List<ProblemFeedback> listVisible(Long employeeId);

    AjaxResult submit(ProblemFeedback feedback, Long employeeId);

    AjaxResult markHandled(Long id, Long handlerId, String comment);
}
