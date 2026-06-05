package com.bisp.asiainfo.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

@Data
@Entity
@TableName("notifications")
public class Notification {

    //设置主键自增
    @Id
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    private String publisher;

    private String publishingUnit;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date publishTime;

    private int readCount;

    private String status;

    private String externalLink;

    private String category;

    /** 当前登录用户是否已读（非表字段，列表接口填充） */
    @TableField(exist = false)
    @JsonProperty("read")
    private Boolean readFlag;

}
