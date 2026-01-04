package cn.zwz.form.controller;

import cn.zwz.basics.utils.PageUtil;
import cn.zwz.basics.utils.ResultUtil;
import cn.zwz.basics.baseVo.PageVo;
import cn.zwz.basics.baseVo.Result;
import cn.zwz.data.utils.ZwzNullUtils;
import cn.zwz.form.entity.ArCommonArchiveValue;
import cn.zwz.form.service.IArCommonArchiveValueService;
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
@Api(tags = "动态表单值管理接口")
@RequestMapping("/zwz/arCommonArchiveValue")
@Transactional
public class ArCommonArchiveValueController {

    @Autowired
    private IArCommonArchiveValueService iArCommonArchiveValueService;

    @RequestMapping(value = "/getOne", method = RequestMethod.GET)
    @ApiOperation(value = "查询单条动态表单值")
    public Result<ArCommonArchiveValue> get(@RequestParam String id){
        return new ResultUtil<ArCommonArchiveValue>().setData(iArCommonArchiveValueService.getById(id));
    }

    @RequestMapping(value = "/count", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单值个数")
    public Result<Long> getCount(){
        return new ResultUtil<Long>().setData(iArCommonArchiveValueService.count());
    }

    @RequestMapping(value = "/getAll", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单值")
    public Result<List<ArCommonArchiveValue>> getAll(){
        return new ResultUtil<List<ArCommonArchiveValue>>().setData(iArCommonArchiveValueService.list());
    }

    @RequestMapping(value = "/getByPage", method = RequestMethod.GET)
    @ApiOperation(value = "查询动态表单值")
    public Result<IPage<ArCommonArchiveValue>> getByPage(@ModelAttribute ArCommonArchiveValue arCommonArchiveValue ,@ModelAttribute PageVo page){
        QueryWrapper<ArCommonArchiveValue> qw = new QueryWrapper<>();
        if(!ZwzNullUtils.isNull(arCommonArchiveValue.getTitle())) {
            qw.like("title",arCommonArchiveValue.getTitle());
        }
        IPage<ArCommonArchiveValue> data = iArCommonArchiveValueService.page(PageUtil.initMpPage(page),qw);
        return new ResultUtil<IPage<ArCommonArchiveValue>>().setData(data);
    }

    @RequestMapping(value = "/insertOrUpdate", method = RequestMethod.POST)
    @ApiOperation(value = "增改动态表单值")
    public Result<ArCommonArchiveValue> saveOrUpdate(ArCommonArchiveValue arCommonArchiveValue){
        if(iArCommonArchiveValueService.saveOrUpdate(arCommonArchiveValue)){
            return new ResultUtil<ArCommonArchiveValue>().setData(arCommonArchiveValue);
        }
        return ResultUtil.error();
    }

    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    @ApiOperation(value = "新增动态表单值")
    public Result<ArCommonArchiveValue> insert(ArCommonArchiveValue arCommonArchiveValue){
        iArCommonArchiveValueService.saveOrUpdate(arCommonArchiveValue);
        return new ResultUtil<ArCommonArchiveValue>().setData(arCommonArchiveValue);
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ApiOperation(value = "编辑动态表单值")
    public Result<ArCommonArchiveValue> update(ArCommonArchiveValue arCommonArchiveValue){
        iArCommonArchiveValueService.saveOrUpdate(arCommonArchiveValue);
        return new ResultUtil<ArCommonArchiveValue>().setData(arCommonArchiveValue);
    }

    @RequestMapping(value = "/delByIds", method = RequestMethod.POST)
    @ApiOperation(value = "删除动态表单值")
    public Result<Object> delByIds(@RequestParam String[] ids){
        for(String id : ids){
            iArCommonArchiveValueService.removeById(id);
        }
        return ResultUtil.success();
    }
}
