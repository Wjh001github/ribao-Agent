//package com.bisp.base.core.controller;
//// UnsubmittedReportJobHandler.java
//
//import com.bisp.asiainfo.service.NotificationService;
//import com.bisp.asiainfo.service.ReportService;
//import com.xxl.job.core.biz.model.ReturnT;
//import com.xxl.job.core.handler.annotation.XxlJob;
//import com.xxl.job.core.log.XxlJobLogger;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//
//@Component
//public class UnsubmittedReportJobHandler {
//    private static Logger logger = LoggerFactory.getLogger(UnsubmittedReportJobHandler.class);
//
//    @Autowired
//    private ReportService reportService;
//
//    @Autowired
//    private NotificationService notificationService;
//
//    /**
//     * 检查前一天未提交日报的员工并发送提醒
//     * 调度时间：每天上午9点
//     */
//    @XxlJob("unsubmittedReportJobHandler")
//    public ReturnT<String> execute(String param) {
//        try {
//            XxlJobLogger.log("开始执行未提交日报检查任务 - " + getCurrentTime());
//            // 获取前一天未提交日报的员工列表
//            List<UnsubmittedEmployee> unsubmittedEmployees = reportService.getUnsubmittedEmployees();
//            if (unsubmittedEmployees != null && !unsubmittedEmployees.isEmpty()) {
//                XxlJobLogger.log("发现 " + unsubmittedEmployees.size() + " 名员工未提交日报");
//                // 发送提醒通知
//                sendUnsubmittedReminder(unsubmittedEmployees);
//                XxlJobLogger.log("未提交日报提醒发送完成");
//                return ReturnT.SUCCESS;
//            } else {
//                XxlJobLogger.log("没有发现未提交日报的员工");
//                return ReturnT.SUCCESS;
//            }
//        } catch (Exception e) {
//            XxlJobLogger.log("检查未提交日报时发生错误: " + e.getMessage());
//            logger.error("检查未提交日报时发生错误", e);
//            return ReturnT.FAIL;
//        }
//    }
//
//    /**
//     * 发送未提交日报提醒
//     */
//    private void sendUnsubmittedReminder(List<UnsubmittedEmployee> employees) {
//        int successCount = 0;
//        int failCount = 0;
//        for (UnsubmittedEmployee employee : employees) {
//            try {
//                String email = employee.getEmail();
//                if (email == null || email.isEmpty()) {
//                    // 如果没有邮箱，使用NT账号作为邮箱前缀
//                    email = employee.getNtNumber() + "@company.com";
//                }
//                notificationService.sendUnsubmittedReminder(
//                        employee.getEmployeeName(),
//                        employee.getNtNumber(),
//                        email
//                );
//                XxlJobLogger.log("成功发送提醒给员工: " + employee.getEmployeeName() +
//                        " (" + employee.getNtNumber() + ")");
//                successCount++;
//            } catch (Exception e) {
//                XxlJobLogger.log("发送提醒给员工失败: " + employee.getEmployeeName() +
//                        " - 错误: " + e.getMessage());
//                logger.error("发送提醒给员工失败: " + employee.getEmployeeName(), e);
//                failCount++;
//            }
//        }
//
//        XxlJobLogger.log("提醒发送统计 - 成功: " + successCount + ", 失败: " + failCount);
//    }
//
//    private String getCurrentTime() {
//        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//    }
//}
