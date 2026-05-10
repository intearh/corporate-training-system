package com.corporate.training.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.corporate.training.common.annotation.Excel;
import com.corporate.training.common.core.domain.BaseEntity;

/**
 * 培训报名与成绩记录对象 bus_training_record
 * 
 * @author 企业培训系统开发团队
 * @date 2026-03-18
 */
public class BusTrainingRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long recordId;

    /** 培训任务ID */
    @Excel(name = "培训任务ID")
    private Long taskId;

    /** 员工ID */
    @Excel(name = "员工ID")
    private Long userId;

    /** 签到状态（0未签到 1已签到） */
    @Excel(name = "签到状态", readConverterExp = "0=未签到,1=已签到")
    private String signStatus;

    /** 考核成绩 */
    @Excel(name = "考核成绩")
    private BigDecimal score;

    /** 审核状态（0待审核 1已通过 2已拒绝 3已取消） */
    @Excel(name = "审核状态", readConverterExp = "0=待审核,1=已通过,2=已拒绝,3=已取消")
    private String status;

    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String nickName;

    /** 课程名称 */
    @Excel(name = "课程名称")
    private String courseName;

    /** 培训时间（从任务表关联） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "培训时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date trainTime;

    /** 培训地点（从任务表关联） */
    @Excel(name = "培训地点")
    private String trainLocation;

    public void setRecordId(Long recordId) 
    {
        this.recordId = recordId;
    }

    public Long getRecordId() 
    {
        return recordId;
    }

    public void setTaskId(Long taskId) 
    {
        this.taskId = taskId;
    }

    public Long getTaskId() 
    {
        return taskId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setSignStatus(String signStatus) 
    {
        this.signStatus = signStatus;
    }

    public String getSignStatus() 
    {
        return signStatus;
    }

    public void setScore(BigDecimal score) 
    {
        this.score = score;
    }

    public BigDecimal getScore() 
    {
        return score;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setCourseName(String courseName)
    {
        this.courseName = courseName;
    }

    public String getCourseName()
    {
        return courseName;
    }

    public void setTrainTime(Date trainTime)
    {
        this.trainTime = trainTime;
    }

    public Date getTrainTime()
    {
        return trainTime;
    }

    public void setTrainLocation(String trainLocation)
    {
        this.trainLocation = trainLocation;
    }

    public String getTrainLocation()
    {
        return trainLocation;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("recordId", getRecordId())
            .append("taskId", getTaskId())
            .append("userId", getUserId())
            .append("signStatus", getSignStatus())
            .append("score", getScore())
            .append("createTime", getCreateTime())
            .append("nickName", getNickName())
            .append("courseName", getCourseName())
            .append("status", getStatus())
            .append("trainTime", getTrainTime())
            .append("trainLocation", getTrainLocation())
            .toString();
    }
}
