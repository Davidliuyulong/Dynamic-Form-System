package cn.zwz.form.controller;

import cn.zwz.basics.utils.PageUtil;
import cn.zwz.basics.utils.ResultUtil;
import cn.zwz.basics.baseVo.PageVo;
import cn.zwz.basics.baseVo.Result;
import cn.zwz.data.utils.ZwzNullUtils;
import cn.zwz.form.entity.ArCommonArchive;
import cn.zwz.form.service.IArCommonArchiveService;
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
@Api(tags = "动态表单类型管理接口")
@RequestMapping("/zwz/arCommonArchiveMore")
@Transactional
public class ArCommonArchiveMoreController {

    @Autowired
    private IArCommonArchiveService iArCommonArchiveService;

    @RequestMapping(value = "/getOne", method = RequestMethod.GET)
    @ApiOperation(value = "查询单条动态表单类型")
    public Result<ArCommonArchive> get(@RequestParam String id){
        return new ResultUtil<ArCommonArchive>().setData(iArCommonArchiveService.getById(id));
    }

    @RequestMapping(value = "/count", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单类型个数")
    public Result<Long> getCount(){
        return new ResultUtil<Long>().setData(iArCommonArchiveService.count());
    }

    @RequestMapping(value = "/getAll", method = RequestMethod.GET)
    @ApiOperation(value = "查询全部动态表单类型")
    public Result<List<ArCommonArchive>> getAll(){
        return new ResultUtil<List<ArCommonArchive>>().setData(iArCommonArchiveService.list());
    }

    @RequestMapping(value = "/getByPage", method = RequestMethod.GET)
    @ApiOperation(value = "查询动态表单类型")
    public Result<IPage<ArCommonArchive>> getByPage(@ModelAttribute ArCommonArchive arCommonArchive ,@ModelAttribute PageVo page){
        QueryWrapper<ArCommonArchive> qw = new QueryWrapper<>();
        if(!ZwzNullUtils.isNull(arCommonArchive.getTitle())) {
            qw.like("title",arCommonArchive.getTitle());
        }
        IPage<ArCommonArchive> data = iArCommonArchiveService.page(PageUtil.initMpPage(page),qw);
        return new ResultUtil<IPage<ArCommonArchive>>().setData(data);
    }

    @RequestMapping(value = "/insertOrUpdate", method = RequestMethod.POST)
    @ApiOperation(value = "增改动态表单类型")
    public Result<ArCommonArchive> saveOrUpdate(ArCommonArchive arCommonArchive){
        if(iArCommonArchiveService.saveOrUpdate(arCommonArchive)){
            return new ResultUtil<ArCommonArchive>().setData(arCommonArchive);
        }
        return ResultUtil.error();
    }

    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    @ApiOperation(value = "新增动态表单类型")
    public Result<ArCommonArchive> insert(ArCommonArchive arCommonArchive){
        iArCommonArchiveService.saveOrUpdate(arCommonArchive);
        return new ResultUtil<ArCommonArchive>().setData(arCommonArchive);
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ApiOperation(value = "编辑动态表单类型")
    public Result<ArCommonArchive> update(ArCommonArchive arCommonArchive){
        iArCommonArchiveService.saveOrUpdate(arCommonArchive);
        return new ResultUtil<ArCommonArchive>().setData(arCommonArchive);
    }

    @RequestMapping(value = "/delByIds", method = RequestMethod.POST)
    @ApiOperation(value = "删除动态表单类型")
    public Result<Object> delByIds(@RequestParam String[] ids){
        for(String id : ids){
            iArCommonArchiveService.removeById(id);
        }
        return ResultUtil.success();
    }
}
