package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.asiainfo.entity.request.LoginRequestDto;
import com.bisp.asiainfo.service.LoginService;
import com.bisp.asiainfo.service.impl.MyUserDetailsService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;


@RestController
@RequestMapping(value = "/doLogin")
public class LoginController {

    @Autowired
    private LoginService loginService;
    @Autowired
    private MyUserDetailsService userDetailsService;

    @RequestMapping("/login")
    public AjaxResult login(@RequestBody LoginRequestDto loginRequestDto) throws Exception {
//        userDetailsService.loadUserByUsername(loginRequestDto.getNtNumber());
        return loginService.login(loginRequestDto.getNtNumber(), loginRequestDto.getPassword());
    }

    @RequestMapping("/updatePassword")
    public AjaxResult updatePassword(@RequestBody HashMap<String, String> input) throws Exception {
        String ntNumber = input.get("ntNumber");
        String oldPassword = input.get("oldPassword");
        String newPassword = input.get("newPassword");
//		AjaxResult result = loginService.login(ntNumber, oldPassword);
//		if ((Integer) result.get("code") != 200){
//			return result;
//		}
//		if (oldPassword.equals(newPassword)){
//			return AjaxResult.error("新密码不能与旧密码相同",null);
//		}
//		if (ntNumber.equals(newPassword)){
//			return AjaxResult.error("新密码不能与初始密码相同",null);
//		}
//		if (newPassword.length() < 6){
//			return AjaxResult.error("新密码必须大于六位",null);
//		}
//		if (!validatePassword(newPassword)){
//			return AjaxResult.error("新密码必须包含大小写字母、数字和特殊字符",null);
//		}
//		return loginService.updatePassword(ntNumber, newPassword);
        return loginService.updatePassword(ntNumber, oldPassword, newPassword);
    }


    public static boolean validatePassword(String password) {
        boolean hasUpperCase = false;
        boolean hasLowerCase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpperCase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowerCase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecialChar = true;
            }
        }

        int count = 0;
        if (hasUpperCase) count++;
        if (hasLowerCase) count++;
        if (hasDigit) count++;
        if (hasSpecialChar) count++;

        return count >= 3;
    }

}
