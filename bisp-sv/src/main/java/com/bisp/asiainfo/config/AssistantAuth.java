package com.bisp.asiainfo.config;

import com.bisp.base.core.domain.AjaxResult;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 助手专用接口（OpenClaw Hook）共享密钥校验。
 */
public final class AssistantAuth {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private AssistantAuth() {
    }

    public static boolean isValidKey(String configuredKey, String providedKey) {
        if (configuredKey == null || configuredKey.trim().isEmpty()) {
            return false;
        }
        if (providedKey == null || providedKey.trim().isEmpty()) {
            return false;
        }
        return constantTimeEquals(configuredKey.trim(), providedKey.trim());
    }

    public static void writeForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.print(MAPPER.writeValueAsString(AjaxResult.error(message, null)));
        out.flush();
    }

    public static boolean isAssistantPath(String requestUri) {
        if (requestUri == null) {
            return false;
        }
        return requestUri.contains("/notifications/publishByAssistant")
                || requestUri.contains("/assistant/businessTrip/executeByAssistant");
    }

    private static boolean constantTimeEquals(String a, String b) {
        byte[] ba = a.getBytes(StandardCharsets.UTF_8);
        byte[] bb = b.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(ba, bb);
    }
}
