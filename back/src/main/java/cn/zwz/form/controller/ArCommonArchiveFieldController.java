package cn.zwz.form.controller;

import cn.zwz.basics.utils.PageUtil;
import cn.zwz.basics.utils.ResultUtil;
import cn.zwz.basics.baseVo.PageVo;
import cn.zwz.basics.baseVo.Result;
import cn.zwz.data.utils.ZwzNullUtils;
import cn.zwz.form.entity.ArCommonArchiveField;
import cn.zwz.form.service.IArCommonArchiveFieldService;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author 郑为中
 * CSDN: Designer 小郑
 */
@Slf4j
@RestController
@Api(tags = "动态表单字段管理接口")
@RequestMapping("/zwz/arCommonArchiveField")
@Transactional
public class ArCommonArchiveFieldController {

    @Autowired
    private IArCommonArchiveFieldService iArCommonArchiveFieldService;

    @RequestMapping(value = "/getOne", method = RequestMethod.GET)
    @ApiOperation(value = "查询单条动态表单字段")
    public Result<ArCommonArchiveField> get(@RequestParam String id){
        return new ResultUtil<ArCommonArchiveField>().setData(iArCommonArchiveFieldService.getById(id));
    }

    @RequestMapping(value = "/count", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单字段个数")
    public Result<Long> getCount(){
        return new ResultUtil<Long>().setData(iArCommonArchiveFieldService.count());
    }

    @RequestMapping(value = "/getAll", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单字段")
    public Result<List<ArCommonArchiveField>> getAll(){
        return new ResultUtil<List<ArCommonArchiveField>>().setData(iArCommonArchiveFieldService.list());
    }

    @RequestMapping(value = "/getByPage", method = RequestMethod.GET)
    @ApiOperation(value = "查询动态表单字段")
    public Result<IPage<ArCommonArchiveField>> getByPage(@ModelAttribute ArCommonArchiveField arCommonArchiveField ,@ModelAttribute PageVo page){
        QueryWrapper<ArCommonArchiveField> qw = new QueryWrapper<>();
        if(!ZwzNullUtils.isNull(arCommonArchiveField.getTitle())) {
            qw.like("title",arCommonArchiveField.getTitle());
        }
        IPage<ArCommonArchiveField> data = iArCommonArchiveFieldService.page(PageUtil.initMpPage(page),qw);
        return new ResultUtil<IPage<ArCommonArchiveField>>().setData(data);
    }

    @RequestMapping(value = "/insertOrUpdate", method = RequestMethod.POST)
    @ApiOperation(value = "增改动态表单字段")
    public Result<ArCommonArchiveField> saveOrUpdate(ArCommonArchiveField arCommonArchiveField){
        if(iArCommonArchiveFieldService.saveOrUpdate(arCommonArchiveField)){
            return new ResultUtil<ArCommonArchiveField>().setData(arCommonArchiveField);
        }
        return ResultUtil.error();
    }

    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    @ApiOperation(value = "新增动态表单字段")
    public Result<ArCommonArchiveField> insert(ArCommonArchiveField arCommonArchiveField){
        iArCommonArchiveFieldService.saveOrUpdate(arCommonArchiveField);
        return new ResultUtil<ArCommonArchiveField>().setData(arCommonArchiveField);
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ApiOperation(value = "编辑动态表单字段")
    public Result<ArCommonArchiveField> update(ArCommonArchiveField arCommonArchiveField){
        iArCommonArchiveFieldService.saveOrUpdate(arCommonArchiveField);
        return new ResultUtil<ArCommonArchiveField>().setData(arCommonArchiveField);
    }

    @RequestMapping(value = "/delByIds", method = RequestMethod.POST)
    @ApiOperation(value = "删除动态表单字段")
    public Result<Object> delByIds(@RequestParam String[] ids){
        for(String id : ids){
            iArCommonArchiveFieldService.removeById(id);
        }
        return ResultUtil.success();
    }
}
