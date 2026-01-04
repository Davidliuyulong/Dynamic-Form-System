package cn.zwz.form.serviceimpl;

import cn.zwz.form.entity.ArCommonArchiveField;
import cn.zwz.form.mapper.ArCommonArchiveFieldMapper;
import cn.zwz.form.service.IArCommonArchiveFieldService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 公共档案字段接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class IArCommonArchiveFieldServiceImpl extends ServiceImpl<ArCommonArchiveFieldMapper, ArCommonArchiveField> implements IArCommonArchiveFieldService {

    @Autowired
    private ArCommonArchiveFieldMapper arCommonArchiveFieldMapper;
}