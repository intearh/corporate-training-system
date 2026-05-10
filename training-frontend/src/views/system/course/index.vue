<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="课程名称" prop="courseName">
        <el-input
          v-model="queryParams.courseName"
          placeholder="请输入课程名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="课程分类" prop="category">
        <el-input
          v-model="queryParams.category"
          placeholder="请输入课程分类"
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
          v-hasPermi="['system:course:add']"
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
          v-hasPermi="['system:course:edit']"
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
          v-hasPermi="['system:course:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:course:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="courseList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="课程ID" align="center" prop="courseId" />
      <el-table-column label="课程名称" align="center" prop="courseName" />
      <el-table-column label="课程分类" align="center" prop="category" />
      <el-table-column label="封面图URL" align="center" prop="coverImg" />
      <el-table-column label="课程详情内容" align="center" prop="content" />
      <el-table-column label="状态" align="center" prop="status" />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:course:edit']"
          >修改</el-button>
          <el-button
            link
            type="primary"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:course:remove']"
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

    <!-- 添加或修改课程资源对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="form" :model="formData" :rules="rules" label-width="80px">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="formData.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程分类" prop="category">
          <el-input v-model="formData.category" placeholder="请输入课程分类" />
        </el-form-item>
        <el-form-item label="封面图URL" prop="coverImg">
          <el-input v-model="formData.coverImg" placeholder="请输入封面图URL" />
        </el-form-item>
        <el-form-item label="课程详情内容">
          <AiMagicWriter
            :default-prompt="`请帮我生成一门名为 ${formData.courseName || '课程名称'} 的企业培训课程大纲，包括课程背景、适用人群、以及三到四个章节的具体内容。`"
            title="课程大纲生成"
            @success="handleAiGenerated('content', $event)"
          />
          <editor v-model="formData.content" :min-height="192"/>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" placeholder="请输入内容" />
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

<script setup name="Course">
import { ref, reactive, getCurrentInstance } from "vue";
import { listCourse, getCourse, delCourse, addCourse, updateCourse } from "@/api/system/course";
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
// 课程资源表格数据
const courseList = ref([]);
// 弹出层标题
const title = ref("");
// 是否显示弹出层
const open = ref(false);

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  courseName: null,
  category: null,
  coverImg: null,
  content: null,
  status: null,
});

// 表单初始值
const formInitial = {
  courseId: null,
  courseName: null,
  category: null,
  coverImg: null,
  content: null,
  status: null,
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
  courseName: [
    { required: true, message: "课程名称不能为空", trigger: "blur" }
  ],
});

/** 查询课程资源列表 */
function getList() {
  loading.value = true;
  listCourse(queryParams).then(response => {
    courseList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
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
  ids.value = selection.map(item => item.courseId);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加课程资源";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const courseId = row.courseId || ids.value;
  getCourse(courseId).then(response => {
    Object.assign(formData, response.data);
    open.value = true;
    title.value = "修改课程资源";
  });
}

/** 提交按钮 */
function submitForm() {
  form.value.validate(valid => {
    if (valid) {
      if (formData.courseId != null) {
        updateCourse(formData).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addCourse(formData).then(response => {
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
  const courseIds = row.courseId || ids.value;
  proxy.$modal.confirm('是否确认删除课程资源编号为"' + courseIds + '"的数据项？').then(() => {
    return delCourse(courseIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('system/course/export', {
    ...queryParams
  }, `course_${new Date().getTime()}.xlsx`);
}

/** AI生成文本回调处理 */
function handleAiGenerated(field, text) {
  formData[field] = text;
}

getList();
</script>