package cn.zwz.form.serviceimpl;

import cn.zwz.form.entity.ArCommonArchiveValue;
import cn.zwz.form.mapper.ArCommonArchiveValueMapper;
import cn.zwz.form.service.IArCommonArchiveValueService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 公共档案字段值接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class IArCommonArchiveValueServiceImpl extends ServiceImpl<ArCommonArchiveValueMapper, ArCommonArchiveValue> implements IArCommonArchiveValueService {

    @Autowired
    private ArCommonArchiveValueMapper arCommonArchiveValueMapper;
}