package com.bisp.asiainfo;

import com.bisp.asiainfo.util.PasswordUtils;
import org.junit.Test;

/**
 * @author menghan
 * @create 2024-10-18-17:02
 */
public class TestPwdMD5 {
    @Test
    public void md5Encrypt(){
        String pwd = "123456";
        String encryptedPassword = PasswordUtils.md5Encrypt(pwd);
        System.out.println("加密后的密码为："+encryptedPassword);
    }
}
