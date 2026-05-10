package com.corporate.training.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.corporate.training.system.mapper.StatisticsMapper;
import com.corporate.training.system.service.IStatisticsService;

@Service
public class StatisticsServiceImpl implements IStatisticsService
{
    @Autowired
    private StatisticsMapper statisticsMapper;

    @Override
    public Map<String, Object> getDashboardCards()
    {
        Map<String, Object> statistics = statisticsMapper.selectDashboardCardStatistics();
        long totalParticipants = getLongValue(statistics, "totalParticipants");
        long totalCourses = getLongValue(statistics, "totalCourses");
        long passedCount = getLongValue(statistics, "passedCount");
        long scoredCount = getLongValue(statistics, "scoredCount");

        BigDecimal passRate = BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        if (scoredCount > 0)
        {
            passRate = BigDecimal.valueOf(passedCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(scoredCount), 1, RoundingMode.HALF_UP);
        }

        Map<String, Object> result = new LinkedHashMap<String, Object>(3);
        result.put("totalParticipants", totalParticipants);
        result.put("totalCourses", totalCourses);
        result.put("passRate", passRate);
        return result;
    }

    @Override
    public Map<String, Object> getDashboardCharts()
    {
        Map<String, Object> result = new LinkedHashMap<String, Object>(3);
        result.put("deptData", buildDeptData(statisticsMapper.selectDeptTrainingData()));
        result.put("scoreData", buildScoreData(statisticsMapper.selectScoreDistributionData()));
        result.put("trendData", getListValue(statisticsMapper.selectYearlyTrendData()));
        return result;
    }

    private long getLongValue(Map<String, Object> statistics, String key)
    {
        if (statistics == null)
        {
            return 0L;
        }
        Object value = statistics.get(key);
        if (value instanceof Number)
        {
            return ((Number) value).longValue();
        }
        return 0L;
    }

    private List<Map<String, Object>> getListValue(List<Map<String, Object>> dataList)
    {
        return dataList == null ? Collections.<Map<String, Object>>emptyList() : dataList;
    }

    private List<Map<String, Object>> buildDeptData(List<Map<String, Object>> dataList)
    {
        List<Map<String, Object>> sourceList = getListValue(dataList);
        List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>(sourceList.size());
        for (Map<String, Object> item : sourceList)
        {
            Map<String, Object> resultItem = new LinkedHashMap<String, Object>(2);
            String name = getStringValue(item, "name");
            resultItem.put("name", "UNASSIGNED".equals(name) ? "\u672a\u5206\u914d\u90e8\u95e8" : name);
            resultItem.put("value", getLongValue(item, "value"));
            resultList.add(resultItem);
        }
        return resultList;
    }

    private List<Map<String, Object>> buildScoreData(List<Map<String, Object>> dataList)
    {
        List<Map<String, Object>> sourceList = getListValue(dataList);
        List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>(sourceList.size());
        for (Map<String, Object> item : sourceList)
        {
            Map<String, Object> resultItem = new LinkedHashMap<String, Object>(2);
            resultItem.put("name", convertScoreLabel(getStringValue(item, "name")));
            resultItem.put("value", getLongValue(item, "value"));
            resultList.add(resultItem);
        }
        return resultList;
    }

    private String getStringValue(Map<String, Object> statistics, String key)
    {
        if (statistics == null)
        {
            return "";
        }
        Object value = statistics.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    private String convertScoreLabel(String name)
    {
        if ("excellent".equals(name))
        {
            return "\u4f18\u79c0";
        }
        if ("good".equals(name))
        {
            return "\u826f\u597d";
        }
        if ("pass".equals(name))
        {
            return "\u5408\u683c";
        }
        if ("fail".equals(name))
        {
            return "\u4e0d\u5408\u683c";
        }
        return name;
    }
}
