package com.corporate.training.system.mapper;

import java.util.List;
import com.corporate.training.system.domain.BusTrainingRecord;

/**
 * 培训报名与成绩记录Mapper接口
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
public interface BusTrainingRecordMapper 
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
     * 删除培训报名与成绩记录
     * 
     * @param recordId 培训报名与成绩记录主键
     * @return 结果
     */
    public int deleteBusTrainingRecordByRecordId(Long recordId);

    /**
     * 批量删除培训报名与成绩记录
     * 
     * @param recordIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteBusTrainingRecordByRecordIds(Long[] recordIds);
}
