package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Api(tags = "分类管理")
@RequestMapping("/admin/category")
@Slf4j
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping()
    @ApiOperation("新增分类")
    public Result add(@RequestBody CategoryDTO categoryDTO){
        log.info("新增分类：{}",categoryDTO);
        categoryService.add(categoryDTO);
        return Result.success();
    }

    @PostMapping("status/{status}")
    @ApiOperation("启用禁用分类")
    public Result startOrStop(@PathVariable Integer status, Long id){
        categoryService.startOrStop(status,id);
        log.info("启用禁用分类：{}",status);
        return Result.success();
    }

    @ApiOperation("进行分页查询")
    @GetMapping("page")
    public Result<PageResult> pageQuary(CategoryPageQueryDTO categoryPageQueryDTO){
        log.info("分页查询");
        PageResult pageResult =  categoryService.pageQuary(categoryPageQueryDTO);
        return Result.success(pageResult);
    }

    @DeleteMapping()
    @ApiOperation("删除操作")
    public Result delete(@RequestParam String id ){
        log.info("删除id为{}的分类",id);
        categoryService.delete(id);
        return Result.success();
    }

    @PutMapping()
    @ApiOperation("修改分类")
    public Result upDate(@RequestBody CategoryDTO categoryDTO){
        log.info("修改分类");
        categoryService.upDate(categoryDTO);
        return Result.success();
    }

    @GetMapping("/list")
    @ApiOperation("根据类型查询分类")
    public Result<List<Category>> list(@RequestParam Integer type ){
        log.info("根据type为{}进行分类",type);
        List<Category> lists =  categoryService.list(type);
        return Result.success(lists);
    }
}
