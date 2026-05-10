package com.corporate.training.system.service.impl;

import java.util.List;
import com.corporate.training.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.corporate.training.system.mapper.BusTrainingTaskMapper;
import com.corporate.training.system.domain.BusTrainingTask;
import com.corporate.training.system.service.IBusTrainingTaskService;

/**
 * 培训任务安排Service业务层处理
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
@Service
public class BusTrainingTaskServiceImpl implements IBusTrainingTaskService 
{
    @Autowired
    private BusTrainingTaskMapper busTrainingTaskMapper;

    /**
     * 查询培训任务安排
     * 
     * @param taskId 培训任务安排主键
     * @return 培训任务安排
     */
    @Override
    public BusTrainingTask selectBusTrainingTaskByTaskId(Long taskId)
    {
        return busTrainingTaskMapper.selectBusTrainingTaskByTaskId(taskId);
    }

    /**
     * 查询培训任务安排列表
     * 
     * @param busTrainingTask 培训任务安排
     * @return 培训任务安排
     */
    @Override
    public List<BusTrainingTask> selectBusTrainingTaskList(BusTrainingTask busTrainingTask)
    {
        return busTrainingTaskMapper.selectBusTrainingTaskList(busTrainingTask);
    }

    /**
     * 新增培训任务安排
     * 
     * @param busTrainingTask 培训任务安排
     * @return 结果
     */
    @Override
    public int insertBusTrainingTask(BusTrainingTask busTrainingTask)
    {
        busTrainingTask.setCreateTime(DateUtils.getNowDate());
        return busTrainingTaskMapper.insertBusTrainingTask(busTrainingTask);
    }

    /**
     * 修改培训任务安排
     * 
     * @param busTrainingTask 培训任务安排
     * @return 结果
     */
    @Override
    public int updateBusTrainingTask(BusTrainingTask busTrainingTask)
    {
        busTrainingTask.setUpdateTime(DateUtils.getNowDate());
        return busTrainingTaskMapper.updateBusTrainingTask(busTrainingTask);
    }

    /**
     * 批量删除培训任务安排
     * 
     * @param taskIds 需要删除的培训任务安排主键
     * @return 结果
     */
    @Override
    public int deleteBusTrainingTaskByTaskIds(Long[] taskIds)
    {
        return busTrainingTaskMapper.deleteBusTrainingTaskByTaskIds(taskIds);
    }

    /**
     * 删除培训任务安排信息
     * 
     * @param taskId 培训任务安排主键
     * @return 结果
     */
    @Override
    public int deleteBusTrainingTaskByTaskId(Long taskId)
    {
        return busTrainingTaskMapper.deleteBusTrainingTaskByTaskId(taskId);
    }
}
