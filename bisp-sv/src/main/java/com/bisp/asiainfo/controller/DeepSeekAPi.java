package com.bisp.asiainfo.controller;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping(value = "/DeepSeekApi")
public class DeepSeekAPi {

    @Value("${deepseek.base.url}")
    private String BASE_URL;

    @Value("${deepseek.api.key}")
    private String API_KEY;

    private RestTemplate restTemplate = new RestTemplate();

    @PostMapping("/chat")
    public String chat(@RequestBody JSONObject request) {
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            return "{\"error\":\"deepseek.api.key 未配置\"}";
        }
        String url = BASE_URL + "/chat";
        request.set("api_key", API_KEY);
        String response = restTemplate.postForObject(url, request.toString(), String.class);
        JSONObject jsonResponse = new JSONObject(response);
        JSONArray messages = jsonResponse.getJSONArray("messages");
        String assistantMessage = messages.get(0).toString();
        return assistantMessage;
    }
}
