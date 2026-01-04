package cn.zwz.form.service;

import cn.zwz.form.entity.ArCommonArchiveItem;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 公共档案子项接口
 * @author 郑为中
 */
public interface IArCommonArchiveItemService extends IService<ArCommonArchiveItem> {
    Float getSumByArchItem(String id);
}