package com.corporate.training.system.service;

import java.util.Map;

public interface IStatisticsService
{
    Map<String, Object> getDashboardCards();

    Map<String, Object> getDashboardCharts();
}
