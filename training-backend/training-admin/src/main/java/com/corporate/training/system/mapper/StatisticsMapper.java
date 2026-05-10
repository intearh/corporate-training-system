package com.corporate.training.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StatisticsMapper
{
    Map<String, Object> selectDashboardCardStatistics();

    List<Map<String, Object>> selectDeptTrainingData();

    List<Map<String, Object>> selectScoreDistributionData();

    List<Map<String, Object>> selectYearlyTrendData();
}
