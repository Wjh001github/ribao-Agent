package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("sys_config")
public class SysConfig {
    private Long id;
    private String name;
    private String value;
    private String description;
    private Date createTime;
    private Date updateTime;
}
