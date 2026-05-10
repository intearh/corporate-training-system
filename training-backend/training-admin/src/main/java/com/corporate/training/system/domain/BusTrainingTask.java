package com.corporate.training.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.corporate.training.common.annotation.Excel;
import com.corporate.training.common.core.domain.BaseEntity;

/**
 * 培训任务安排对象 bus_training_task
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
public class BusTrainingTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long taskId;

    /** 关联的课程ID */
    @Excel(name = "关联的课程ID")
    private Long courseId;

    /** 培训任务名称 */
    @Excel(name = "培训任务名称")
    private String taskName;

    /** 培训地点（线上填URL） */
    @Excel(name = "培训地点", readConverterExp = "线=上填URL")
    private String location;

    /** 培训开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "培训开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startTime;

    /** 培训结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "培训结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endTime;

    /** 报名截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "报名截止时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date deadline;

    /** 最大参与人数（0为不限） */
    @Excel(name = "最大参与人数", readConverterExp = "0=为不限")
    private Long maxParticipants;

    /** 当前报名人数 */
    @Excel(name = "当前报名人数")
    private Long currentParticipants;

    /** 任务状态（0未开始 1进行中 2已结束） */
    @Excel(name = "任务状态", readConverterExp = "0=未开始,1=进行中,2=已结束")
    private String status;

    /** 讲师姓名 */
    @Excel(name = "讲师姓名")
    private String instructorName;

    public void setTaskId(Long taskId) 
    {
        this.taskId = taskId;
    }

    public Long getTaskId() 
    {
        return taskId;
    }

    public void setCourseId(Long courseId) 
    {
        this.courseId = courseId;
    }

    public Long getCourseId() 
    {
        return courseId;
    }

    public void setTaskName(String taskName) 
    {
        this.taskName = taskName;
    }

    public String getTaskName() 
    {
        return taskName;
    }

    public void setLocation(String location) 
    {
        this.location = location;
    }

    public String getLocation() 
    {
        return location;
    }

    public void setStartTime(Date startTime) 
    {
        this.startTime = startTime;
    }

    public Date getStartTime() 
    {
        return startTime;
    }

    public void setEndTime(Date endTime) 
    {
        this.endTime = endTime;
    }

    public Date getEndTime() 
    {
        return endTime;
    }

    public void setDeadline(Date deadline) 
    {
        this.deadline = deadline;
    }

    public Date getDeadline() 
    {
        return deadline;
    }

    public void setMaxParticipants(Long maxParticipants) 
    {
        this.maxParticipants = maxParticipants;
    }

    public Long getMaxParticipants() 
    {
        return maxParticipants;
    }

    public void setCurrentParticipants(Long currentParticipants) 
    {
        this.currentParticipants = currentParticipants;
    }

    public Long getCurrentParticipants() 
    {
        return currentParticipants;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setInstructorName(String instructorName) 
    {
        this.instructorName = instructorName;
    }

    public String getInstructorName() 
    {
        return instructorName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("taskId", getTaskId())
            .append("courseId", getCourseId())
            .append("taskName", getTaskName())
            .append("location", getLocation())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("deadline", getDeadline())
            .append("maxParticipants", getMaxParticipants())
            .append("currentParticipants", getCurrentParticipants())
            .append("status", getStatus())
            .append("instructorName", getInstructorName())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
