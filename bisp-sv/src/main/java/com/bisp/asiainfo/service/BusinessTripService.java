package com.bisp.asiainfo.service;

import com.bisp.base.core.domain.AjaxResult;

import java.util.HashMap;
import java.util.List;

public interface BusinessTripService {

    AjaxResult createDirective(HashMap<String, Object> input);

    AjaxResult getActiveDirectives();

    AjaxResult preview(HashMap<String, Object> input);

    AjaxResult execute(HashMap<String, Object> input, String sessionId);

    AjaxResult getInstance(Long id);
}
