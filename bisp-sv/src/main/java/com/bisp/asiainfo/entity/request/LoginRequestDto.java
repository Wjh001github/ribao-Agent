package com.bisp.asiainfo.entity.request;

import lombok.Data;

/**
 * @author menghan
 * @create 2024-09-05-9:54
 */
@Data
public class LoginRequestDto {
    private String ntNumber;
    private String password;
}
