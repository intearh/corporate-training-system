package com.corporate.training.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.corporate.training.common.core.controller.BaseController;
import com.corporate.training.common.core.domain.AjaxResult;
import com.corporate.training.system.service.IStatisticsService;

@RestController
@RequestMapping("/statistics/dashboard")
public class StatisticsController extends BaseController
{
    @Autowired
    private IStatisticsService statisticsService;

    @GetMapping("/cards")
    public AjaxResult getDashboardCards()
    {
        return success(statisticsService.getDashboardCards());
    }

    @GetMapping("/charts")
    public AjaxResult getDashboardCharts()
    {
        return success(statisticsService.getDashboardCharts());
    }
}
