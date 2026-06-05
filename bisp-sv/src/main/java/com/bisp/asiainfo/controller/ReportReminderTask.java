//package com.bisp.asiainfo.controller;
//
//import com.bisp.asiainfo.entity.DailyReport;
//import com.bisp.asiainfo.service.ReportService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//
///**
// * 日报提醒任务类
// * 用于定时检查未提交日报的员工和未审批的日报
// */
//@Component
//public class ReportReminderTask {
//
//    @Autowired
//    private ReportService reportService;
//
//    /**
//     * 每天上午9点检查昨日未提交日报的员工
//     * cron表达式: 秒 分 时 日 月 周
//     */
//    @Scheduled(cron = "0 0 9 * * ?")
//    public void checkUnsubmittedReports() {
//        try {
//            // 获取昨天未提交日报的员工列表
//            List<DailyReport> unsubmittedEmployees = reportService.getUnsubmittedEmployees();
//
//            if (unsubmittedEmployees != null && !unsubmittedEmployees.isEmpty()) {
//                // 发送提醒通知（邮件、短信等）
//                sendUnsubmittedReminder(unsubmittedEmployees);
//
//                System.out.println("[" + getCurrentTime() + "] 发送未提交日报提醒给 " +
//                                 unsubmittedEmployees.size() + " 名员工");
//            }
//        } catch (Exception e) {
//            System.err.println("[" + getCurrentTime() + "] 检查未提交日报时发生错误: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * 每天上午10点和下午3点检查待审批的日报
//     */
//    @Scheduled(cron = "0 0 10,15 * * ?")
//    public void checkPendingApprovals() {
//        try {
//            // 获取待审批的日报列表
//            List<DailyReport> pendingReports = reportService.getUnsubmittedEmployees();
//
//            if (pendingReports != null && !pendingReports.isEmpty()) {
//                // 发送审批提醒给相关审批人
//                sendApprovalReminder(pendingReports);
//
//                System.out.println("[" + getCurrentTime() + "] 发送待审批提醒，涉及 " +
//                                 pendingReports.size() + " 份日报");
//            }
//        } catch (Exception e) {
//            System.err.println("[" + getCurrentTime() + "] 检查待审批日报时发生错误: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    private void sendApprovalReminder(List<DailyReport> pendingReports) {
//        for (DailyReport report : pendingReports) {
//            System.out.println("待审批日报 - 日报 #" + report.getId() +
//                             " 已提交，请审批");
//            // TODO: 集成实际的邮件或消息服务
//
//        }
//    }
//
//    /**
//     * 每周一上午9点发送周报提交提醒
//     */
//    @Scheduled(cron = "0 0 9 ? * MON")
//    public void sendWeeklyReportReminder() {
//        try {
//            // 发送周报提交提醒
//            sendWeeklyReminder();
//
//            System.out.println("[" + getCurrentTime() + "] 发送周报提交提醒");
//        } catch (Exception e) {
//            System.err.println("[" + getCurrentTime() + "] 发送周报提醒时发生错误: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * 检查超时未处理的日报（超过48小时）
//     */
//    @Scheduled(cron = "0 0 11 * * ?")
//    public void checkOverdueReports() {
//        try {
//            // 获取超过48小时未处理的日报
//            List<DailyReport> overdueReports = reportService.getUnsubmittedEmployeesBy48Time(48);
//
//            if (overdueReports != null && !overdueReports.isEmpty()) {
//                // 发送超时提醒给管理员
//                sendOverdueReminder(overdueReports);
//
//                System.out.println("[" + getCurrentTime() + "] 发送超时日报提醒，涉及 " +
//                                 overdueReports.size() + " 份日报");
//            }
//        } catch (Exception e) {
//            System.err.println("[" + getCurrentTime() + "] 检查超时日报时发生错误: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * 发送未提交日报提醒
//     * @param employees 未提交日报的员工列表
//     */
//    private void sendUnsubmittedReminder(List<DailyReport> employees) {
//        // 实际项目中可以集成邮件服务或短信服务
//        for (DailyReport employee : employees) {
//            System.out.println("发送提醒给员工: " + employee + " 请尽快提交日报");
//            // TODO: 集成实际的邮件或消息服务
////             emailService.sendEmail(employee.getEmail(), "日报提交提醒", "请尽快提交昨日日报");
//        }
//    }
//
////    /**
////     * 发送审批提醒
////     * @param reports 待审批的日报列表
////     */
////    private void sendApprovalReminder(List<DailyReport> reports) {
////        // 按审批人分组发送提醒
////        for (DailyReport report : reports) {
////            System.out.println("提醒审批人: " + report.getReviewer() +
////                             " 处理日报 #" + report.getId());
////            // TODO: 集成实际的邮件或消息服务
////            // notificationService.sendNotification(report.getReviewer(), "有待审批的日报");
////        }
////    }
//
//    /**
//     * 发送周报提醒
//     */
//    private void sendWeeklyReminder() {
//        System.out.println("发送周报提交提醒给所有员工");
//        // TODO: 集成实际的邮件或消息服务
//        // notificationService.broadcast("请在本周五前提交周报");
//    }
//
//    /**
//     * 发送超时提醒
//     * @param reports 超时的日报列表
//     */
//    private void sendOverdueReminder(List<DailyReport> reports) {
//        for (DailyReport report : reports) {
//            System.out.println("超时提醒 - 日报 #" + report.getId() +
//                             " 已超过48小时未处理，发送给管理员");
//            // TODO: 集成实际的邮件或消息服务
//            // adminNotificationService.sendOverdueAlert(report);
//        }
//    }
//
//    /**
//     * 获取当前时间字符串
//     * @return 格式化的当前时间
//     */
//    private String getCurrentTime() {
//        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//    }
//
//    // Getters and Setters
//    public ReportService getReportService() {
//        return reportService;
//    }
//
//    public void setReportService(ReportService reportService) {
//        this.reportService = reportService;
//    }
//}
