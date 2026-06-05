package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bisp.asiainfo.dao.BusinessTripDirectiveDao;
import com.bisp.asiainfo.dao.BusinessTripInstanceDao;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.dao.EmployeeLeaveDao;
import com.bisp.asiainfo.dao.RibaoAssistantAuditLogDao;
import com.bisp.asiainfo.entity.*;
import com.bisp.asiainfo.service.BusinessTripService;
import com.bisp.asiainfo.service.EmployeeLeaveService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.service.LapService;
import com.bisp.asiainfo.service.NotificationService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class BusinessTripServiceImpl implements BusinessTripService {

    private static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private BusinessTripDirectiveDao directiveDao;
    @Autowired
    private BusinessTripInstanceDao instanceDao;
    @Autowired
    private RibaoAssistantAuditLogDao auditLogDao;
    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    private EmployeeLeaveService employeeLeaveService;
    @Autowired
    private EmployeeLeaveDao employeeLeaveDao;
    @Autowired
    private LapService lapService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    public AjaxResult createDirective(HashMap<String, Object> input) {
        Employee issuer = UserInfo.getCurrentUser();
        if (issuer == null) {
            return AjaxResult.error("未登录", null);
        }
        List<String> targets = toStringList(input.get("targetNtNumbers"));
        if (targets.isEmpty()) {
            return AjaxResult.error("targetNtNumbers 不能为空", null);
        }
        Integer durationDays = toInt(input.get("durationDays"));
        if (durationDays == null || durationDays < 1) {
            return AjaxResult.error("durationDays 须 >= 1", null);
        }
        LocalDate anchor = resolveAnchorDate(input);
        if (anchor == null) {
            return AjaxResult.error("anchorDate 或 anchorExpression 无效", null);
        }

        BusinessTripDirective d = new BusinessTripDirective();
        d.setIssuerEmployeeId(issuer.getId());
        d.setIssuerNtNumber(issuer.getNtNumber());
        d.setTargetNtNumbers(String.join(",", targets));
        d.setAnchorDate(toDate(anchor));
        d.setDurationDays(durationDays);
        d.setDayCountMode(strOr(input.get("dayCountMode"), "CALENDAR"));
        d.setDestination(str(input.get("destination")));
        d.setCompanionNt(str(input.get("companionNt")));
        d.setRawText(str(input.get("rawText")));
        d.setSource(strOr(input.get("source"), "MANUAL"));
        d.setStatus("ACTIVE");
        d.setCreatedAt(new Date());
        d.setUpdatedAt(new Date());
        LocalDate expire = anchor.plusDays(7);
        d.setExpireAt(Date.from(expire.atStartOfDay(SHANGHAI).toInstant()));
        directiveDao.insert(d);

        HashMap<String, Object> data = new HashMap<>();
        data.put("directiveId", d.getId());
        data.put("anchorDate", anchor.format(DATE_FMT));
        data.put("status", d.getStatus());
        return AjaxResult.success("指令已创建", data);
    }

    @Override
    public AjaxResult getActiveDirectives() {
        Employee user = UserInfo.getCurrentUser();
        if (user == null) {
            return AjaxResult.error("未登录", null);
        }
        return AjaxResult.success("查询成功", directiveDao.findActiveForNt(user.getNtNumber()));
    }

    @Override
    public AjaxResult preview(HashMap<String, Object> input) {
        Employee user = UserInfo.getCurrentUser();
        if (user == null) {
            return AjaxResult.error("未登录", null);
        }
        String utterance = str(input.get("utterance"));
        HashMap<String, Object> result = buildPlan(user, utterance, input);
        saveAudit(user.getNtNumber(), utterance, result, null, "PREVIEW", str(input.get("sessionId")));
        return AjaxResult.success("预览成功", result);
    }

    @Override
    @Transactional
    public AjaxResult execute(HashMap<String, Object> input, String sessionId) {
        Employee user = UserInfo.getCurrentUser();
        if (user == null) {
            return AjaxResult.error("未登录", null);
        }
        if (!Boolean.TRUE.equals(input.get("confirmed"))) {
            return AjaxResult.error("须 confirmed=true 才能执行", null);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> planMap = input.get("plan") instanceof Map
                ? (Map<String, Object>) input.get("plan")
                : input;
        @SuppressWarnings("unchecked")
        Map<String, Object> options = input.get("options") instanceof Map
                ? (Map<String, Object>) input.get("options")
                : defaultOptions();

        String planNt = str(planMap.get("ntNumber"));
        if (!planNt.isEmpty()
                && !planNt.equalsIgnoreCase(user.getNtNumber())
                && !planNt.equals(user.getName())) {
            return AjaxResult.error("仅可为本人办理出差（请使用本人账号，勿填他人姓名）", null);
        }
        planMap.put("ntNumber", user.getNtNumber());
        planMap.put("name", user.getName());

        LocalDate start = parseLocalDate(str(planMap.get("startDate")));
        LocalDate end = parseLocalDate(str(planMap.get("endDate")));
        Integer durationDays = toInt(planMap.get("durationDays"));
        if (start == null || end == null || durationDays == null) {
            return AjaxResult.error("计划缺少 startDate/endDate/durationDays", null);
        }

        Long directiveId = toLong(input.get("directiveId"));
        if (directiveId == null) {
            directiveId = toLong(planMap.get("directiveId"));
        }

        String department = resolveDepartment(user.getNtNumber());
        String companionNt = str(planMap.get("companionNt"));
        String companionName = str(planMap.get("companionName"));
        if (companionName.isEmpty() && !companionNt.isEmpty()) {
            companionName = resolveEmployeeName(companionNt);
        }
        if (companionNt.isEmpty() && user.getReviewerId() != null) {
            Employee reviewer = employeeDao.selectById(user.getReviewerId());
            if (reviewer != null) {
                companionNt = reviewer.getNtNumber();
                companionName = reviewer.getName();
            }
        }

        BusinessTripInstance inst = new BusinessTripInstance();
        inst.setEmployeeId(user.getId());
        inst.setNtNumber(user.getNtNumber());
        inst.setName(user.getName());
        inst.setDirectiveId(directiveId);
        inst.setCompanionNt(companionNt);
        inst.setCompanionName(companionName);
        inst.setDestination(str(planMap.get("destination")));
        inst.setStartDate(toDateTime(start, false));
        inst.setEndDate(toDateTime(end, true));
        inst.setDurationDays(durationDays);
        inst.setDayCountMode(strOr(planMap.get("dayCountMode"), "CALENDAR"));
        inst.setWorkflowStatus("EXECUTED");
        try {
            inst.setParseSnapshot(objectMapper.writeValueAsString(planMap));
        } catch (Exception ignored) {
            inst.setParseSnapshot("{}");
        }
        inst.setCreatedAt(new Date());

        Long leaveId = null;
        Integer lapId = null;
        Long noticeId = null;
        Integer replacedLeaveCount = null;
        @SuppressWarnings("unchecked")
        List<Long> replacedLeaveIds = null;

        if (bool(options.get("createLeave"), true)) {
            EmployeeLeave leave = new EmployeeLeave();
            leave.setName(user.getName());
            leave.setEmployeeId(user.getId());
            leave.setNtNumber(user.getNtNumber());
            leave.setJobNumber(user.getJobNumber());
            leave.setDepartment(department);
            leave.setLeaveType(toInt(planMap.get("leaveType")) != null ? toInt(planMap.get("leaveType")) : 2);
            leave.setStartDate(inst.getStartDate());
            leave.setEndDate(inst.getEndDate());
            leave.setRemarks(strOr(planMap.get("leaveRemarks"),
                    "[出差] " + (inst.getDestination().isEmpty() ? "" : inst.getDestination())));
            leave.setReplaceOverlapping(true);
            AjaxResult leaveResult = employeeLeaveService.addEmployeeLeave(leave, true);
            if (!isSuccess(leaveResult)) {
                return leaveResult;
            }
            Object leaveData = leaveResult.get(AjaxResult.DATA_TAG);
            if (leaveData instanceof Map) {
                Map<String, Object> ld = (Map<String, Object>) leaveData;
                replacedLeaveCount = toInt(ld.get("replacedCount"));
                Object ids = ld.get("replacedLeaveIds");
                if (ids instanceof List) {
                    replacedLeaveIds = new ArrayList<>();
                    for (Object id : (List<?>) ids) {
                        Long lid = toLong(id);
                        if (lid != null) {
                            replacedLeaveIds.add(lid);
                        }
                    }
                }
            }
            EmployeeLeave latest = employeeLeaveDao.selectOne(
                    new QueryWrapper<EmployeeLeave>()
                            .eq("nt_number", user.getNtNumber())
                            .orderByDesc("id")
                            .last("LIMIT 1"));
            leaveId = latest != null ? latest.getId() : null;
            inst.setLeaveId(leaveId);
        }

        if (bool(options.get("createReimbursement"), true)) {
            @SuppressWarnings("unchecked")
            Map<String, Object> reimb = planMap.get("reimbursement") instanceof Map
                    ? (Map<String, Object>) planMap.get("reimbursement")
                    : Collections.emptyMap();
            LapInfo lap = new LapInfo();
            lap.setName(user.getName());
            lap.setNtNumber(user.getNtNumber());
            lap.setLapState(0);
            lap.setAction(strOr(reimb.get("action"), "差旅报销"));
            lap.setStartTime(inst.getStartDate());
            lap.setEndTime(inst.getEndDate());
            lap.setDuration(durationDays.doubleValue());
            lap.setReimbursementContent(strOr(reimb.get("content"),
                    "差旅费-" + strOr(inst.getDestination(), "出差") + " [待填写/预估]"));
            if (user.getReviewerId() != null) {
                lap.setReviewerId(user.getReviewerId());
            }
            if (user.getPostId() != null) {
                lap.setPostId(user.getPostId());
            }
            lapService.add(lap);
            List<LapInfo> laps = lapService.getByntNumber(user.getNtNumber());
            lapId = laps.stream()
                    .map(LapInfo::getLapId)
                    .filter(Objects::nonNull)
                    .max(Integer::compareTo)
                    .orElse(null);
            inst.setLapId(lapId);
        }

        if (bool(options.get("notifyManagers"), true)) {
            Notification n = new Notification();
            n.setTitle("出差备案：" + user.getName());
            n.setContent(buildManagerNoticeContent(user, inst, leaveId, lapId));
            n.setCategory("行政通知");
            n.setStatus("已发布");
            n.setPublisher(user.getName());
            n.setPublishingUnit(department);
            n.setPublishTime(new java.util.Date());
            n.setReadCount(0);
            noticeId = (long) notificationService.addNotification(n);
            inst.setNoticeId(noticeId);
        }

        instanceDao.insert(inst);

        if (directiveId != null) {
            BusinessTripDirective d = directiveDao.selectById(directiveId);
            if (d != null && "ACTIVE".equals(d.getStatus())) {
                d.setStatus("CONSUMED");
                d.setConsumedByInstanceId(inst.getId());
                d.setUpdatedAt(new Date());
                directiveDao.updateById(d);
            }
        }

        HashMap<String, Object> auditPayload = new HashMap<>(input);
        auditPayload.put("instanceId", inst.getId());
        Long auditId = saveAudit(user.getNtNumber(), str(input.get("rawUtterance")),
                auditPayload, inst.getId(), "EXECUTE", sessionId);

        HashMap<String, Object> data = new HashMap<>();
        data.put("instanceId", inst.getId());
        data.put("leaveId", leaveId);
        data.put("lapId", lapId);
        data.put("noticeId", noticeId);
        data.put("directiveStatus", directiveId != null ? "CONSUMED" : null);
        data.put("auditLogId", auditId);
        if (replacedLeaveCount != null && replacedLeaveCount > 0) {
            data.put("replacedCount", replacedLeaveCount);
            data.put("replacedLeaveIds", replacedLeaveIds);
        }
        String successMsg = replacedLeaveCount != null && replacedLeaveCount > 0
                ? "出差申报已办理（已覆盖 " + replacedLeaveCount + " 条重叠请假）"
                : "出差申报已办理（草稿/待审）";
        return AjaxResult.success(successMsg, data);
    }

    @Override
    public AjaxResult getInstance(Long id) {
        BusinessTripInstance inst = instanceDao.selectById(id);
        if (inst == null) {
            return AjaxResult.error("实例不存在", null);
        }
        Employee user = UserInfo.getCurrentUser();
        if (user != null && !user.getNtNumber().equalsIgnoreCase(inst.getNtNumber())) {
            return AjaxResult.error("无权查看", null);
        }
        return AjaxResult.success("查询成功", inst);
    }

    private HashMap<String, Object> buildPlan(Employee user, String utterance, Map<String, Object> input) {
        HashMap<String, Object> result = new HashMap<>();
        List<String> missing = new ArrayList<>();

        BusinessTripDirective directive = null;
        Long directiveId = toLong(input.get("directiveId"));
        if (directiveId != null) {
            directive = directiveDao.selectById(directiveId);
        }
        if (directive == null) {
            List<BusinessTripDirective> active = directiveDao.findActiveForNt(user.getNtNumber());
            if (!active.isEmpty()) {
                directive = active.get(0);
            }
        }

        LocalDate start = null;
        Integer durationDays = toInt(input.get("durationDays"));
        String destination = str(input.get("destination"));
        String companionNt = str(input.get("companionNt"));
        String companionName = str(input.get("companionName"));

        if (directive != null) {
            start = directive.getAnchorDate().toInstant().atZone(SHANGHAI).toLocalDate();
            if (durationDays == null) {
                durationDays = directive.getDurationDays();
            }
            if (destination.isEmpty()) {
                destination = str(directive.getDestination());
            }
            if (companionNt.isEmpty()) {
                companionNt = str(directive.getCompanionNt());
            }
        }

        if (start == null) {
            if (containsTomorrow(utterance) || "TOMORROW".equalsIgnoreCase(str(input.get("anchorExpression")))) {
                start = LocalDate.now(SHANGHAI).plusDays(1);
            } else if (!str(input.get("startDate")).isEmpty()) {
                start = parseLocalDate(str(input.get("startDate")));
            }
        }
        if (durationDays == null && utterance != null) {
            durationDays = parseDurationFromText(utterance);
        }
        if (destination.isEmpty() && utterance != null) {
            destination = parseDestinationFromText(utterance);
        }
        if (destination.isEmpty() && utterance != null) {
            destination = parseCityFromUtterance(utterance);
        }
        if (start == null && durationDays != null) {
            start = LocalDate.now(SHANGHAI).plusDays(1);
        }
        String purpose = parsePurposeFromText(utterance);
        if (companionName.isEmpty() && utterance != null) {
            String parsedCompanion = parseCompanionFromText(utterance);
            if (!parsedCompanion.isEmpty()) {
                companionName = parsedCompanion;
            }
        }

        LocalDate end = null;
        if (start != null && durationDays != null && durationDays >= 1) {
            end = start.plusDays(durationDays - 1L);
        }

        if (start == null) {
            missing.add("出发日期（如：明天、6月5日）");
        }
        if (durationDays == null) {
            missing.add("出差天数（如：3天）");
        }

        boolean destinationUnknown = destination.isEmpty();
        String destinationDisplay = destinationUnknown ? "未指定地点" : destination;
        if (!destinationUnknown && (purpose.equals(destination) || purpose.equals(destinationDisplay))) {
            purpose = "";
        }

        if (companionNt.isEmpty() && user.getReviewerId() != null) {
            Employee reviewer = employeeDao.selectById(user.getReviewerId());
            if (reviewer != null) {
                companionNt = reviewer.getNtNumber();
                companionName = reviewer.getName();
            }
        } else if (!companionNt.isEmpty() && companionName.isEmpty()) {
            companionName = resolveEmployeeName(companionNt);
        }

        HashMap<String, Object> plan = new HashMap<>();
        plan.put("ntNumber", user.getNtNumber());
        plan.put("name", user.getName());
        if (start != null) {
            plan.put("startDate", start.format(DATE_FMT));
        }
        if (end != null) {
            plan.put("endDate", end.format(DATE_FMT));
        }
        plan.put("durationDays", durationDays);
        plan.put("dayCountMode", "CALENDAR");
        plan.put("destination", destinationDisplay);
        plan.put("destinationUnknown", destinationUnknown);
        plan.put("purpose", purpose);
        plan.put("companionNt", companionNt);
        plan.put("companionName", companionName);
        plan.put("leaveType", 2);
        plan.put("leaveRemarks", buildLeaveRemarks(user.getName(), companionName, destinationDisplay, start, end, durationDays, purpose));

        int dailyRate = estimateDailyRate(destinationDisplay, destinationUnknown);
        int estimatedTotal = durationDays != null ? dailyRate * durationDays : 0;
        plan.put("estimatedDailyRate", dailyRate);
        plan.put("estimatedTotal", estimatedTotal);

        HashMap<String, Object> reimb = new HashMap<>();
        reimb.put("action", "差旅报销");
        reimb.put("estimatedDailyRate", dailyRate);
        reimb.put("estimatedTotal", estimatedTotal);
        reimb.put("content", String.format("差旅费-%s 预估 %d元/天×%d天=%d元（草稿，可再改）",
                destinationDisplay, dailyRate, durationDays != null ? durationDays : 0, estimatedTotal));
        plan.put("reimbursement", reimb);

        HashMap<String, Object> noticeDraft = new HashMap<>();
        noticeDraft.put("title", "出差通知：" + user.getName() + (destinationUnknown ? "" : "赴" + destinationDisplay));
        noticeDraft.put("content", buildNoticeDraftContent(user.getName(), companionName, start, end, durationDays,
                destinationDisplay, purpose, dailyRate, estimatedTotal));
        noticeDraft.put("category", "行政通知");
        noticeDraft.put("status", "已发布");
        noticeDraft.put("publisher", user.getName());
        plan.put("noticeDraft", noticeDraft);
        if (directive != null) {
            plan.put("directiveId", directive.getId());
        }

        String leaveOverlap = checkLeaveOverlap(user.getNtNumber(), start, end);
        boolean ready = missing.isEmpty() && start != null && durationDays != null;
        result.put("ready", ready);
        result.put("missingFields", missing);
        result.put("leaveOverlap", leaveOverlap);
        result.put("willReplaceLeave", !leaveOverlap.isEmpty());
        result.put("matchedDirectiveId", directive != null ? directive.getId() : null);
        result.put("plan", plan);
        result.put("summary", formatPlanSummary(plan));
        if (!missing.isEmpty()) {
            result.put("confirmPrompt", "信息还不完整，请补充：" + String.join("、", missing) + "。补齐后我会给出确认按钮。");
        } else {
            StringBuilder prompt = new StringBuilder("请核对出差安排：\n").append(result.get("summary"));
            if (destinationUnknown) {
                prompt.append("\n（未说明目的地，已按默认 300 元/天预估；若为一线城市可按 600 元/天，请补充城市后重新发送）");
            }
            if (!leaveOverlap.isEmpty()) {
                prompt.append("\n\n⚠ 与现有请假时间重叠：").append(leaveOverlap);
                prompt.append("\n确认办理后将**自动覆盖**上述旧请假记录，并写入本次出差请假。");
            }
            prompt.append("\n核对无误后请点击「确认办理出差」或回复「确认办理」。");
            result.put("confirmPrompt", prompt.toString());
        }
        return result;
    }

    private Long saveAudit(String triggerNt, String utterance, Object parsed, Long instanceId,
                           String actionType, String sessionId) {
        RibaoAssistantAuditLog log = new RibaoAssistantAuditLog();
        log.setTriggerNt(triggerNt);
        log.setRawUtterance(utterance);
        log.setActionType(actionType);
        log.setSessionId(sessionId);
        log.setBusinessTripInstanceId(instanceId);
        if (parsed instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) parsed;
            log.setDirectiveId(toLong(m.get("matchedDirectiveId")));
            if (log.getDirectiveId() == null) {
                log.setDirectiveId(toLong(m.get("directiveId")));
            }
        }
        try {
            log.setParsedJson(objectMapper.writeValueAsString(parsed));
        } catch (Exception e) {
            log.setParsedJson(String.valueOf(parsed));
        }
        log.setCreatedAt(new Date());
        auditLogDao.insert(log);
        return log.getId();
    }

    private String buildLeaveRemarks(String name, String companion, String dest,
                                     LocalDate start, LocalDate end, Integer days, String purpose) {
        StringBuilder sb = new StringBuilder("[出差]");
        if (!companion.isEmpty()) {
            sb.append(" 与").append(companion);
        }
        if (!dest.isEmpty() && !"未指定地点".equals(dest)) {
            sb.append(" 赴").append(dest);
        }
        if (start != null && end != null) {
            sb.append(" ").append(start.format(DATE_FMT)).append("至").append(end.format(DATE_FMT));
        }
        if (days != null) {
            sb.append(" 共").append(days).append("天(自然日含首尾)");
        }
        if (!purpose.isEmpty()) {
            sb.append(" 事由:").append(purpose);
        }
        return sb.toString();
    }

    private String buildNoticeDraftContent(String name, String companion, LocalDate start,
                                           LocalDate end, Integer days, String dest, String purpose,
                                           int dailyRate, int estimatedTotal) {
        StringBuilder sb = new StringBuilder();
        sb.append("【出差通知】").append(name);
        if (!companion.isEmpty()) {
            sb.append("与").append(companion);
        }
        sb.append("将于");
        if (start != null && end != null) {
            sb.append(start.format(DATE_FMT)).append("至").append(end.format(DATE_FMT));
        }
        if (days != null) {
            sb.append("（共").append(days).append("天，自然日含首尾）");
        }
        sb.append("出差");
        if (!dest.isEmpty() && !"未指定地点".equals(dest)) {
            sb.append("至").append(dest);
        }
        sb.append("。");
        if (!purpose.isEmpty()) {
            sb.append("事由：").append(purpose).append("。");
        }
        sb.append("差旅预估：").append(dailyRate).append("元/天，合计约").append(estimatedTotal).append("元（草稿）。");
        sb.append("系统将同步创建请假（待审）与报销草稿，请领导知悉。");
        return sb.toString();
    }

    private String buildManagerNoticeContent(Employee user, BusinessTripInstance inst,
                                             Long leaveId, Integer lapId) {
        return String.format(
                "【出差备案】%s（%s）与%s将于 %s 至 %s 出差%s，共 %d 天（自然日含首尾）。请假单 #%s（待审），报销草稿 #%s（未报销）。",
                user.getName(),
                user.getNtNumber(),
                strOr(inst.getCompanionName(), "—"),
                formatDate(inst.getStartDate()),
                formatDate(inst.getEndDate()),
                inst.getDestination().isEmpty() || "未指定地点".equals(inst.getDestination())
                        ? "" : "（" + inst.getDestination() + "）",
                inst.getDurationDays(),
                leaveId != null ? leaveId : "—",
                lapId != null ? lapId : "—"
        );
    }

    private int estimateDailyRate(String destination, boolean destinationUnknown) {
        if (destinationUnknown || destination == null || destination.isEmpty()) {
            return 300;
        }
        String d = destination;
        if (d.contains("北京") || d.contains("上海") || d.contains("深圳") || d.contains("广州")
                || d.contains("香港") || d.contains("澳门")) {
            return 600;
        }
        return 300;
    }

    private String parsePurposeFromText(String text) {
        if (text == null) {
            return "";
        }
        java.util.regex.Matcher m1 = java.util.regex.Pattern.compile("(?:去|到).+?(?:出差|办事)(.+?)(?:，|。|$)").matcher(text);
        if (m1.find()) {
            String p = m1.group(1).trim();
            if (p.length() >= 2 && !p.matches(".*\\d+\\s*天.*")) {
                return p;
            }
        }
        java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("(?:为了|用于|目的是|去)([^，。\\s]{2,30})").matcher(text);
        if (m2.find()) {
            return m2.group(1).trim();
        }
        return "";
    }

    private String parseCompanionFromText(String text) {
        if (text == null) {
            return "";
        }
        java.util.regex.Matcher m1 = java.util.regex.Pattern.compile("和([\\u4e00-\\u9fa5]{2,6})(?:一起|同行|去|到)").matcher(text);
        if (m1.find()) {
            return m1.group(1).trim();
        }
        java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("与([\\u4e00-\\u9fa5]{2,6})(?:一起|同行)").matcher(text);
        if (m2.find()) {
            return m2.group(1).trim();
        }
        return "";
    }

    private String formatPlanSummary(Map<String, Object> plan) {
        return String.format("出差人：%s\n同行：%s\n目的地：%s\n日期：%s 至 %s（%s天）\n事由：%s\n差旅预估：%s元/天，合计约%s元",
                str(plan.get("name")),
                strOr(plan.get("companionName"), "—"),
                str(plan.get("destination")),
                str(plan.get("startDate")),
                str(plan.get("endDate")),
                plan.get("durationDays") != null ? plan.get("durationDays").toString() : "—",
                strOr(plan.get("purpose"), "未说明"),
                plan.get("estimatedDailyRate") != null ? plan.get("estimatedDailyRate").toString() : "300",
                plan.get("estimatedTotal") != null ? plan.get("estimatedTotal").toString() : "0");
    }

    private LocalDate resolveAnchorDate(Map<String, Object> input) {
        if (!str(input.get("anchorDate")).isEmpty()) {
            return parseLocalDate(str(input.get("anchorDate")));
        }
        if ("TOMORROW".equalsIgnoreCase(str(input.get("anchorExpression")))) {
            return LocalDate.now(SHANGHAI).plusDays(1);
        }
        return null;
    }

    private boolean containsTomorrow(String text) {
        return text != null && (text.contains("明天") || text.contains("明日"));
    }

    private Integer parseDurationFromText(String text) {
        if (text == null) {
            return null;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*天").matcher(text);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        if (text.contains("三天") || text.contains("3天") || text.contains("三日")) {
            return 3;
        }
        if (text.contains("两天") || text.contains("2天") || text.contains("二天")) {
            return 2;
        }
        if (text.contains("一天") || text.contains("1天") || text.contains("一日")) {
            return 1;
        }
        return null;
    }

    private String checkLeaveOverlap(String ntNumber, LocalDate start, LocalDate end) {
        if (ntNumber == null || ntNumber.isEmpty() || start == null || end == null) {
            return "";
        }
        List<OverlapPeriod> overlaps = employeeLeaveDao.findWhetherReport(
                ntNumber, toDateTime(start, false), toDateTime(end, true));
        if (overlaps == null || overlaps.isEmpty()) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone(SHANGHAI));
        StringBuilder sb = new StringBuilder("重叠时间：");
        for (int i = 0; i < overlaps.size(); i++) {
            OverlapPeriod p = overlaps.get(i);
            if (i > 0) {
                sb.append("；");
            }
            sb.append(sdf.format(p.getStartDate())).append(" 至 ").append(sdf.format(p.getEndDate()));
        }
        return sb.toString();
    }

    private String parseCityFromUtterance(String text) {
        if (text == null) {
            return "";
        }
        String[] cities = {"北京", "上海", "深圳", "广州", "杭州", "南京", "成都", "武汉", "西安", "重庆", "香港", "澳门"};
        for (String c : cities) {
            if (text.contains(c)) {
                return c;
            }
        }
        return "";
    }

    private String parseDestinationFromText(String text) {
        if (text == null) {
            return "";
        }
        java.util.regex.Matcher m1 = java.util.regex.Pattern.compile("去([\\u4e00-\\u9fa5]{2,10}?)(?:出差|办事)").matcher(text);
        if (m1.find()) {
            return m1.group(1).trim();
        }
        java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("到([\\u4e00-\\u9fa5]{2,10}?)(?:出差|办事)").matcher(text);
        if (m2.find()) {
            return m2.group(1).trim();
        }
        java.util.regex.Matcher m3 = java.util.regex.Pattern.compile("([\\u4e00-\\u9fa5]{2,6})出差").matcher(text);
        if (m3.find()) {
            String dest = m3.group(1).trim();
            if (!dest.contains("开始") && !dest.contains("明天")) {
                return dest;
            }
        }
        return "";
    }

    private String resolveDepartment(String ntNumber) {
        try {
            AjaxResult post = employeeService.getpostByNt(ntNumber);
            Object data = post.get("data");
            if (data instanceof Map) {
                Object dept = ((Map<?, ?>) data).get("department");
                if (dept != null) {
                    return dept.toString();
                }
            }
        } catch (Exception ignored) {
        }
        return "待确认";
    }

    private String resolveEmployeeName(String ntNumber) {
        List<Employee> list = employeeDao.selectByNt(ntNumber);
        if (list != null && !list.isEmpty()) {
            return list.get(0).getName();
        }
        return "";
    }

    private Map<String, Object> defaultOptions() {
        HashMap<String, Object> o = new HashMap<>();
        o.put("createLeave", true);
        o.put("createReimbursement", true);
        o.put("publishNotice", false);
        o.put("notifyManagers", true);
        return o;
    }

    private boolean bool(Object v, boolean def) {
        if (v == null) {
            return def;
        }
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        return Boolean.parseBoolean(v.toString());
    }

    private boolean isSuccess(AjaxResult r) {
        Object code = r.get("code");
        return code != null && (code.equals(200) || "200".equals(code.toString()));
    }

    private List<String> toStringList(Object o) {
        if (o == null) {
            return Collections.emptyList();
        }
        if (o instanceof List) {
            List<String> out = new ArrayList<>();
            for (Object item : (List<?>) o) {
                if (item != null && !item.toString().trim().isEmpty()) {
                    out.add(item.toString().trim());
                }
            }
            return out;
        }
        String s = o.toString().trim();
        if (s.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(s.split("\\s*,\\s*"));
    }

    private String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    private String strOr(Object o, String def) {
        String s = str(o);
        return s.isEmpty() ? def : s;
    }

    private Integer toInt(Object o) {
        if (o == null) {
            return null;
        }
        try {
            return Integer.parseInt(o.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long toLong(Object o) {
        if (o == null) {
            return null;
        }
        try {
            return Long.parseLong(o.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseLocalDate(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(s.substring(0, Math.min(10, s.length())), DATE_FMT);
        } catch (Exception e) {
            return null;
        }
    }

    private Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(SHANGHAI).toInstant());
    }

    private Date toDateTime(LocalDate d, boolean endOfDay) {
        if (endOfDay) {
            return Date.from(d.atTime(23, 59, 59).atZone(SHANGHAI).toInstant());
        }
        return Date.from(d.atStartOfDay(SHANGHAI).toInstant());
    }

    private String formatDate(Date d) {
        if (d == null) {
            return "—";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone(SHANGHAI));
        return sdf.format(d);
    }
}
