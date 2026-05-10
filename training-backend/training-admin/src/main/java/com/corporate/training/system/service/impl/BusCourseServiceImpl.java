package com.corporate.training.system.service.impl;

import java.util.List;
import com.corporate.training.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.corporate.training.system.mapper.BusCourseMapper;
import com.corporate.training.system.domain.BusCourse;
import com.corporate.training.system.service.IBusCourseService;

/**
 * 课程资源Service业务层处理
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
@Service
public class BusCourseServiceImpl implements IBusCourseService 
{
    @Autowired
    private BusCourseMapper busCourseMapper;

    /**
     * 查询课程资源
     * 
     * @param courseId 课程资源主键
     * @return 课程资源
     */
    @Override
    public BusCourse selectBusCourseByCourseId(Long courseId)
    {
        return busCourseMapper.selectBusCourseByCourseId(courseId);
    }

    /**
     * 查询课程资源列表
     * 
     * @param busCourse 课程资源
     * @return 课程资源
     */
    @Override
    public List<BusCourse> selectBusCourseList(BusCourse busCourse)
    {
        return busCourseMapper.selectBusCourseList(busCourse);
    }

    /**
     * 新增课程资源
     * 
     * @param busCourse 课程资源
     * @return 结果
     */
    @Override
    public int insertBusCourse(BusCourse busCourse)
    {
        busCourse.setCreateTime(DateUtils.getNowDate());
        return busCourseMapper.insertBusCourse(busCourse);
    }

    /**
     * 修改课程资源
     * 
     * @param busCourse 课程资源
     * @return 结果
     */
    @Override
    public int updateBusCourse(BusCourse busCourse)
    {
        busCourse.setUpdateTime(DateUtils.getNowDate());
        return busCourseMapper.updateBusCourse(busCourse);
    }

    /**
     * 批量删除课程资源
     * 
     * @param courseIds 需要删除的课程资源主键
     * @return 结果
     */
    @Override
    public int deleteBusCourseByCourseIds(Long[] courseIds)
    {
        return busCourseMapper.deleteBusCourseByCourseIds(courseIds);
    }

    /**
     * 删除课程资源信息
     * 
     * @param courseId 课程资源主键
     * @return 结果
     */
    @Override
    public int deleteBusCourseByCourseId(Long courseId)
    {
        return busCourseMapper.deleteBusCourseByCourseId(courseId);
    }
}
