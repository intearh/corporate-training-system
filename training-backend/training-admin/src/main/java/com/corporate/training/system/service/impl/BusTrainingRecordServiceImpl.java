package com.corporate.training.system.service.impl;

import java.util.List;
import com.corporate.training.common.utils.DateUtils;
import com.corporate.training.common.utils.SecurityUtils;
import com.corporate.training.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.corporate.training.system.mapper.BusTrainingRecordMapper;
import com.corporate.training.system.domain.BusTrainingRecord;
import com.corporate.training.system.service.IBusTrainingRecordService;

/**
 * 培训报名与成绩记录Service业务层处理
 *
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
@Service
public class BusTrainingRecordServiceImpl implements IBusTrainingRecordService
{
    @Autowired
    private BusTrainingRecordMapper busTrainingRecordMapper;

    /**
     * 查询培训报名与成绩记录
     *
     * @param recordId 培训报名与成绩记录主键
     * @return 培训报名与成绩记录
     */
    @Override
    public BusTrainingRecord selectBusTrainingRecordByRecordId(Long recordId)
    {
        return busTrainingRecordMapper.selectBusTrainingRecordByRecordId(recordId);
    }

    /**
     * 查询培训报名与成绩记录列表
     *
     * @param busTrainingRecord 培训报名与成绩记录
     * @return 培训报名与成绩记录
     */
    @Override
    public List<BusTrainingRecord> selectBusTrainingRecordList(BusTrainingRecord busTrainingRecord)
    {
        return busTrainingRecordMapper.selectBusTrainingRecordList(busTrainingRecord);
    }

    /**
     * 新增培训报名与成绩记录
     *
     * @param busTrainingRecord 培训报名与成绩记录
     * @return 结果
     */
    @Override
    public int insertBusTrainingRecord(BusTrainingRecord busTrainingRecord)
    {
        Long bodyUserId = busTrainingRecord.getUserId();
        if (bodyUserId == null || bodyUserId == 0L)
        {
            busTrainingRecord.setUserId(SecurityUtils.getUserId());
        }
        if (StringUtils.isEmpty(busTrainingRecord.getStatus()))
        {
            busTrainingRecord.setStatus("0");
        }
        if (StringUtils.isEmpty(busTrainingRecord.getSignStatus()))
        {
            busTrainingRecord.setSignStatus("0");
        }
        busTrainingRecord.setCreateTime(DateUtils.getNowDate());
        return busTrainingRecordMapper.insertBusTrainingRecord(busTrainingRecord);
    }

    /**
     * 修改培训报名与成绩记录
     *
     * @param busTrainingRecord 培训报名与成绩记录
     * @return 结果
     */
    @Override
    public int updateBusTrainingRecord(BusTrainingRecord busTrainingRecord)
    {
        return busTrainingRecordMapper.updateBusTrainingRecord(busTrainingRecord);
    }

    /**
     * 批量删除培训报名与成绩记录
     *
     * @param recordIds 需要删除的培训报名与成绩记录主键
     * @return 结果
     */
    @Override
    public int deleteBusTrainingRecordByRecordIds(Long[] recordIds)
    {
        return busTrainingRecordMapper.deleteBusTrainingRecordByRecordIds(recordIds);
    }

    /**
     * 删除培训报名与成绩记录信息
     *
     * @param recordId 培训报名与成绩记录主键
     * @return 结果
     */
    @Override
    public int deleteBusTrainingRecordByRecordId(Long recordId)
    {
        return busTrainingRecordMapper.deleteBusTrainingRecordByRecordId(recordId);
    }

    /**
     * 审核通过培训报名与成绩记录
     *
     * @param recordId 培训报名与成绩记录主键
     * @return 结果
     */
    @Override
    public int auditBusTrainingRecord(Long recordId)
    {
        BusTrainingRecord record = new BusTrainingRecord();
        record.setRecordId(recordId);
        record.setStatus("1"); // 1表示已通过
        return busTrainingRecordMapper.updateBusTrainingRecord(record);
    }

    /**
     * 查询当前登录用户的培训报名与成绩记录列表
     *
     * @param busTrainingRecord 查询条件
     * @return 培训报名与成绩记录集合
     */
    @Override
    public List<BusTrainingRecord> selectMyTrainingRecordList(BusTrainingRecord busTrainingRecord)
    {
        // 强制使用当前登录用户的ID作为查询条件，确保只查询本人的培训记录
        Long userId = SecurityUtils.getUserId();
        busTrainingRecord.setUserId(userId);

        return busTrainingRecordMapper.selectBusTrainingRecordList(busTrainingRecord);
    }

    /**
     * 取消培训报名
     *
     * @param recordId 培训报名记录ID
     * @return 结果
     */
    @Override
    public int cancelBusTrainingRecord(Long recordId)
    {
        BusTrainingRecord record = new BusTrainingRecord();
        record.setRecordId(recordId);
        record.setStatus("3"); // 3表示已取消
        return busTrainingRecordMapper.updateBusTrainingRecord(record);
    }
}