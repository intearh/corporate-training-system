<template>
  <div class="right-toolbar" :style="style">
    <div class="toolbar-actions">
      <el-tooltip v-if="search" effect="dark" :content="showSearch ? '收起筛选' : '展开筛选'" placement="top">
        <el-button circle icon="Search" @click="toggleSearch" />
      </el-tooltip>

      <el-tooltip effect="dark" content="刷新列表" placement="top">
        <el-button circle icon="Refresh" @click="refresh" />
      </el-tooltip>

      <el-tooltip v-if="columns" effect="dark" content="列配置" placement="top">
        <el-button v-if="showColumnsType === 'transfer'" circle icon="Menu" @click="showColumn" />
        <el-dropdown v-else trigger="click" :hide-on-click="false">
          <el-button circle icon="Menu" />
          <template #dropdown>
            <el-dropdown-menu>
              <template v-for="item in columns" :key="item.key">
                <el-dropdown-item>
                  <el-checkbox
                    :checked="item.visible"
                    :label="item.label"
                    @change="checkboxChange($event, item.label)"
                  />
                </el-dropdown-item>
              </template>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-tooltip>
    </div>

    <el-dialog v-model="open" :title="title" append-to-body>
      <el-transfer
        v-model="value"
        :titles="['显示列', '隐藏列']"
        :data="columns"
        @change="dataChange"
      />
    </el-dialog>
  </div>
</template>

<script setup>
const props = defineProps({
  // 是否显示筛选区域
  showSearch: {
    type: Boolean,
    default: true
  },
  // 列配置数据
  columns: {
    type: Array
  },
  // 是否显示搜索按钮
  search: {
    type: Boolean,
    default: true
  },
  // 列配置模式：transfer 或 checkbox
  showColumnsType: {
    type: String,
    default: "checkbox"
  },
  // 右侧外边距
  gutter: {
    type: Number,
    default: 10
  }
});

const emits = defineEmits(["update:showSearch", "queryTable"]);

const value = ref([]);
const title = ref("显示与隐藏列");
const open = ref(false);

const style = computed(() => {
  const result = {};
  if (props.gutter) {
    result.marginRight = `${props.gutter / 2}px`;
  }
  return result;
});

function toggleSearch() {
  emits("update:showSearch", !props.showSearch);
}

function refresh() {
  emits("queryTable");
}

// 穿梭框模式下，根据移动结果统一维护列显隐状态。
function dataChange(data) {
  for (let index in props.columns) {
    const key = props.columns[index].key;
    props.columns[index].visible = !data.includes(key);
  }
}

function showColumn() {
  open.value = true;
}

if (props.showColumnsType === "transfer" && props.columns) {
  for (let index in props.columns) {
    if (props.columns[index].visible === false) {
      value.value.push(parseInt(index));
    }
  }
}

function checkboxChange(event, label) {
  const target = props.columns.filter((item) => item.label === label)[0];
  if (target) {
    target.visible = event;
  }
}
</script>

<style lang="scss" scoped>
.right-toolbar {
  display: inline-flex;
  align-items: center;
}

.toolbar-actions {
  display: inline-flex;
  align-items: center;
  gap: 10px;

  :deep(.el-button.is-circle) {
    width: 36px;
    height: 36px;
    border-radius: 14px;
    border-color: rgba(148, 163, 184, 0.16);
    background: rgba(255, 255, 255, 0.88);
    color: #52637f;
    box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06);
  }

  :deep(.el-button.is-circle:hover) {
    color: #0f62fe;
    border-color: rgba(15, 98, 254, 0.22);
    background: #f3f8ff;
  }
}

:deep(.el-transfer__button) {
  display: block;
  margin-left: 0;
  border-radius: 14px;
}

:deep(.el-transfer__button:first-child) {
  margin-bottom: 10px;
}

:deep(.el-dropdown-menu__item) {
  line-height: 32px;
  padding: 0 16px;
}
</style>
