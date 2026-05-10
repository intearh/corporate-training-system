package com.corporate.training.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.corporate.training.common.annotation.Log;
import com.corporate.training.common.core.controller.BaseController;
import com.corporate.training.common.core.domain.AjaxResult;
import com.corporate.training.common.enums.BusinessType;
import com.corporate.training.system.domain.BusTrainingTask;
import com.corporate.training.system.service.IBusTrainingTaskService;
import com.corporate.training.common.utils.poi.ExcelUtil;
import com.corporate.training.common.core.page.TableDataInfo;

/**
 * 培训任务安排Controller
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
@RestController
@RequestMapping("/system/task")
public class BusTrainingTaskController extends BaseController
{
    @Autowired
    private IBusTrainingTaskService busTrainingTaskService;

    /**
     * 查询培训任务安排列表
     */
    // Employee portal needs to access the task list with token only.
    @GetMapping("/list")
    public TableDataInfo list(BusTrainingTask busTrainingTask)
    {
        startPage();
        List<BusTrainingTask> list = busTrainingTaskService.selectBusTrainingTaskList(busTrainingTask);
        return getDataTable(list);
    }

    /**
     * 导出培训任务安排列表
     */
    @PreAuthorize("@ss.hasPermi('system:task:export')")
    @Log(title = "培训任务安排", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BusTrainingTask busTrainingTask)
    {
        List<BusTrainingTask> list = busTrainingTaskService.selectBusTrainingTaskList(busTrainingTask);
        ExcelUtil<BusTrainingTask> util = new ExcelUtil<BusTrainingTask>(BusTrainingTask.class);
        util.exportExcel(response, list, "培训任务安排数据");
    }

    /**
     * 获取培训任务安排详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:task:query')")
    @GetMapping(value = "/{taskId}")
    public AjaxResult getInfo(@PathVariable("taskId") Long taskId)
    {
        return success(busTrainingTaskService.selectBusTrainingTaskByTaskId(taskId));
    }

    /**
     * 新增培训任务安排
     */
    @PreAuthorize("@ss.hasPermi('system:task:add')")
    @Log(title = "培训任务安排", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BusTrainingTask busTrainingTask)
    {
        return toAjax(busTrainingTaskService.insertBusTrainingTask(busTrainingTask));
    }

    /**
     * 修改培训任务安排
     */
    @PreAuthorize("@ss.hasPermi('system:task:edit')")
    @Log(title = "培训任务安排", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BusTrainingTask busTrainingTask)
    {
        return toAjax(busTrainingTaskService.updateBusTrainingTask(busTrainingTask));
    }

    /**
     * 删除培训任务安排
     */
    @PreAuthorize("@ss.hasPermi('system:task:remove')")
    @Log(title = "培训任务安排", businessType = BusinessType.DELETE)
	@DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds)
    {
        return toAjax(busTrainingTaskService.deleteBusTrainingTaskByTaskIds(taskIds));
    }
}
