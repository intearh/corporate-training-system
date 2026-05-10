package com.corporate.training.system.service;

import java.util.List;
import com.corporate.training.system.domain.BusCourse;

/**
 * 课程资源Service接口
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
public interface IBusCourseService 
{
    /**
     * 查询课程资源
     * 
     * @param courseId 课程资源主键
     * @return 课程资源
     */
    public BusCourse selectBusCourseByCourseId(Long courseId);

    /**
     * 查询课程资源列表
     * 
     * @param busCourse 课程资源
     * @return 课程资源集合
     */
    public List<BusCourse> selectBusCourseList(BusCourse busCourse);

    /**
     * 新增课程资源
     * 
     * @param busCourse 课程资源
     * @return 结果
     */
    public int insertBusCourse(BusCourse busCourse);

    /**
     * 修改课程资源
     * 
     * @param busCourse 课程资源
     * @return 结果
     */
    public int updateBusCourse(BusCourse busCourse);

    /**
     * 批量删除课程资源
     * 
     * @param courseIds 需要删除的课程资源主键集合
     * @return 结果
     */
    public int deleteBusCourseByCourseIds(Long[] courseIds);

    /**
     * 删除课程资源信息
     * 
     * @param courseId 课程资源主键
     * @return 结果
     */
    public int deleteBusCourseByCourseId(Long courseId);
}
