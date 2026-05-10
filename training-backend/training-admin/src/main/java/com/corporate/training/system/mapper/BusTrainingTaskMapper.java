package com.corporate.training.system.mapper;

import java.util.List;
import com.corporate.training.system.domain.BusTrainingTask;

/**
 * 培训任务安排Mapper接口
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
public interface BusTrainingTaskMapper 
{
    /**
     * 查询培训任务安排
     * 
     * @param taskId 培训任务安排主键
     * @return 培训任务安排
     */
    public BusTrainingTask selectBusTrainingTaskByTaskId(Long taskId);

    /**
     * 查询培训任务安排列表
     * 
     * @param busTrainingTask 培训任务安排
     * @return 培训任务安排集合
     */
    public List<BusTrainingTask> selectBusTrainingTaskList(BusTrainingTask busTrainingTask);

    /**
     * 新增培训任务安排
     * 
     * @param busTrainingTask 培训任务安排
     * @return 结果
     */
    public int insertBusTrainingTask(BusTrainingTask busTrainingTask);

    /**
     * 修改培训任务安排
     * 
     * @param busTrainingTask 培训任务安排
     * @return 结果
     */
    public int updateBusTrainingTask(BusTrainingTask busTrainingTask);

    /**
     * 删除培训任务安排
     * 
     * @param taskId 培训任务安排主键
     * @return 结果
     */
    public int deleteBusTrainingTaskByTaskId(Long taskId);

    /**
     * 批量删除培训任务安排
     * 
     * @param taskIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteBusTrainingTaskByTaskIds(Long[] taskIds);
}
