package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.service.BusinessTripService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/businessTrip")
public class BusinessTripController {

    @Autowired
    private BusinessTripService businessTripService;

    @PostMapping("/directive")
    public AjaxResult createDirective(@RequestBody HashMap<String, Object> input) {
        return businessTripService.createDirective(input);
    }

    @GetMapping("/directive/active")
    public AjaxResult getActiveDirectives() {
        return businessTripService.getActiveDirectives();
    }
}
