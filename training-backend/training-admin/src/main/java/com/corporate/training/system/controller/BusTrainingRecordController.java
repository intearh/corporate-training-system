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
import com.corporate.training.system.domain.BusTrainingRecord;
import com.corporate.training.system.service.IBusTrainingRecordService;
import com.corporate.training.common.utils.poi.ExcelUtil;
import com.corporate.training.common.core.page.TableDataInfo;

/**
 * 培训报名与成绩记录Controller
 *
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
@RestController
@RequestMapping("/system/record")
public class BusTrainingRecordController extends BaseController
{
    @Autowired
    private IBusTrainingRecordService busTrainingRecordService;

    /**
     * 查询培训报名与成绩记录列表
     */
    @GetMapping("/list")
    public TableDataInfo list(BusTrainingRecord busTrainingRecord)
    {
        startPage();
        List<BusTrainingRecord> list = busTrainingRecordService.selectBusTrainingRecordList(busTrainingRecord);
        return getDataTable(list);
    }

    /**
     * 导出培训报名与成绩记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:record:export')")
    @Log(title = "培训报名与成绩记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BusTrainingRecord busTrainingRecord)
    {
        List<BusTrainingRecord> list = busTrainingRecordService.selectBusTrainingRecordList(busTrainingRecord);
        ExcelUtil<BusTrainingRecord> util = new ExcelUtil<BusTrainingRecord>(BusTrainingRecord.class);
        util.exportExcel(response, list, "培训报名与成绩记录数据");
    }

    /**
     * 获取培训报名与成绩记录详细信息
     */
    @GetMapping(value = "/{recordId}")
    public AjaxResult getInfo(@PathVariable("recordId") Long recordId)
    {
        return success(busTrainingRecordService.selectBusTrainingRecordByRecordId(recordId));
    }

    /**
     * 新增培训报名与成绩记录
     */
    @Log(title = "培训报名与成绩记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BusTrainingRecord busTrainingRecord)
    {
        return toAjax(busTrainingRecordService.insertBusTrainingRecord(busTrainingRecord));
    }

    /**
     * 修改培训报名与成绩记录
     */
    @PreAuthorize("@ss.hasPermi('system:record:edit')")
    @Log(title = "培训报名与成绩记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BusTrainingRecord busTrainingRecord)
    {
        return toAjax(busTrainingRecordService.updateBusTrainingRecord(busTrainingRecord));
    }

    /**
     * 删除培训报名与成绩记录
     */
    @PreAuthorize("@ss.hasPermi('system:record:remove')")
    @Log(title = "培训报名与成绩记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds)
    {
        return toAjax(busTrainingRecordService.deleteBusTrainingRecordByRecordIds(recordIds));
    }

    /**
     * 审核通过培训报名与成绩记录
     * 适配前端 PUT 请求，通过请求体接收 recordId
     */
    @PreAuthorize("@ss.hasPermi('system:record:audit')")
    @Log(title = "培训报名与成绩记录", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody BusTrainingRecord busTrainingRecord)
    {
        return toAjax(busTrainingRecordService.auditBusTrainingRecord(busTrainingRecord.getRecordId()));
    }

    /**
     * 查询我的培训报名与成绩记录列表（专供前台员工）
     * 确保只返回当前登录用户的记录
     */
    @GetMapping("/myList")
    public TableDataInfo myList(BusTrainingRecord busTrainingRecord)
    {
        startPage();
        List<BusTrainingRecord> list = busTrainingRecordService.selectMyTrainingRecordList(busTrainingRecord);
        return getDataTable(list);
    }

    /**
     * 取消培训报名
     */
    @Log(title = "培训报名与成绩记录", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel/{recordId}")
    public AjaxResult cancelBusTrainingRecord(@PathVariable Long recordId)
    {
        return toAjax(busTrainingRecordService.cancelBusTrainingRecord(recordId));
    }
}