<template>
  <div class="dashboard-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="8">
        <el-card shadow="hover" class="metric-card metric-card-primary">
          <div class="metric-label">总参训人次</div>
          <div class="metric-value">{{ totalParticipantsDisplay }}</div>
          <div v-if="totalParticipantsSubtitle" class="metric-subtitle">{{ totalParticipantsSubtitle }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="8">
        <el-card shadow="hover" class="metric-card metric-card-secondary">
          <div class="metric-label">总课程数</div>
          <div class="metric-value">{{ totalCourseCountDisplay }}</div>
          <div v-if="totalCourseSubtitle" class="metric-subtitle">{{ totalCourseSubtitle }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :lg="8">
        <el-card shadow="hover" class="metric-card metric-card-accent">
          <div class="metric-label">整体合格率</div>
          <div class="metric-value">{{ overallPassRateDisplay }}</div>
          <div v-if="overallPassRateSubtitle" class="metric-subtitle">{{ overallPassRateSubtitle }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="14">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>各部门参训人数</span>
              <span class="card-header-note">单位：人</span>
            </div>
          </template>
          <div ref="departmentChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>成绩分布</span>
            </div>
          </template>
          <div ref="scoreChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row>
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card trend-card">
          <template #header>
            <div class="card-header">
              <span>全年培训完成趋势</span>
              <span class="card-header-note">1-12 月</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-box trend-chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="StatisticsDashboard">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from "vue";
import * as echarts from "echarts";
import { getDashboardCards, getDashboardCharts } from "@/api/statistics";

const departmentChartRef = ref(null);
const scoreChartRef = ref(null);
const trendChartRef = ref(null);

const totalParticipants = ref(undefined);
const participantsMoMPercent = ref(undefined);
const totalCourseCount = ref(undefined);
const quarterNewCourseCount = ref(undefined);
const overallPassRate = ref(undefined);
const keyRolePassRate = ref(undefined);

let departmentChart = null;
let scoreChart = null;
let trendChart = null;

const departmentData = [];
const scoreData = [];

const trendMonths = ["1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"];
const trendValues = [];

const totalParticipantsDisplay = computed(() => formatNumber(totalParticipants.value));
const totalCourseCountDisplay = computed(() => formatNumber(totalCourseCount.value));
const overallPassRateDisplay = computed(() => formatPercent(overallPassRate.value));
const totalParticipantsSubtitle = computed(() => formatMoMSubtitle(participantsMoMPercent.value));
const totalCourseSubtitle = computed(() => {
  if (quarterNewCourseCount.value === undefined || quarterNewCourseCount.value === null || quarterNewCourseCount.value === "") {
    return "";
  }
  return `本季度新增 ${formatNumber(quarterNewCourseCount.value)} 门课程`;
});
const overallPassRateSubtitle = computed(() => {
  if (keyRolePassRate.value === undefined || keyRolePassRate.value === null || keyRolePassRate.value === "") {
    return "";
  }
  return `核心岗位合格率 ${formatPercent(keyRolePassRate.value)}`;
});

function getFirstValidValue(source, keys, fallback) {
  for (const key of keys) {
    const value = source?.[key];
    if (value !== undefined && value !== null && value !== "") {
      return value;
    }
  }
  return fallback;
}

function formatNumber(value) {
  const num = Number(value);
  if (Number.isNaN(num)) {
    return value ?? "--";
  }
  return num.toLocaleString("zh-CN");
}

function formatPercent(value) {
  if (value === undefined || value === null || value === "") {
    return "--";
  }
  const normalized = String(value).includes("%") ? String(value) : `${value}%`;
  return normalized;
}

function formatMoMSubtitle(value) {
  if (value === undefined || value === null || value === "") {
    return "";
  }
  const num = Number(value);
  if (Number.isNaN(num)) {
    return `较上月提升 ${value}`;
  }
  if (num === 0) {
    return "较上月持平";
  }
  const abs = Math.abs(num);
  const suffix = String(abs).includes("%") ? String(abs) : `${abs}%`;
  return num > 0 ? `较上月提升 ${suffix}` : `较上月下降 ${suffix}`;
}

async function loadDashboardCards() {
  try {
    const response = await getDashboardCards();
    const cardData = response?.data ?? response ?? {};

    totalParticipants.value = getFirstValidValue(
      cardData,
      ["totalParticipants", "participants", "participantCount", "totalParticipantCount"],
      totalParticipants.value
    );
    participantsMoMPercent.value = getFirstValidValue(
      cardData,
      ["participantsMoMPercent", "participantsMoM", "participantsChangePercent", "participantsChangeRate", "participantsGrowthRate"],
      participantsMoMPercent.value
    );
    totalCourseCount.value = getFirstValidValue(
      cardData,
      ["totalCourseCount", "totalCourses", "courseCount"],
      totalCourseCount.value
    );
    quarterNewCourseCount.value = getFirstValidValue(
      cardData,
      ["quarterNewCourseCount", "quarterNewCourses", "newCourseThisQuarter", "newCoursesThisQuarter", "courseQuarterIncrement"],
      quarterNewCourseCount.value
    );
    overallPassRate.value = getFirstValidValue(
      cardData,
      ["overallPassRate", "passRate", "qualifiedRate"],
      overallPassRate.value
    );
    keyRolePassRate.value = getFirstValidValue(
      cardData,
      ["keyRolePassRate", "coreRolePassRate", "keyPostPassRate", "corePostPassRate"],
      keyRolePassRate.value
    );
  } catch (error) {
    console.error("获取统计看板卡片数据失败:", error);
  }
}

function normalizeMonth(value) {
  if (value === undefined || value === null || value === "") {
    return null;
  }
  const matched = String(value).match(/\d+/);
  if (!matched) {
    return null;
  }
  const month = Number(matched[0]);
  return month >= 1 && month <= 12 ? month : null;
}

function getTrendItemValue(item) {
  return Number(
    item?.value ??
    item?.count ??
    item?.total ??
    item?.num ??
    0
  ) || 0;
}

function buildTrendSeriesData(trendData) {
  const monthMap = new Map();
  (Array.isArray(trendData) ? trendData : []).forEach(item => {
    const month = normalizeMonth(
      item?.month ??
      item?.name ??
      item?.label ??
      item?.xAxis
    );
    if (month !== null) {
      monthMap.set(month, getTrendItemValue(item));
    }
  });

  return Array.from({ length: 12 }, (_, index) => monthMap.get(index + 1) ?? 0);
}

function getFirstValidArray(source, keys, fallback) {
  for (const key of keys) {
    const value = source?.[key];
    if (Array.isArray(value)) {
      return value;
    }
  }
  return fallback;
}

async function loadDashboardCharts() {
  try {
    const response = await getDashboardCharts();
    const chartData = response?.data ?? response ?? {};
    const deptData = getFirstValidArray(chartData, ["deptData", "departmentData", "departments", "deptList"], []);
    const scoreChartData = getFirstValidArray(chartData, ["scoreData", "scoreChartData", "scores", "scoreList"], []);
    const trendData = getFirstValidArray(chartData, ["trendData", "trendChartData", "trend", "monthlyTrend"], []);

    if (departmentChart) {
      departmentChart.setOption({
        xAxis: {
          data: deptData.map(item => item.name)
        },
        series: [
          {
            data: deptData.map(item => item.value)
          }
        ]
      });
    }

    if (scoreChart) {
      scoreChart.setOption({
        series: [
          {
            data: scoreChartData
          }
        ]
      });
    }

    if (trendChart) {
      trendChart.setOption({
        series: [
          {
            data: buildTrendSeriesData(trendData)
          }
        ]
      });
    }
  } catch (error) {
    console.error("获取统计看板图表数据失败:", error);
  }
}

function initDepartmentChart() {
  if (!departmentChartRef.value) {
    return;
  }
  departmentChart = echarts.init(departmentChartRef.value);
  departmentChart.setOption({
    tooltip: {
      trigger: "axis",
      formatter(params) {
        const item = Array.isArray(params) ? params[0] : params;
        return `${item.name}<br/>${item.seriesName}：${item.value} 人`;
      },
      axisPointer: {
        type: "shadow"
      }
    },
    grid: {
      left: "4%",
      right: "4%",
      bottom: "4%",
      top: "8%",
      containLabel: true
    },
    xAxis: {
      type: "category",
      data: departmentData.map(item => item.name),
      axisTick: {
        show: false
      },
      axisLine: {
        lineStyle: {
          color: "#d7e3f7"
        }
      },
      axisLabel: {
        color: "#5f6b7a"
      }
    },
    yAxis: {
      type: "value",
      axisLabel: {
        formatter: "{value}",
        color: "#5f6b7a"
      },
      splitLine: {
        lineStyle: {
          color: "rgba(30, 84, 168, 0.08)"
        }
      }
    },
    series: [
      {
        name: "参训人数",
        type: "bar",
        barWidth: 28,
        data: departmentData.map(item => item.value),
        itemStyle: {
          borderRadius: [10, 10, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "#51a7ff" },
            { offset: 1, color: "#1f6dff" }
          ])
        }
      }
    ]
  });
}

function initScoreChart() {
  if (!scoreChartRef.value) {
    return;
  }
  scoreChart = echarts.init(scoreChartRef.value);
  scoreChart.setOption({
    tooltip: {
      trigger: "item",
      formatter: "{b}: {c} 人 ({d}%)"
    },
    legend: {
      bottom: 0,
      itemWidth: 10,
      itemHeight: 10,
      textStyle: {
        color: "#5f6b7a"
      }
    },
    series: [
      {
        name: "成绩分布",
        type: "pie",
        radius: [28, 110],
        center: ["50%", "46%"],
        roseType: "area",
        itemStyle: {
          borderRadius: 8
        },
        label: {
          color: "#405066"
        },
        labelLine: {
          lineStyle: {
            color: "#9eb2c8"
          }
        },
        data: scoreData
      }
    ]
  });
}

function initTrendChart() {
  if (!trendChartRef.value) {
    return;
  }
  trendChart = echarts.init(trendChartRef.value);
  trendChart.setOption({
    tooltip: {
      trigger: "axis"
    },
    grid: {
      left: "3%",
      right: "3%",
      bottom: "6%",
      top: "10%",
      containLabel: true
    },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: trendMonths,
      axisLine: {
        lineStyle: {
          color: "#d7e3f7"
        }
      },
      axisLabel: {
        color: "#5f6b7a"
      }
    },
    yAxis: {
      type: "value",
      axisLabel: {
        color: "#5f6b7a"
      },
      splitLine: {
        lineStyle: {
          color: "rgba(30, 84, 168, 0.08)"
        }
      }
    },
    series: [
      {
        name: "完成人数",
        type: "line",
        smooth: true,
        symbol: "circle",
        symbolSize: 8,
        data: trendValues,
        lineStyle: {
          width: 3,
          color: "#2d7cff"
        },
        itemStyle: {
          color: "#2d7cff",
          borderColor: "#ffffff",
          borderWidth: 2
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(45, 124, 255, 0.35)" },
            { offset: 1, color: "rgba(45, 124, 255, 0.03)" }
          ])
        }
      }
    ]
  });
}

function resizeCharts() {
  departmentChart?.resize();
  scoreChart?.resize();
  trendChart?.resize();
}

function disposeCharts() {
  departmentChart?.dispose();
  scoreChart?.dispose();
  trendChart?.dispose();
  departmentChart = null;
  scoreChart = null;
  trendChart = null;
}

onMounted(async () => {
  loadDashboardCards();
  await nextTick();
  initDepartmentChart();
  initScoreChart();
  initTrendChart();
  loadDashboardCharts();
  window.addEventListener("resize", resizeCharts);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", resizeCharts);
  disposeCharts();
});
</script>

<style scoped lang="scss">
.dashboard-page {
  min-height: 100%;
  padding: 20px;
  background:
    radial-gradient(circle at top right, rgba(76, 142, 255, 0.16), transparent 24%),
    linear-gradient(180deg, #f6faff 0%, #eef4fb 100%);
}

.stats-row,
.chart-row {
  margin-bottom: 20px;
}

.metric-card,
.chart-card {
  border: none;
  border-radius: 20px;
  overflow: hidden;
}

.metric-card {
  position: relative;
  padding: 6px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 10px 30px rgba(31, 74, 143, 0.08);
}

.metric-card::before {
  position: absolute;
  inset: 0;
  content: "";
  opacity: 0.95;
}

.metric-card :deep(.el-card__body) {
  position: relative;
  z-index: 1;
  padding: 26px 28px;
}

.metric-card-primary::before {
  background: linear-gradient(135deg, rgba(47, 123, 255, 0.16), rgba(47, 123, 255, 0.04));
}

.metric-card-secondary::before {
  background: linear-gradient(135deg, rgba(18, 201, 212, 0.16), rgba(18, 201, 212, 0.04));
}

.metric-card-accent::before {
  background: linear-gradient(135deg, rgba(17, 179, 120, 0.16), rgba(17, 179, 120, 0.04));
}

.metric-label {
  margin-bottom: 14px;
  font-size: 15px;
  font-weight: 600;
  color: #5b6b7f;
}

.metric-value {
  margin-bottom: 10px;
  font-size: 34px;
  font-weight: 700;
  line-height: 1;
  color: #17324d;
  letter-spacing: 1px;
}

.metric-subtitle {
  font-size: 13px;
  color: #7e8da2;
}

.chart-card {
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 12px 32px rgba(22, 54, 99, 0.08);
}

.chart-card :deep(.el-card__header) {
  padding: 18px 22px 0;
  border-bottom: none;
}

.chart-card :deep(.el-card__body) {
  padding: 12px 18px 18px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 18px;
  font-weight: 700;
  color: #18324e;
}

.card-header-note {
  font-size: 13px;
  font-weight: 500;
  color: #7e8da2;
}

.chart-box {
  width: 100%;
  height: 300px;
}

.trend-chart {
  height: 340px;
}

@media (max-width: 991px) {
  .dashboard-page {
    padding: 16px;
  }

  .metric-value {
    font-size: 30px;
  }

  .chart-box {
    height: 280px;
  }

  .trend-chart {
    height: 320px;
  }
}
</style>
