package com.bisp.asiainfo;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bisp.SpringBispApplication;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.util.PasswordUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = SpringBispApplication.class)
public class passwordMD5 {

    @Autowired
    private EmployeeDao employeeDao;

    @Test
    public void updatePasswords() {
        QueryWrapper<Employee> queryWrapper = new QueryWrapper<>();
        employeeDao.selectList(queryWrapper).forEach(user -> {
//            String encryptedPassword = DigestUtils.md5Hex(user.getPwd());
            String encryptedPassword =PasswordUtils.md5Encrypt(user.getPwd());
            user.setPwd(encryptedPassword);
            employeeDao.updateById(user);
        });
    }
}
