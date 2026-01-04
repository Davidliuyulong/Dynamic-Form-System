package cn.zwz.form.mapper;

import cn.zwz.form.entity.ArCommonArchiveItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 公共档案子项数据处理层
 * @author 郑为中
 */
public interface ArCommonArchiveItemMapper extends BaseMapper<ArCommonArchiveItem> {

    Float getSumByArchItem(@Param("id") String id);
}