package com.corporate.training.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.corporate.training.common.annotation.Log;
import com.corporate.training.common.core.controller.BaseController;
import com.corporate.training.common.core.domain.AjaxResult;
import com.corporate.training.common.core.page.TableDataInfo;
import com.corporate.training.common.enums.BusinessType;
import com.corporate.training.common.utils.poi.ExcelUtil;
import com.corporate.training.system.domain.BusCourse;
import com.corporate.training.system.service.IBusCourseService;

/**
 * Course resource controller.
 */
@RestController
@RequestMapping("/system/course")
public class BusCourseController extends BaseController
{
    @Autowired
    private IBusCourseService busCourseService;

    /**
     * Course lobby list for authenticated employees.
     * Permission interception is intentionally removed here.
     */
    @GetMapping("/list")
    public TableDataInfo list(BusCourse busCourse)
    {
        startPage();
        List<BusCourse> list = busCourseService.selectBusCourseList(busCourse);
        return getDataTable(list);
    }

    /**
     * Export course list.
     */
    @PreAuthorize("@ss.hasPermi('system:course:export')")
    @Log(title = "Course Resource", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BusCourse busCourse)
    {
        List<BusCourse> list = busCourseService.selectBusCourseList(busCourse);
        ExcelUtil<BusCourse> util = new ExcelUtil<BusCourse>(BusCourse.class);
        util.exportExcel(response, list, "course_resource");
    }

    /**
     * Query course details.
     */
    // Employee portal needs to access course details with token only.
    @GetMapping(value = "/{courseId}")
    public AjaxResult getInfo(@PathVariable("courseId") Long courseId)
    {
        return success(busCourseService.selectBusCourseByCourseId(courseId));
    }

    /**
     * Create a course.
     */
    @PreAuthorize("@ss.hasPermi('system:course:add')")
    @Log(title = "Course Resource", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BusCourse busCourse)
    {
        return toAjax(busCourseService.insertBusCourse(busCourse));
    }

    /**
     * Update a course.
     */
    @PreAuthorize("@ss.hasPermi('system:course:edit')")
    @Log(title = "Course Resource", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BusCourse busCourse)
    {
        return toAjax(busCourseService.updateBusCourse(busCourse));
    }

    /**
     * Delete courses.
     */
    @PreAuthorize("@ss.hasPermi('system:course:remove')")
    @Log(title = "Course Resource", businessType = BusinessType.DELETE)
    @DeleteMapping("/{courseIds}")
    public AjaxResult remove(@PathVariable Long[] courseIds)
    {
        return toAjax(busCourseService.deleteBusCourseByCourseIds(courseIds));
    }
}
