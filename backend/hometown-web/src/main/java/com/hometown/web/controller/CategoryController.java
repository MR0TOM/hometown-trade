package com.hometown.web.controller;

import com.hometown.common.api.R;
import com.hometown.common.security.RoleConst;
import com.hometown.domain.entity.Category;
import com.hometown.domain.vo.CategoryVO;
import com.hometown.service.category.CategoryService;
import com.hometown.web.security.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "商品分类")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "分类树（前台）")
    @GetMapping
    public R<List<CategoryVO>> tree() {
        return R.ok(categoryService.tree());
    }

    @Operation(summary = "全部分类（后台平铺）")
    @GetMapping("/all")
    @RequireRole(RoleConst.ADMIN)
    public R<List<Category>> all() {
        return R.ok(categoryService.listAll());
    }

    @Operation(summary = "新增/修改分类")
    @PostMapping
    @RequireRole(RoleConst.ADMIN)
    public R<Void> save(@RequestBody Category category) {
        categoryService.save(category);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "修改分类")
    @PutMapping("/{id}")
    @RequireRole(RoleConst.ADMIN)
    public R<Void> update(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.save(category);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    @RequireRole(RoleConst.ADMIN)
    public R<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return R.ok("已删除", null);
    }
}
