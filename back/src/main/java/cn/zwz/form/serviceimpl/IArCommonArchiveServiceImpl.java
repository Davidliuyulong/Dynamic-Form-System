package cn.zwz.form.serviceimpl;

import cn.zwz.form.entity.ArCommonArchive;
import cn.zwz.form.mapper.ArCommonArchiveMapper;
import cn.zwz.form.service.IArCommonArchiveService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 公共档案接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class IArCommonArchiveServiceImpl extends ServiceImpl<ArCommonArchiveMapper, ArCommonArchive> implements IArCommonArchiveService {

    @Autowired
    private ArCommonArchiveMapper arCommonArchiveMapper;
}