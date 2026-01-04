package cn.zwz.form.controller;

import cn.hutool.core.date.DateUtil;
import cn.zwz.basics.baseVo.PageVo;
import cn.zwz.basics.baseVo.Result;
import cn.zwz.basics.log.LogType;
import cn.zwz.basics.log.SystemLog;
import cn.zwz.basics.utils.PageUtil;
import cn.zwz.basics.utils.ResultUtil;
import cn.zwz.basics.utils.SecurityUtil;
import cn.zwz.data.entity.User;
import cn.zwz.data.utils.ZwzNullUtils;
import cn.zwz.form.entity.ArCommonArchive;
import cn.zwz.form.entity.ArCommonArchiveField;
import cn.zwz.form.entity.ArCommonArchiveItem;
import cn.zwz.form.entity.ArCommonArchiveValue;
import cn.zwz.form.service.IArCommonArchiveFieldService;
import cn.zwz.form.service.IArCommonArchiveItemService;
import cn.zwz.form.service.IArCommonArchiveService;
import cn.zwz.form.service.IArCommonArchiveValueService;
import cn.zwz.form.utils.ZwzDateUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author 郑为中
 * CSDN: Designer 小郑
 */
@RestController
@Api(tags = "动态表单接口")
@RequestMapping("/zwz/arCommonArchive")
@Transactional
public class ArCommonArchiveController {

    @Autowired
    private IArCommonArchiveService iArCommonArchiveService;

    @Autowired
    private IArCommonArchiveItemService iArCommonArchiveItemService;

    @Autowired
    private IArCommonArchiveFieldService iArCommonArchiveFieldService;

    @Autowired
    private IArCommonArchiveValueService iArCommonArchiveValueService;

    @Autowired
    private SecurityUtil securityUtil;

    @RequestMapping(value = "/getTypeLongPath", method = RequestMethod.GET)
    @ApiOperation(value = "查询某一档案类型的完整路径")
    public Result<String> getTypeLongPath(@RequestParam String id) {
        ArCommonArchive ar = iArCommonArchiveService.getById(id);
        if(ar == null) {
            return ResultUtil.error("档案类型不存在");
        }
        Integer times = 10;
        String tempParId = ar.getParentId();
        List<ArCommonArchive> list = new ArrayList<>();
        list.add(ar);
        while(true) {
            if(times < 1) {
                break;
            }
            if(Objects.equals("0",tempParId)) {
                break;
            }
            ArCommonArchive vo = iArCommonArchiveService.getById(tempParId);
            if(vo == null) {
                break;
            }
            list.add(vo);
            tempParId = vo.getParentId();
        }
        if(list.size() < 2) {
            return new ResultUtil<String>().setData(list.get(0).getTitle());
        }
        String ans = list.get(list.size() - 1).getTitle();
        for(int i = list.size() - 2; i >= 0 ; i --) {
            ans += " - " + list.get(i).getTitle();
        }
        return new ResultUtil<String>().setData(ans);
    }

    @RequestMapping(value = "/editArchiveValueList", method = RequestMethod.POST)
    @ApiOperation(value = "修改D档案额外字段值")
    public Result<Object> editArchiveValueList(@RequestParam String id,@RequestParam String value) {
        ArCommonArchiveValue acav = iArCommonArchiveValueService.getById(id);
        if(acav == null) {
            return ResultUtil.error("字段不存在");
        }
        acav.setValue(value);
        iArCommonArchiveValueService.saveOrUpdate(acav);
        return ResultUtil.success();
    }

    @RequestMapping(value = "/findArchiveValueList", method = RequestMethod.POST)
    @ApiOperation(value = "查询D档案额外字段值")
    public Result<List<ArCommonArchiveValue>> findArchiveValueList(@RequestParam String itemId) {
        QueryWrapper<ArCommonArchiveValue> qw = new QueryWrapper<>();
        qw.eq("item_id",itemId);
        qw.orderByAsc("sort_order");
        List<ArCommonArchiveValue> valueList = iArCommonArchiveValueService.list(qw);
        for (ArCommonArchiveValue field : valueList) {
            if(field.getSpecialType() != null && field.getSpecialType().equals("select")) {
                String specialRemark = field.getSpecialRemark();
                List<String> selectList = new ArrayList<>();
                if(specialRemark != null) {
                    String[] split = specialRemark.split(",");
                    for (String s : split) {
                        selectList.add(s);
                    }
                }
                field.setSpecialList(selectList);
            }
        }
        return new ResultUtil<List<ArCommonArchiveValue>>().setData(valueList);
    }

    @SystemLog(about = "应用D档案额外字段", type = LogType.DATA_CENTER, doType = "CE02")
    @RequestMapping(value = "/makeArchiveFieldValue", method = RequestMethod.POST)
    @ApiOperation(value = "应用D档案额外字段")
    public Result<Object> makeArchiveFieldValue(@RequestParam String typeId) {
        ArCommonArchive archive = iArCommonArchiveService.getById(typeId);
        // 档案类型下的文件
        QueryWrapper<ArCommonArchiveItem> itemQw = new QueryWrapper<>();
        itemQw.eq("extend_type",typeId);
        itemQw.eq("has_ban",false);
        List<ArCommonArchiveItem> itemList = iArCommonArchiveItemService.list(itemQw);
        // 应有额外字段
        QueryWrapper<ArCommonArchiveField> fieldQw = new QueryWrapper<>();
        fieldQw.eq("type_id",typeId);
        List<ArCommonArchiveField> fieldList = iArCommonArchiveFieldService.list(fieldQw);
        for (ArCommonArchiveItem fileItem : itemList) {
            // 实有额外字段
            QueryWrapper<ArCommonArchiveValue> valueQw = new QueryWrapper<>();
            valueQw.eq("item_id",fileItem.getId());
            List<ArCommonArchiveValue> valueList = iArCommonArchiveValueService.list(valueQw);
            // 判断增加
            for (ArCommonArchiveField field : fieldList) {
                boolean flag = true;
                for (ArCommonArchiveValue value : valueList) {
                    if(value.getFieldId().equals(field.getId())) {
                        boolean changeFlag = false;
                        // 更新名称
                        if(value.getTitle() != null && field.getTitle() != null && !value.getTitle().equals(field.getTitle())) {
                            value.setTitle(field.getTitle());
                            changeFlag = true;
                        }
                        if(value.getSpecialType() != null && field.getSpecialType() != null && !value.getSpecialType().equals(field.getSpecialType())) {
                            value.setSpecialType(field.getSpecialType());
                            changeFlag = true;
                        }
                        if(value.getSpecialRemark() != null && field.getSpecialRemark() != null && !value.getSpecialRemark().equals(field.getSpecialRemark())) {
                            value.setSpecialRemark(field.getSpecialRemark());
                            changeFlag = true;
                        }
                        if(value.getSortOrder() != null && field.getSortOrder() != null && !value.getSortOrder().equals(field.getSortOrder())) {
                            value.setSortOrder(field.getSortOrder());
                            changeFlag = true;
                        }
                        if(changeFlag) {
                            iArCommonArchiveValueService.saveOrUpdate(value);
                        }
                        flag = false;
                    }
                }
                if(flag) {
                    ArCommonArchiveValue value = new ArCommonArchiveValue();
                    value.setValue("");
                    value.setFieldId(field.getId());
                    value.setSortOrder(field.getSortOrder());
                    value.setRemark(field.getRemark());
                    value.setTitle(field.getTitle());
                    value.setItemId(fileItem.getId());
                    value.setSpecialType(field.getSpecialType());
                    value.setSpecialRemark(field.getSpecialRemark());
                    iArCommonArchiveValueService.saveOrUpdate(value);
                }
            }
            // 判断删除
            for (ArCommonArchiveValue value : valueList) {
                boolean flag = true;
                for (ArCommonArchiveField field : fieldList) {
                    if(value.getFieldId().equals(field.getId())) {
                        flag = false;
                    }
                }
                if(flag) {
                    iArCommonArchiveValueService.removeById(value);
                }
            }
        }
        return ResultUtil.success();
    }

    @RequestMapping(value = "/findArchiveFieldList", method = RequestMethod.POST)
    @ApiOperation(value = "查询C档案额外字段")
    public Result<List<ArCommonArchiveField>> findArchiveFieldList(@RequestParam String typeId) {
        QueryWrapper<ArCommonArchiveField> qw = new QueryWrapper<>();
        qw.eq("type_id",typeId);
        qw.orderByAsc("sort_order");
        return new ResultUtil<List<ArCommonArchiveField>>().setData(iArCommonArchiveFieldService.list(qw));
    }

    @SystemLog(about = "添加C档案额外字段", type = LogType.DATA_CENTER, doType = "CE03")
    @RequestMapping(value = "/addArchiveField", method = RequestMethod.POST)
    @ApiOperation(value = "添加C档案额外字段")
    public Result<ArCommonArchiveField> addArchiveField(@RequestParam String typeId) {
        ArCommonArchiveField field = new ArCommonArchiveField();
        field.setTypeId(typeId);
        field.setTitle("额外字段标题");
        field.setRemark("可以在这里输入字段备注");
        field.setSpecialType("input");
        field.setSpecialRemark("");
        field.setSortOrder(BigDecimal.ZERO);
        iArCommonArchiveFieldService.saveOrUpdate(field);
        return new ResultUtil<ArCommonArchiveField>().setData(field);
    }

    @SystemLog(about = "删除C档案额外字段", type = LogType.DATA_CENTER, doType = "CE04")
    @RequestMapping(value = "/deleteArchiveField", method = RequestMethod.POST)
    @ApiOperation(value = "删除C档案额外字段")
    public Result<Object> deleteArchiveField(@RequestParam String id) {
        iArCommonArchiveFieldService.removeById(id);
        return ResultUtil.success();
    }

    @SystemLog(about = "编辑C档案额外字段", type = LogType.DATA_CENTER, doType = "CE05")
    @RequestMapping(value = "/editArchiveField", method = RequestMethod.POST)
    @ApiOperation(value = "编辑C档案额外字段")
    public Result<Object> editArchiveField(@RequestParam String id,@RequestParam String title,@RequestParam String remark,@RequestParam float sortOrder,@RequestParam(required = false,defaultValue = "input") String type,@RequestParam(required = false,defaultValue = "") String typeValue) {
        ArCommonArchiveField acaf = iArCommonArchiveFieldService.getById(id);
        if(acaf == null) {
            return ResultUtil.error("该字段已被删除");
        }
        acaf.setTitle(title);
        acaf.setRemark(remark);
        acaf.setSortOrder(BigDecimal.valueOf(sortOrder).setScale(3,RoundingMode.UP));
        acaf.setSpecialType(type);
        acaf.setSpecialRemark(typeValue);
        iArCommonArchiveFieldService.saveOrUpdate(acaf);
        return ResultUtil.success();
    }

    @RequestMapping(value = "/findArchiveItemList", method = RequestMethod.POST)
    @ApiOperation(value = "查询B档案子项")
    public Result<IPage<ArCommonArchiveItem>> findArchiveItemList(@ModelAttribute ArCommonArchiveItem item, @ModelAttribute PageVo page){
        QueryWrapper<ArCommonArchiveItem> qw = new QueryWrapper<>();
        qw.and(wrapper -> wrapper.eq("extend_type", item.getExtendType()).or().inSql("extend_type","SELECT id FROM a_archive WHERE parent_id = '" + item.getExtendType() + "'"));
        qw.orderByAsc("sort_order");
        IPage<ArCommonArchiveItem> pageData = iArCommonArchiveItemService.page(PageUtil.initMpPage(page),qw);
        List<ArCommonArchive> typeList = iArCommonArchiveService.list();
        for (ArCommonArchiveItem vo : pageData.getRecords()) {
            ArCommonArchive tempType = getArCommonArchiveInList(vo.getExtendType(), typeList);
            if(tempType != null) {
                vo.setType1(tempType.getTitle());
                vo.setType2(tempType.getParentTitle());
            }
        }
        return new ResultUtil<IPage<ArCommonArchiveItem>>().setData(pageData);
    }

    private ArCommonArchive getArCommonArchiveInList(String typeId,List<ArCommonArchive> list) {
        ArCommonArchive ans = new ArCommonArchive();
        boolean flag = true;
        for (ArCommonArchive vo : list) {
            if(Objects.equals(typeId,vo.getId())) {
                ans = vo;
                flag = false;
                break;
            }
        }
        if(flag) {
            return null;
        }
        for (ArCommonArchive vo : list) {
            if(Objects.equals(ans.getParentId(),vo.getId())) {
                ans.setParentTitle(vo.getTitle());
                break;
            }
        }
        if(ZwzNullUtils.isNull(ans.getParentTitle())) {
            ans.setParentTitle("一级标题");
        }
        return ans;
    }

    @SystemLog(about = "新增B档案子项", type = LogType.DATA_CENTER, doType = "CE06")
    @ApiOperation(value = "新增B档案子项")
    @RequestMapping(value = "/addArchiveItem", method = RequestMethod.POST)
    public Result<Object> addArchiveItem(ArCommonArchiveItem archive){
        ArCommonArchive aca = iArCommonArchiveService.getById(archive.getExtendType());
        if(aca == null) {
            return ResultUtil.error("档案类型已被删除");
        }
        User currUser = securityUtil.getCurrUser();
        archive.setFilerTime(DateUtil.now());
        archive.setFilerNumber(currUser.getUsername());
        archive.setFilerName(currUser.getNickname());
        QueryWrapper<ArCommonArchiveItem> itemQw = new QueryWrapper<>();
        itemQw.like("archive_number",aca.getNumberHeader());
        archive.setArchiveNumber(makeArchivesNumber(aca.getNumberHeader(), iArCommonArchiveItemService.count(itemQw) + 1));
        iArCommonArchiveItemService.saveOrUpdate(archive);
        // 获取档案额外字段
        QueryWrapper<ArCommonArchiveField> fieldQw = new QueryWrapper<>();
        fieldQw.eq("type_id",archive.getExtendType());
        fieldQw.orderByAsc("sort_order");
        List<ArCommonArchiveField> fieldList = iArCommonArchiveFieldService.list(fieldQw);
        // 生成档案扩展表
        for (ArCommonArchiveField field : fieldList) {
            ArCommonArchiveValue acav = new ArCommonArchiveValue();
            acav.setTitle(field.getTitle());
            acav.setValue("");
            acav.setRemark(field.getRemark());
            acav.setItemId(archive.getId());
            acav.setSortOrder(field.getSortOrder());
            acav.setFieldId(field.getId());
            acav.setSpecialType(field.getSpecialType());
            acav.setSpecialRemark(field.getSpecialRemark());
            iArCommonArchiveValueService.saveOrUpdate(acav);
        }
        return ResultUtil.success();
    }

    @SystemLog(about = "编辑B档案子项", type = LogType.DATA_CENTER, doType = "CE07")
    @ApiOperation(value = "编辑B档案子项")
    @RequestMapping(value = "/editArchiveItem", method = RequestMethod.POST)
    public Result<Object> editArchiveItem(ArCommonArchiveItem archive){
        iArCommonArchiveItemService.saveOrUpdate(archive);
        return ResultUtil.success();
    }

    @SystemLog(about = "删除B档案子项", type = LogType.DATA_CENTER, doType = "CE08")
    @ApiOperation(value = "删除B档案子项")
    @RequestMapping(value = "/deleteArchiveItem", method = RequestMethod.POST)
    public Result<Object> deleteArchiveItem(@RequestParam String id){
        ArCommonArchiveItem acai = iArCommonArchiveItemService.getById(id);
        if(acai == null) {
            return ResultUtil.error("档案已被删除");
        }
        iArCommonArchiveItemService.removeById(acai.getId());
        return ResultUtil.success("档案类型删除成功");
    }

    @SystemLog(about = "复核B档案子项", type = LogType.DATA_CENTER, doType = "CE09")
    @ApiOperation(value = "复核B档案子项")
    @RequestMapping(value = "/auditArchiveItem", method = RequestMethod.POST)
    public Result<Object> auditArchiveItem(@RequestParam String id){
        ArCommonArchiveItem acai = iArCommonArchiveItemService.getById(id);
        if(acai == null) {
            return ResultUtil.error("档案已被删除");
        }
        if(acai.isHasBan() == false) {
            acai.setHasBan(true);
            iArCommonArchiveItemService.saveOrUpdate(acai);
        }
        return ResultUtil.success();
    }

    @SystemLog(about = "解除复核B档案子项", type = LogType.DATA_CENTER, doType = "CE10")
    @ApiOperation(value = "解除复核B档案子项")
    @RequestMapping(value = "/disAuditArchiveItem", method = RequestMethod.POST)
    public Result<Object> disAuditArchiveItem(@RequestParam String id){
        ArCommonArchiveItem acai = iArCommonArchiveItemService.getById(id);
        if(acai == null) {
            return ResultUtil.error("档案已被删除");
        }
        if(acai.isHasBan()) {
            acai.setHasBan(false);
            iArCommonArchiveItemService.saveOrUpdate(acai);
        }
        return ResultUtil.success();
    }

    @SystemLog(about = "新增A档案类型", type = LogType.DATA_CENTER, doType = "CE11")
    @ApiOperation(value = "新增A档案类型")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Result<Object> add(ArCommonArchive archive){
        User currUser = securityUtil.getCurrUser();
        if(isRepeatPrefixArchive(archive.getNumberHeader())) {
            return ResultUtil.error("档案类型前缀已存在,不能重复添加");
        }
        archive.setFilerTime(DateUtil.now());
        archive.setFilerNumber(currUser.getUsername());
        archive.setFilerName(currUser.getNickname());
        iArCommonArchiveService.saveOrUpdate(archive);
        return ResultUtil.success();
    }

    @SystemLog(about = "编辑A档案类型", type = LogType.DATA_CENTER, doType = "CE12")
    @ApiOperation(value = "编辑A档案类型")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    public Result<Object> edit(ArCommonArchive archive){
        if(isRepeatPrefixArchive(archive.getNumberHeader(),archive.getId())) {
            return ResultUtil.error("档案类型前缀已存在,不能重复添加");
        }
        iArCommonArchiveService.saveOrUpdate(archive);
        return ResultUtil.success();
    }

    @SystemLog(about = "删除A档案类型", type = LogType.DATA_CENTER, doType = "CE13")
    @ApiOperation(value = "删除A档案类型")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public Result<Object> delete(@RequestParam String id){
        ArCommonArchive aca = iArCommonArchiveService.getById(id);
        if(aca == null) {
            return ResultUtil.error("档案类型已被删除");
        }
        QueryWrapper<ArCommonArchiveItem> qw = new QueryWrapper<>();
        qw.eq("extend_type",id);
        long count = iArCommonArchiveItemService.count(qw);
        if(count > 0) {
            return ResultUtil.error("请先删除类型下的档案文件");
        }
        iArCommonArchiveService.removeById(aca.getId());
        return ResultUtil.success();
    }

    @ApiOperation(value = "查询A档案类型")
    @RequestMapping(value = "/getByAllSubInTreeByParentId/{parentId}", method = RequestMethod.GET)
    public Result<List<ArCommonArchive>> getByAllSubInTreeByParentId(@PathVariable String parentId){
        List<ArCommonArchive> list = new ArrayList<>();
        list = getByParentIdInTree(parentId, false);
        for(int i=0;i<list.size();i++){
            list.get(i).setExpand(true);
        }
        return new ResultUtil<List<ArCommonArchive>>().setData(list);
    }

    @ApiOperation(value = "判断档案类型前缀是否重复")
    private boolean isRepeatPrefixArchive(String str) {
        QueryWrapper<ArCommonArchive> archiveQw = new QueryWrapper<>();
        archiveQw.eq("number_header",str);
        return iArCommonArchiveService.count(archiveQw) > 0;
    }

    private boolean isRepeatPrefixArchive(String str,String id) {
        QueryWrapper<ArCommonArchive> archiveQw = new QueryWrapper<>();
        archiveQw.eq("number_header",str);
        archiveQw.ne("id",id);
        return iArCommonArchiveService.count(archiveQw) > 0;
    }

    @ApiOperation(value = "查询档案类型")
    public List<ArCommonArchive> getByParentIdInTree(String parentId,Boolean openDataFilter) {
        List<ArCommonArchive> list = new ArrayList<>();
        QueryWrapper<ArCommonArchive> qw = new QueryWrapper<>();
        qw.eq("parent_id",parentId);
        qw.orderByAsc("sort_order");
        list = iArCommonArchiveService.list(qw);
        list = setInfo(list);
        for (ArCommonArchive arCommonArchive : list) {
            arCommonArchive.setChildren(getByParentIdInTree(arCommonArchive.getId(),openDataFilter));
        }
        return list;
    }

    @ApiOperation(value = "增加一级档案类型标记")
    public List<ArCommonArchive> setInfo(List<ArCommonArchive> list){
        list.forEach(item -> {
            if(!"0".equals(item.getParentId())){
                ArCommonArchive parent = iArCommonArchiveService.getById(item.getParentId());
                item.setParentTitle(parent.getTitle());
            }else{
                item.setParentTitle("一级档案类型");
            }
        });
        return list;
    }

    @ApiOperation(value = "生成档案编号")
    private String makeArchivesNumber(String head,long count) {
        head += "-" + ZwzDateUtils.makeArchivesSerialNumber(count);
        return head;
    }
}
