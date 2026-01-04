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
import java.util.ArrayList;
import java.util.List;

/**
 * @author 郑为中
 * CSDN: Designer 小郑
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "a_archive")
@TableName("a_archive")
@ApiModel(value = "公共档案类型")
public class ArCommonArchive extends ZwzBaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "档案类型名称")
    private String title;

    @ApiModelProperty(value = "父id")
    private String parentId;

    @ApiModelProperty(value = "是否为父节点(含子节点) 默认false")
    private Boolean isParent = false;

    @ApiModelProperty(value = "排序值")
    @Column(precision = 10, scale = 2)
    private BigDecimal sortOrder;

    @ApiModelProperty(value = "是否启用 0启用 -1禁用")
    private Integer status = 0;

    @Transient
    @TableField(exist=false)
    @ApiModelProperty(value = "父节点名称")
    private String parentTitle;

    @Transient
    @TableField(exist=false)
    @ApiModelProperty(value = "是否选择")
    private String selected;

    @Transient
    @TableField(exist=false)
    @ApiModelProperty(value = "子部门")
    private List<ArCommonArchive> children=new ArrayList<ArCommonArchive>();

    @Transient
    @TableField(exist=false)
    @ApiModelProperty(value = "扩展")
    private boolean expand=false;

    @ApiModelProperty(value = "档案编号前缀")
    private String numberHeader;

    @ApiModelProperty(value = "入库员工")
    private String filerName;

    @ApiModelProperty(value = "入库员工工号")
    private String filerNumber;

    @ApiModelProperty(value = "入库时间")
    private String filerTime;

    @ApiModelProperty(value = "档案受控等级")
    private String conLevel;

    @ApiModelProperty(value = "档案保存时间")
    private String saveTime;

    @ApiModelProperty(value = "封存状态")
    private boolean hasBan;
}