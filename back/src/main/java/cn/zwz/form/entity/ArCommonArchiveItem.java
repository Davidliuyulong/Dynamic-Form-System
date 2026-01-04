package cn.zwz.form.entity;

import cn.zwz.basics.baseClass.ZwzBaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.math.BigDecimal;

/**
 * @author 郑为中
 * CSDN: Designer 小郑
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "a_archive_item")
@TableName("a_archive_item")
@ApiModel(value = "公共档案子项")
public class ArCommonArchiveItem extends ZwzBaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "档案文件名称")
    private String title;

    @ApiModelProperty(value = "档案编号")
    private String archiveNumber;

    @ApiModelProperty(value = "文件A的URL")
    private String ipAddress;

    @ApiModelProperty(value = "入库员工")
    private String filerName;

    @ApiModelProperty(value = "入库员工工号")
    private String filerNumber;

    @ApiModelProperty(value = "入库时间")
    private String filerTime;

    @ApiModelProperty(value = "封存状态")
    private boolean hasBan;

    @ApiModelProperty(value = "排序值")
    @Column(precision = 10, scale = 2)
    private BigDecimal sortOrder;

    @ApiModelProperty(value = "扩展类型ID")
    private String extendType;

    @ApiModelProperty(value = "扩展表ID")
    private String extendId;

    @ApiModelProperty(value = "档案状态")
    private String status;

    @Transient
    @TableField(exist=false)
    @ApiModelProperty(value = "类型")
    private String type1;

    @Transient
    @TableField(exist=false)
    @ApiModelProperty(value = "大类")
    private String type2;
}