<template>
  <div class="app-container home">
    <section class="home-hero">
      <div class="hero-copy">
        <span class="hero-kicker">企业学习中台</span>
        <h2>企业管理培训系统</h2>
        <p>
          聚焦培训课程、任务执行、学习反馈与运营复盘，为企业打造更清晰、更现代的数字化培训工作台。
        </p>

        <div class="hero-actions">
          <el-tag effect="dark" class="version-tag">当前版本 v{{ version }}</el-tag>
          <span class="hero-hint">已完成入口页、后台框架与核心模块的视觉升级</span>
        </div>
      </div>

      <div class="hero-panel">
        <article class="hero-metric">
          <span>课程管理</span>
          <strong>统一维护企业课程资源</strong>
        </article>
        <article class="hero-metric">
          <span>任务安排</span>
          <strong>支持报名、签到与培训执行追踪</strong>
        </article>
        <article class="hero-metric">
          <span>统计看板</span>
          <strong>快速查看培训执行与学习成效</strong>
        </article>
      </div>
    </section>

    <section class="overview-grid">
      <article class="overview-card">
        <h3>系统定位</h3>
        <p>
          用于企业内部培训管理、课程资源分发、学习任务安排、考核成绩录入与运营分析。
        </p>
      </article>

      <article class="overview-card">
        <h3>适用场景</h3>
        <p>
          适合新员工培训、企业文化宣贯、岗位技能提升、专题考试与培训签到等常见业务流程。
        </p>
      </article>

      <article class="overview-card">
        <h3>设计升级</h3>
        <p>
          当前前端已升级为更轻量的企业后台视觉，统一了登录、注册、导航、标签页与业务卡片层级。
        </p>
      </article>
    </section>

    <section class="capability-panel">
      <div class="section-head">
        <h3>核心能力</h3>
        <p>以下模块已经纳入同一套后台风格体系中。</p>
      </div>

      <div class="capability-grid">
        <article v-for="item in capabilities" :key="item.title" class="capability-card">
          <h4>{{ item.title }}</h4>
          <p>{{ item.description }}</p>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup name="Index">
const version = ref("3.8.9");

const capabilities = [
  {
    title: "课程资源",
    description: "统一维护课程基础信息，支持后续培训任务与员工报名的联动使用。"
  },
  {
    title: "培训任务",
    description: "围绕企业培训计划进行任务安排、执行跟踪与节点管理。"
  },
  {
    title: "培训记录",
    description: "覆盖报名、审核、签到、成绩录入与导出，形成完整数据闭环。"
  },
  {
    title: "组织人员",
    description: "对员工、角色、部门、岗位等基础组织信息进行统一维护。"
  },
  {
    title: "公告通知",
    description: "面向企业内部发布培训相关通知，辅助信息同步与执行提醒。"
  },
  {
    title: "系统监控",
    description: "查看在线状态、登录日志、任务日志和服务运行信息。"
  }
];
</script>

<style scoped lang="scss">
.home {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.home-hero,
.capability-panel,
.overview-card {
  border-radius: 28px;
  border: 1px solid rgba(148, 163, 184, 0.16);
  background: rgba(255, 255, 255, 0.84);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.08);
  backdrop-filter: blur(14px);
}

.home-hero {
  padding: 28px;
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(320px, 0.9fr);
  gap: 18px;
  background:
    radial-gradient(circle at 88% 15%, rgba(15, 98, 254, 0.18), transparent 28%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.96), rgba(243, 248, 255, 0.92));
}

.hero-kicker {
  display: inline-flex;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(15, 98, 254, 0.08);
  color: #0f62fe;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.hero-copy {
  h2 {
    margin: 14px 0 12px;
    font-size: 34px;
    color: #15233c;
  }

  p {
    max-width: 680px;
    margin: 0;
    font-size: 15px;
    line-height: 1.9;
    color: #5f708d;
  }
}

.hero-actions {
  margin-top: 22px;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.version-tag {
  border-radius: 999px;
  background: linear-gradient(135deg, #0f62fe, #2d79ff);
  border: none;
}

.hero-hint {
  color: #6b7d99;
  font-size: 14px;
}

.hero-panel {
  display: grid;
  gap: 14px;
}

.hero-metric {
  padding: 18px 20px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(148, 163, 184, 0.14);

  span {
    display: block;
    color: #5f708d;
    font-size: 13px;
    margin-bottom: 10px;
  }

  strong {
    color: #15233c;
    font-size: 18px;
    line-height: 1.6;
  }
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.overview-card {
  padding: 22px;

  h3 {
    margin: 0 0 10px;
    font-size: 20px;
    color: #15233c;
  }

  p {
    margin: 0;
    color: #5f708d;
    line-height: 1.8;
  }
}

.capability-panel {
  padding: 24px;
}

.section-head {
  margin-bottom: 18px;

  h3 {
    margin: 0 0 6px;
    font-size: 22px;
    color: #15233c;
  }

  p {
    margin: 0;
    color: #6b7d99;
  }
}

.capability-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.capability-card {
  padding: 20px;
  border-radius: 22px;
  background: #f8fbff;
  border: 1px solid rgba(148, 163, 184, 0.14);

  h4 {
    margin: 0 0 10px;
    color: #15233c;
    font-size: 18px;
  }

  p {
    margin: 0;
    color: #5f708d;
    line-height: 1.8;
  }
}

@media (max-width: 1200px) {
  .home-hero,
  .overview-grid,
  .capability-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .home-hero,
  .capability-panel,
  .overview-card {
    padding: 18px;
    border-radius: 22px;
  }

  .hero-copy h2 {
    font-size: 28px;
  }
}
</style>
