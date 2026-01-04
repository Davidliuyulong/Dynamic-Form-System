package cn.zwz.form.serviceimpl;

import cn.zwz.form.entity.ArCommonArchiveItem;
import cn.zwz.form.mapper.ArCommonArchiveItemMapper;
import cn.zwz.form.service.IArCommonArchiveItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 公共档案子项接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class IArCommonArchiveItemServiceImpl extends ServiceImpl<ArCommonArchiveItemMapper, ArCommonArchiveItem> implements IArCommonArchiveItemService {

    @Autowired
    private ArCommonArchiveItemMapper arCommonArchiveItemMapper;

    @Override
    public Float getSumByArchItem(String id) {
        Float sumByArchItem = arCommonArchiveItemMapper.getSumByArchItem(id);
        return sumByArchItem == null ? 0.0F : sumByArchItem;
    }
}