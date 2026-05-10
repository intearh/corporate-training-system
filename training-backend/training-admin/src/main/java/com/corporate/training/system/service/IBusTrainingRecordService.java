package com.corporate.training.system.service;

import java.util.List;
import com.corporate.training.system.domain.BusTrainingRecord;

/**
 * 培训报名与成绩记录Service接口
 *
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
public interface IBusTrainingRecordService
{
    /**
     * 查询培训报名与成绩记录
     *
     * @param recordId 培训报名与成绩记录主键
     * @return 培训报名与成绩记录
     */
    public BusTrainingRecord selectBusTrainingRecordByRecordId(Long recordId);

    /**
     * 查询培训报名与成绩记录列表
     *
     * @param busTrainingRecord 培训报名与成绩记录
     * @return 培训报名与成绩记录集合
     */
    public List<BusTrainingRecord> selectBusTrainingRecordList(BusTrainingRecord busTrainingRecord);

    /**
     * 新增培训报名与成绩记录
     *
     * @param busTrainingRecord 培训报名与成绩记录
     * @return 结果
     */
    public int insertBusTrainingRecord(BusTrainingRecord busTrainingRecord);

    /**
     * 修改培训报名与成绩记录
     *
     * @param busTrainingRecord 培训报名与成绩记录
     * @return 结果
     */
    public int updateBusTrainingRecord(BusTrainingRecord busTrainingRecord);

    /**
     * 批量删除培训报名与成绩记录
     *
     * @param recordIds 需要删除的培训报名与成绩记录主键集合
     * @return 结果
     */
    public int deleteBusTrainingRecordByRecordIds(Long[] recordIds);

    /**
     * 删除培训报名与成绩记录信息
     *
     * @param recordId 培训报名与成绩记录主键
     * @return 结果
     */
    public int deleteBusTrainingRecordByRecordId(Long recordId);

    /**
     * 审核通过培训报名与成绩记录
     *
     * @param recordId 记录ID
     * @return 结果
     */
    public int auditBusTrainingRecord(Long recordId);

    /**
     * 查询我的培训报名与成绩记录列表（专供前台员工）
     *
     * @param busTrainingRecord 培训报名与成绩记录
     * @return 培训报名与成绩记录集合
     */
    public List<BusTrainingRecord> selectMyTrainingRecordList(BusTrainingRecord busTrainingRecord);

    /**
     * 取消培训报名
     *
     * @param recordId 培训报名记录ID
     * @return 结果
     */
    public int cancelBusTrainingRecord(Long recordId);
}