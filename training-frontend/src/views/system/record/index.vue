<template>
  <div class="record-page">
    <section class="hero-card">
      <div class="hero-copy">
        <span class="hero-kicker">TRAINING OPERATIONS</span>
        <h2>培训报名与成绩记录</h2>
        <p>
          统一查看培训报名、审核、签到与考核成绩，让培训执行状态更透明，便于业务部门和管理人员快速追踪。
        </p>
      </div>

      <div class="hero-stats">
        <article v-for="item in summaryCards" :key="item.label" class="stat-card">
          <span class="stat-label">{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
          <small>{{ item.description }}</small>
        </article>
      </div>
    </section>

    <section class="filter-card">
      <div class="section-header">
        <div>
          <h3>条件筛选</h3>
          <p>按课程、员工、审核状态和成绩快速定位培训记录。</p>
        </div>
      </div>

      <el-form
        ref="queryRef"
        :model="queryParams"
        :inline="true"
        class="filter-form"
        label-width="88px"
        v-show="showSearch"
      >
        <el-form-item label="课程名称" prop="courseName">
          <el-input
            v-model="queryParams.courseName"
            placeholder="请输入课程名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>

        <el-form-item label="员工姓名" prop="nickName">
          <el-input
            v-model="queryParams.nickName"
            placeholder="请输入员工姓名"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>

        <el-form-item label="考核成绩" prop="score">
          <el-input
            v-model="queryParams.score"
            placeholder="请输入考核成绩"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>

        <el-form-item label="审核状态" prop="regStatus">
          <el-select v-model="queryParams.regStatus" placeholder="请选择审核状态" clearable style="width: 220px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
          </el-select>
        </el-form-item>

        <el-form-item class="filter-actions">
          <el-button type="primary" icon="Search" @click="handleQuery">查询记录</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置筛选</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="table-card">
      <div class="section-header toolbar-header">
        <div>
          <h3>记录列表</h3>
          <p>可直接完成新增、审核、修改和导出操作。</p>
        </div>

        <div class="toolbar-actions">
          <el-button
            class="pill-btn pill-btn--primary"
            icon="Plus"
            @click="handleAdd"
            v-hasPermi="['system:record:add']"
          >
            新增
          </el-button>
          <el-button
            class="pill-btn pill-btn--success"
            icon="Edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['system:record:edit']"
          >
            修改
          </el-button>
          <el-button
            class="pill-btn pill-btn--danger"
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['system:record:remove']"
          >
            删除
          </el-button>
          <el-button
            class="pill-btn pill-btn--export"
            icon="Download"
            @click="handleExport"
          >
            导出
          </el-button>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="recordList"
        class="record-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />

        <!-- 用分页动态序号替代数据库主键序号，避免删除记录后出现序号断层 -->
        <el-table-column label="序号" type="index" width="80" align="center">
          <template #default="scope">
            <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>

        <el-table-column label="课程名称" align="center" prop="courseName" min-width="220" show-overflow-tooltip />
        <el-table-column label="员工姓名" align="center" prop="nickName" min-width="120" />

        <!-- 审核状态与签到状态分开渲染，避免旧字段混用造成页面语义不清晰 -->
        <el-table-column label="审核状态" align="center" prop="regStatus" min-width="120">
          <template #default="scope">
            <el-tag v-if="isRegApproved(scope.row)" class="status-tag success-tag" effect="light">已通过</el-tag>
            <el-tag v-else-if="getRegStatusValue(scope.row) === 3" class="status-tag info-tag" effect="light">已取消</el-tag>
            <el-tag v-else class="status-tag warning-tag" effect="light">待审核</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="签到状态" align="center" prop="signStatus" min-width="120">
          <template #default="scope">
            <el-tag v-if="Number(scope.row.signStatus) === 1" class="status-tag success-tag" effect="light">已签到</el-tag>
            <el-tag v-else class="status-tag info-tag" effect="light">未签到</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="考核成绩" align="center" prop="score" min-width="120">
          <template #default="scope">
            <span class="score-cell">{{ formatScore(scope.row.score) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="250">
          <template #default="scope">
            <el-button
              v-if="getRegStatusValue(scope.row) == 0"
              link
              type="primary"
              icon="Check"
              @click="handleAudit(scope.row)"
              v-hasPermi="['system:record:edit']"
            >
              审核通过
            </el-button>

            <el-button
              v-if="getRegStatusValue(scope.row) !== '3'"
              link
              type="primary"
              icon="Edit"
              @click="handleUpdate(scope.row)"
              v-hasPermi="['system:record:edit']"
            >
              修改
            </el-button>

            <el-button
              link
              type="primary"
              icon="Delete"
              @click="handleDelete(scope.row)"
              v-hasPermi="['system:record:remove']"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </section>

    <el-dialog v-model="open" :title="title" width="540px" append-to-body>
      <el-form ref="recordRef" :model="form" :rules="rules" label-width="96px" class="dialog-form">
        <el-form-item label="选择课程" prop="taskId">
          <el-select v-model="form.taskId" placeholder="请选择课程" filterable clearable style="width: 100%">
            <el-option
              v-for="item in taskOptions"
              :key="item.taskId"
              :label="item.courseName"
              :value="item.taskId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择员工" prop="userId">
          <el-select
            v-model="form.userId"
            placeholder="支持拼音或汉字检索员工"
            filterable
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="item in userOptions"
              :key="item.userId"
              :label="item.nickName"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="考核成绩" prop="score">
          <!-- 只有已签到的记录才允许录入或修改成绩，避免业务流程错位 -->
          <el-input
            v-model="form.score"
            placeholder="请输入考核成绩"
            :disabled="Number(form.signStatus) !== 1"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确认保存</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="SystemRecord">
import { computed, getCurrentInstance, reactive, ref, toRefs } from "vue";
import { addRecord, auditRecord, delRecord, getRecord, listRecord, updateRecord } from "@/api/system/record";
import { listUser } from "@/api/system/user";
import { listTask } from "@/api/system/task";

const { proxy } = getCurrentInstance();

const queryRef = ref();
const recordRef = ref();
const recordList = ref([]);
const taskOptions = ref([]);
const userOptions = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const originalScore = ref(undefined);

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    courseName: undefined,
    nickName: undefined,
    regStatus: undefined,
    score: undefined
  },
  rules: {
    taskId: [{ required: true, message: "请选择课程", trigger: "change" }],
    userId: [{ required: true, message: "请选择员工", trigger: "change" }]
  }
});

const { queryParams, form, rules } = toRefs(data);

// 统计卡片使用当前列表数据做摘要展示，帮助用户快速感知培训执行状态。
const summaryCards = computed(() => {
  const approvedCount = recordList.value.filter((item) => isRegApproved(item)).length;
  const signedCount = recordList.value.filter((item) => Number(item.signStatus) === 1).length;
  const validScores = recordList.value
    .map((item) => Number(item.score))
    .filter((score) => !Number.isNaN(score));

  const averageScore = validScores.length
    ? (validScores.reduce((sum, score) => sum + score, 0) / validScores.length).toFixed(1)
    : "--";

  return [
    {
      label: "当前记录",
      value: `${total.value}`,
      description: "当前筛选条件下的记录总数"
    },
    {
      label: "审核通过",
      value: `${approvedCount}`,
      description: "当前页已通过审核的报名记录"
    },
    {
      label: "已签到",
      value: `${signedCount}`,
      description: "当前页完成签到的员工数量"
    },
    {
      label: "平均成绩",
      value: averageScore === "--" ? averageScore : `${averageScore} 分`,
      description: "当前页可用成绩的平均值"
    }
  ];
});

function getList() {
  loading.value = true;
  listRecord(queryParams.value).then((response) => {
    recordList.value = response.rows;
    total.value = response.total;
  }).finally(() => {
    loading.value = false;
  });
}

function cancel() {
  open.value = false;
  reset();
}

// 重置弹窗表单，避免旧数据残留到新建或编辑流程中。
function reset() {
  form.value = {
    recordId: null,
    taskId: null,
    userId: null,
    signStatus: null,
    score: null,
    createTime: null
  };
  originalScore.value = undefined;
  proxy.resetForm("recordRef");
}

// 兼容旧接口字段命名差异，将审核状态统一收敛到一个判断入口。
function getRegStatusValue(row) {
  const raw =
    row?.regStatus ??
    row?.status ??
    row?.reg_status ??
    row?.regstatus ??
    row?.registrationStatus ??
    row?.registration_status ??
    row?.auditStatus ??
    row?.audit_status;

  if (raw === undefined || raw === null || raw === "") {
    return undefined;
  }

  const numericValue = Number(raw);
  if (!Number.isNaN(numericValue)) {
    return numericValue;
  }

  const textValue = String(raw);
  if (textValue.includes("已通过") || textValue.includes("通过")) {
    return 1;
  }

  return undefined;
}

function isRegApproved(row) {
  const status = getRegStatusValue(row);
  return status === 1;
}

function formatScore(score) {
  return score === null || score === undefined || score === "" ? "--" : score;
}

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

function resetQuery() {
  if (queryRef.value) {
    queryRef.value.resetFields();
  }
  handleQuery();
}

function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.recordId);
  single.value = selection.length !== 1;
  multiple.value = selection.length === 0;
}

function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加培训报名与成绩记录";
}

function handleUpdate(row) {
  reset();
  const recordId = row?.recordId || ids.value[0];
  if (!recordId) {
    return;
  }

  getRecord(recordId).then((response) => {
    form.value = response.data;
    originalScore.value = response.data?.score;
    open.value = true;
    title.value = "修改培训报名与成绩记录";
  });
}

// 二次确认后执行审核通过，避免误操作直接改动业务状态。
function handleAudit(row) {
  if (isRegApproved(row)) {
    return;
  }

  proxy.$modal.confirm("确认通过该员工的培训报名审核吗？").then(() => {
    return auditRecord({ recordId: row.recordId, regStatus: 2, status: 2 });
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("审核通过操作成功");
  }).catch(() => {});
}

function submitForm() {
  recordRef.value.validate((valid) => {
    if (!valid) {
      return;
    }

    const signed = Number(form.value.signStatus) === 1;
    const scoreChanged = String(form.value.score ?? "") !== String(originalScore.value ?? "");

    if (!signed && form.value.score !== null && form.value.score !== undefined && scoreChanged) {
      proxy.$modal.msgError("未签到，不能录入或修改考核成绩");
      return;
    }

    const request = form.value.recordId != null ? updateRecord(form.value) : addRecord(form.value);
    const successText = form.value.recordId != null ? "修改成功" : "新增成功";

    request.then(() => {
      proxy.$modal.msgSuccess(successText);
      open.value = false;
      getList();
    });
  });
}

function handleDelete(row) {
  const recordIds = row?.recordId || ids.value;
  proxy.$modal.confirm(`是否确认删除培训报名与成绩记录编号为"${recordIds}"的数据项？`).then(() => {
    return delRecord(recordIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

function handleExport() {
  proxy.download("system/record/export", {
    ...queryParams.value
  }, `record_${new Date().getTime()}.xlsx`);
}

function getTaskOptions() {
  listTask().then((response) => {
    taskOptions.value = response.rows;
  });
}

function getUserOptions() {
  listUser().then((response) => {
    userOptions.value = response.rows;
  });
}

getList();
getTaskOptions();
getUserOptions();
</script>

<style lang="scss" scoped>
.record-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hero-card,
.filter-card,
.table-card {
  position: relative;
  border-radius: 28px;
  border: 1px solid rgba(148, 163, 184, 0.16);
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.08);
  backdrop-filter: blur(14px);
}

.hero-card {
  overflow: hidden;
  padding: 28px;
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(0, 1fr);
  gap: 20px;
  background:
    radial-gradient(circle at top right, rgba(15, 98, 254, 0.18), transparent 28%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(244, 248, 255, 0.92));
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
    font-size: 30px;
    color: #15233c;
  }

  p {
    max-width: 640px;
    margin: 0;
    font-size: 15px;
    line-height: 1.9;
    color: #5f708d;
  }
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  padding: 18px 18px 16px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(148, 163, 184, 0.14);

  strong {
    display: block;
    margin: 12px 0 8px;
    font-size: 30px;
    line-height: 1;
    color: #15233c;
  }

  small {
    display: block;
    color: #6b7d99;
    line-height: 1.6;
  }
}

.stat-label {
  color: #5f708d;
  font-size: 13px;
}

.filter-card,
.table-card {
  padding: 24px;
}

.section-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;

  h3 {
    margin: 0 0 6px;
    font-size: 20px;
    color: #15233c;
  }

  p {
    margin: 0;
    font-size: 14px;
    color: #6b7d99;
  }
}

.filter-form {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px 16px;

  :deep(.el-form-item) {
    margin-bottom: 0;
  }

  :deep(.el-form-item__label) {
    color: #4b5d79;
    font-weight: 600;
  }

  :deep(.el-form-item__content) {
    width: 100%;
  }
}

.filter-actions {
  :deep(.el-form-item__content) {
    display: flex;
    gap: 10px;
    justify-content: flex-end;
  }
}

.toolbar-header {
  margin-bottom: 22px;
}

.toolbar-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

/* 胶囊形工具栏按钮 */
.pill-btn {
  border-radius: 999px !important;
  padding: 8px 18px !important;
  font-weight: 600;
  font-size: 13.5px;
  border-width: 1.5px !important;
  transition: all 0.2s ease !important;
  background: #fff !important;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  &:active {
    transform: translateY(0);
  }

  :deep(.el-icon) {
    font-size: 14px;
  }
}

.pill-btn--primary {
  color: #3b82f6 !important;
  border-color: #93c5fd !important;

  &:hover {
    background: rgba(59, 130, 246, 0.06) !important;
    border-color: #3b82f6 !important;
  }

  &.is-disabled {
    color: #bfdbfe !important;
    border-color: #dbeafe !important;
    background: #fff !important;
  }
}

.pill-btn--success {
  color: #22c55e !important;
  border-color: #86efac !important;

  &:hover {
    background: rgba(34, 197, 94, 0.06) !important;
    border-color: #22c55e !important;
  }

  &.is-disabled {
    color: #bbf7d0 !important;
    border-color: #dcfce7 !important;
    background: #fff !important;
  }
}

.pill-btn--danger {
  color: #ef4444 !important;
  border-color: #fca5a5 !important;

  &:hover {
    background: rgba(239, 68, 68, 0.06) !important;
    border-color: #ef4444 !important;
  }

  &.is-disabled {
    color: #fecaca !important;
    border-color: #fee2e2 !important;
    background: #fff !important;
  }
}

.pill-btn--export {
  color: #f59e0b !important;
  border-color: #fcd34d !important;

  &:hover {
    background: rgba(245, 158, 11, 0.06) !important;
    border-color: #f59e0b !important;
  }
}

.record-table {
  :deep(.el-table__inner-wrapper::before) {
    display: none;
  }
}

.status-tag {
  min-width: 68px;
  border-radius: 999px;
  font-weight: 600;
}

.success-tag {
  color: #15803d;
  background: #eefbf2;
  border-color: #d3f2dc;
}

.warning-tag {
  color: #b45309;
  background: #fff7e6;
  border-color: #fde7bf;
}

.info-tag {
  color: #64748b;
  background: #f5f7fb;
  border-color: #e2e8f0;
}

.score-cell {
  font-weight: 600;
  color: #1e3a8a;
}

.dialog-form {
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }
}

@media (max-width: 1200px) {
  .hero-card {
    grid-template-columns: 1fr;
  }

  .filter-form {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .hero-card,
  .filter-card,
  .table-card {
    padding: 18px;
    border-radius: 22px;
  }

  .hero-copy h2 {
    font-size: 24px;
  }

  .hero-stats,
  .filter-form {
    grid-template-columns: 1fr;
  }

  .toolbar-actions {
    width: 100%;
  }

  .toolbar-actions :deep(.right-toolbar) {
    margin-left: auto;
  }
}
</style>
