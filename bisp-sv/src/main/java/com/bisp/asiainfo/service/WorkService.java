package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.WorkOrder;
import com.bisp.base.core.domain.AjaxResult;

public interface WorkService extends IService<WorkOrder> {
    AjaxResult createTable(WorkOrder work);

    AjaxResult DispatchWorkOrder(WorkOrder workOrder);

    AjaxResult SuspendWorkOrder(WorkOrder workOrder);

    AjaxResult EndWorkOrder(Long id);
}
