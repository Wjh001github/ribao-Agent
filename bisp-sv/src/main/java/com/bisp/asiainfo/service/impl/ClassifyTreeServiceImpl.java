package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.ClassifyTreeDao;
import com.bisp.asiainfo.entity.ClassifyTree;
import com.bisp.asiainfo.service.ClassifyTreeService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ClassifyTreeServiceImpl extends ServiceImpl<ClassifyTreeDao, ClassifyTree> implements ClassifyTreeService {
    @Override
    public List<ClassifyTree> getTree() {
        return baseMapper.selectList(null);
    }
}
