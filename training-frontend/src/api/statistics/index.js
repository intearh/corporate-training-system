import request from "@/utils/request";

// 获取统计看板顶部卡片数据
export function getDashboardCards() {
  return request({
    url: "/statistics/dashboard/cards",
    method: "get"
  });
}

// 获取统计看板图表数据
export function getDashboardCharts() {
  return request({
    url: "/statistics/dashboard/charts",
    method: "get"
  });
}
