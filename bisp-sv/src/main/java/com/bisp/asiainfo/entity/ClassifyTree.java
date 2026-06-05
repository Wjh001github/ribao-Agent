package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("classify_tree")
public class ClassifyTree {
    private Long id;
    private String name;
    private Long parentId;
    private Integer level;
    private String code;
    private String description;
}
