package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.ClassifyTree;

import java.util.List;

public interface ClassifyTreeService extends IService<ClassifyTree> {

    List<ClassifyTree> getTree();
}
