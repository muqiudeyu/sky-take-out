package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;

import java.util.List;

public interface CategoryService {
    public void add(CategoryDTO categoryDTO);

    void startOrStop(Integer status, Long id);

    PageResult pageQuary(CategoryPageQueryDTO categoryPageQueryDTO);

    void delete(String id);

    void upDate(CategoryDTO categoryDTO);

    public List<Category> list(Integer type);
}
