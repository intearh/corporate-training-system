<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="关联的课程ID" prop="courseId">
        <el-input
          v-model="queryParams.courseId"
          placeholder="请输入关联的课程ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="培训任务名称" prop="taskName">
        <el-input
          v-model="queryParams.taskName"
          placeholder="请输入培训任务名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="培训地点" prop="location">
        <el-input
          v-model="queryParams.location"
          placeholder="请输入培训地点"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="培训开始时间" prop="startTime">
        <el-date-picker clearable
          v-model="queryParams.startTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择培训开始时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="培训结束时间" prop="endTime">
        <el-date-picker clearable
          v-model="queryParams.endTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择培训结束时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="报名截止时间" prop="deadline">
        <el-date-picker clearable
          v-model="queryParams.deadline"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择报名截止时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="最大参与人数" prop="maxParticipants">
        <el-input
          v-model="queryParams.maxParticipants"
          placeholder="请输入最大参与人数"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="当前报名人数" prop="currentParticipants">
        <el-input
          v-model="queryParams.currentParticipants"
          placeholder="请输入当前报名人数"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:task:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:task:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:task:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:task:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="taskList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="任务ID" align="center" prop="taskId" />
      <el-table-column label="关联的课程ID" align="center" prop="courseId" />
      <el-table-column label="培训任务名称" align="center" prop="taskName" />
      <el-table-column label="培训地点" align="center" prop="location" />
      <el-table-column label="培训开始时间" align="center" prop="startTime" width="180">
        <template #default="scope">
          <span>{{ formatDate(scope.row.startTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="培训结束时间" align="center" prop="endTime" width="180">
        <template #default="scope">
          <span>{{ formatDate(scope.row.endTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="报名截止时间" align="center" prop="deadline" width="180">
        <template #default="scope">
          <span>{{ formatDate(scope.row.deadline) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="最大参与人数" align="center" prop="maxParticipants" />
      <el-table-column label="当前报名人数" align="center" prop="currentParticipants" />
      <el-table-column label="任务状态" align="center" prop="status" />
      <el-table-column label="讲师姓名" align="center" prop="instructorName" />
      <el-table-column label="注意事项" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button
            size="mini"
            type="text"
            icon="Edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:task:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:task:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改培训任务安排对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="form" :model="formData" :rules="rules" label-width="80px">
        <el-form-item label="关联的课程ID" prop="courseId">
          <el-input v-model="formData.courseId" placeholder="请输入关联的课程ID" />
        </el-form-item>
        <el-form-item label="培训任务名称" prop="taskName">
          <el-input v-model="formData.taskName" placeholder="请输入培训任务名称" />
        </el-form-item>
        <el-form-item label="培训地点" prop="location">
          <el-input v-model="formData.location" placeholder="请输入培训地点" />
        </el-form-item>
        <el-form-item label="培训开始时间" prop="startTime">
          <el-date-picker clearable
            v-model="formData.startTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择培训开始时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="培训结束时间" prop="endTime">
          <el-date-picker clearable
            v-model="formData.endTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择培训结束时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="报名截止时间" prop="deadline">
          <el-date-picker clearable
            v-model="formData.deadline"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择报名截止时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="最大参与人数" prop="maxParticipants">
          <el-input v-model="formData.maxParticipants" placeholder="请输入最大参与人数" />
        </el-form-item>
        <el-form-item label="当前报名人数" prop="currentParticipants">
          <el-input v-model="formData.currentParticipants" placeholder="请输入当前报名人数" />
        </el-form-item>
        <!-- 讲师姓名 -->
        <el-form-item label="讲师姓名" prop="instructorName">
          <el-input v-model="formData.instructorName" placeholder="请输入讲师姓名" />
        </el-form-item>
        <el-form-item label="注意事项" prop="remark">
          <div class="task-description-container">
            <AiMagicWriter
              :default-prompt="`请帮我写一段针对本次培训任务的动员宣导文案，语气要鼓舞人心，强调学习对员工职业发展的价值。`"
              title="任务动员文案生成"
              @success="handleAiGenerated('remark', $event)"
            />
            <el-input v-model="formData.remark" type="textarea" placeholder="请输入内容" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Task">
import { ref, reactive, getCurrentInstance } from "vue";
import { listTask, getTask, delTask, addTask, updateTask } from "@/api/system/task";
import AiMagicWriter from '@/components/AiMagicWriter/index.vue';

const { proxy } = getCurrentInstance();

// 表单引用
const queryForm = ref();
const form = ref();

// 遮罩层
const loading = ref(true);
// 选中数组
const ids = ref([]);
// 非单个禁用
const single = ref(true);
// 非多个禁用
const multiple = ref(true);
// 显示搜索条件
const showSearch = ref(true);
// 总条数
const total = ref(0);
// 培训任务安排表格数据
const taskList = ref([]);
// 弹出层标题
const title = ref("");
// 是否显示弹出层
const open = ref(false);

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  courseId: null,
  taskName: null,
  location: null,
  startTime: null,
  endTime: null,
  deadline: null,
  maxParticipants: null,
  currentParticipants: null,
  status: null,
});

// 表单初始值
const formInitial = {
  taskId: null,
  courseId: null,
  taskName: null,
  location: null,
  startTime: null,
  endTime: null,
  deadline: null,
  maxParticipants: null,
  currentParticipants: null,
  status: null,
  instructorName: null,
  createBy: null,
  createTime: null,
  updateBy: null,
  updateTime: null,
  remark: null
};

// 表单参数
const formData = reactive({ ...formInitial });

// 表单校验
const rules = reactive({
  courseId: [
    { required: true, message: "关联的课程ID不能为空", trigger: "blur" }
  ],
  taskName: [
    { required: true, message: "培训任务名称不能为空", trigger: "blur" }
  ],
  startTime: [
    { required: true, message: "培训开始时间不能为空", trigger: "blur" }
  ],
  endTime: [
    { required: true, message: "培训结束时间不能为空", trigger: "blur" }
  ],
  deadline: [
    { required: true, message: "报名截止时间不能为空", trigger: "blur" }
  ],
});

/** 查询培训任务安排列表 */
function getList() {
  loading.value = true;
  listTask(queryParams).then(response => {
    taskList.value = response.rows;
    total.value = response.total;
  }).finally(() => {
    loading.value = false;
  });
}

// 日期格式化，避免模板直接调用全局方法导致渲染中断
function formatDate(value) {
  if (!value) {
    return "";
  }
  return typeof proxy.parseTime === "function" ? proxy.parseTime(value, "{y}-{m}-{d}") : value;
}

// 取消按钮
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
  Object.assign(formData, formInitial);
  if (form.value) {
    form.value.clearValidate();
  }
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  if (queryForm.value) {
    queryForm.value.resetFields();
  }
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.taskId);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加培训任务安排";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const taskId = row.taskId || ids.value;
  getTask(taskId).then(response => {
    Object.assign(formData, response.data);
    open.value = true;
    title.value = "修改培训任务安排";
  });
}

/** 提交按钮 */
function submitForm() {
  form.value.validate(valid => {
    if (valid) {
      if (formData.taskId != null) {
        updateTask(formData).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addTask(formData).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const taskIds = row.taskId || ids.value;
  proxy.$modal.confirm('是否确认删除培训任务安排编号为"' + taskIds + '"的数据项？').then(() => {
    return delTask(taskIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('system/task/export', {
    ...queryParams
  }, `task_${new Date().getTime()}.xlsx`);
}

/** AI生成文本回调处理 */
function handleAiGenerated(field, text) {
  formData[field] = text;
}

getList();
</script>

<style scoped>
.task-description-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
</style>