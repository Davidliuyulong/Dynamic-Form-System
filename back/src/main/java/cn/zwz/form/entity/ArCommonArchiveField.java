package cn.zwz.form.entity;

import cn.zwz.basics.baseClass.ZwzBaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * @author 郑为中
 * CSDN: Designer 小郑
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "a_archive_field")
@TableName("a_archive_field")
@ApiModel(value = "公共档案字段")
public class ArCommonArchiveField extends ZwzBaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "档案类型ID")
    private String typeId;

    @ApiModelProperty(value = "字段名")
    private String title;

    @ApiModelProperty(value = "字段备注")
    private String remark;

    @ApiModelProperty(value = "排序值")
    @Column(precision = 10, scale = 2)
    private BigDecimal sortOrder;

    @ApiModelProperty(value = "特殊类型")
    private String specialType;

    @ApiModelProperty(value = "特殊备注")
    private String specialRemark;
}