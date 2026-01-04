package cn.zwz.form.controller;

import cn.zwz.basics.utils.PageUtil;
import cn.zwz.basics.utils.ResultUtil;
import cn.zwz.basics.baseVo.PageVo;
import cn.zwz.basics.baseVo.Result;
import cn.zwz.data.utils.ZwzNullUtils;
import cn.zwz.form.entity.ArCommonArchiveItem;
import cn.zwz.form.service.IArCommonArchiveItemService;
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
@Api(tags = "动态表单档案管理接口")
@RequestMapping("/zwz/arCommonArchiveItem")
@Transactional
public class ArCommonArchiveItemController {

    @Autowired
    private IArCommonArchiveItemService iArCommonArchiveItemService;

    @RequestMapping(value = "/getOne", method = RequestMethod.GET)
    @ApiOperation(value = "查询单条动态表单档案")
    public Result<ArCommonArchiveItem> get(@RequestParam String id){
        return new ResultUtil<ArCommonArchiveItem>().setData(iArCommonArchiveItemService.getById(id));
    }

    @RequestMapping(value = "/count", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单档案个数")
    public Result<Long> getCount(){
        return new ResultUtil<Long>().setData(iArCommonArchiveItemService.count());
    }

    @RequestMapping(value = "/getAll", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单档案")
    public Result<List<ArCommonArchiveItem>> getAll(){
        return new ResultUtil<List<ArCommonArchiveItem>>().setData(iArCommonArchiveItemService.list());
    }

    @RequestMapping(value = "/getByPage", method = RequestMethod.GET)
    @ApiOperation(value = "查询动态表单档案")
    public Result<IPage<ArCommonArchiveItem>> getByPage(@ModelAttribute ArCommonArchiveItem arCommonArchiveItem ,@ModelAttribute PageVo page){
        QueryWrapper<ArCommonArchiveItem> qw = new QueryWrapper<>();
        if(!ZwzNullUtils.isNull(arCommonArchiveItem.getTitle())) {
            qw.like("title",arCommonArchiveItem.getTitle());
        }
        IPage<ArCommonArchiveItem> data = iArCommonArchiveItemService.page(PageUtil.initMpPage(page),qw);
        return new ResultUtil<IPage<ArCommonArchiveItem>>().setData(data);
    }

    @RequestMapping(value = "/insertOrUpdate", method = RequestMethod.POST)
    @ApiOperation(value = "增改动态表单档案")
    public Result<ArCommonArchiveItem> saveOrUpdate(ArCommonArchiveItem arCommonArchiveItem){
        if(iArCommonArchiveItemService.saveOrUpdate(arCommonArchiveItem)){
            return new ResultUtil<ArCommonArchiveItem>().setData(arCommonArchiveItem);
        }
        return ResultUtil.error();
    }

    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    @ApiOperation(value = "新增动态表单档案")
    public Result<ArCommonArchiveItem> insert(ArCommonArchiveItem arCommonArchiveItem){
        iArCommonArchiveItemService.saveOrUpdate(arCommonArchiveItem);
        return new ResultUtil<ArCommonArchiveItem>().setData(arCommonArchiveItem);
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ApiOperation(value = "编辑动态表单档案")
    public Result<ArCommonArchiveItem> update(ArCommonArchiveItem arCommonArchiveItem){
        iArCommonArchiveItemService.saveOrUpdate(arCommonArchiveItem);
        return new ResultUtil<ArCommonArchiveItem>().setData(arCommonArchiveItem);
    }

    @RequestMapping(value = "/delByIds", method = RequestMethod.POST)
    @ApiOperation(value = "删除动态表单档案")
    public Result<Object> delByIds(@RequestParam String[] ids){
        for(String id : ids){
            iArCommonArchiveItemService.removeById(id);
        }
        return ResultUtil.success();
    }
}
