<template>
  <div>
    <el-button
      type="primary"
      plain
      size="small"
      @click="openDialog"
    >
      <el-icon class="el-icon--left"><MagicStick /></el-icon>
      AI 智能生成
    </el-button>

    <el-dialog
      :title="`AI 智能生成 - ${title}`"
      v-model="dialogVisible"
      width="600px"
      :append-to-body="true"
      @close="handleClose"
    >
      <div class="ai-magic-writer">
        <div v-if="showPromptArea" class="prompt-area">
          <el-input
            v-model="customPrompt"
            type="textarea"
            :rows="4"
            placeholder="可选：输入自定义提示词，留空则使用默认模板"
          />
        </div>

        <div class="preview-area">
          <el-input
            v-model="previewText"
            type="textarea"
            :rows="8"
            placeholder="预览生成的文本"
            readonly
          />
        </div>
      </div>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="loading"
          @click="generateText"
        >
          生成并填入
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { generateText } from '@/api/system/ai'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'

export default {
  name: 'AiMagicWriter',
  components: {
    MagicStick
  },
  props: {
    // 默认提示词模板
    defaultPrompt: {
      type: String,
      required: true
    },
    // 标题，用于对话框显示
    title: {
      type: String,
      default: '文本生成'
    },
    // 是否显示自定义提示词区域
    showPromptArea: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      dialogVisible: false,
      loading: false,
      customPrompt: '',
      previewText: ''
    }
  },
  computed: {
    // 生成最终的提示词（如果有自定义提示词则使用自定义，否则使用默认模板）
    finalPrompt() {
      return this.customPrompt || this.defaultPrompt
    }
  },
  methods: {
    // 打开对话框
    openDialog() {
      this.dialogVisible = true
      this.customPrompt = ''
      this.previewText = ''
    },
    // 关闭对话框
    handleClose() {
      this.dialogVisible = false
      this.customPrompt = ''
      this.previewText = ''
    },
    // 生成文本
    async generateText() {
      if (!this.finalPrompt) {
        this.$modal.msgWarning('请输入提示词')
        return
      }

      this.loading = true
      try {
        const response = await generateText({ prompt: this.finalPrompt })
        
        // 安全提取文本
        let textResult = '';
        if (typeof response === 'string') {
          textResult = response;
        } else if (response && response.data) {
          if (typeof response.data === 'string') {
            textResult = response.data;
          } else if (typeof response.data === 'object') {
            // 向下兼容提取可能的文本字段
            textResult = response.data.content || response.data.text || response.data.reply || JSON.stringify(response.data);
          }
        } else if (response && typeof response.msg === 'string') {
          textResult = response.msg;
        }

        if (textResult && textResult !== '[object Object]') {
          this.previewText = String(textResult).trim()
          this.$emit('success', this.previewText)
          this.dialogVisible = false
          ElMessage.success('AI 内容已成功生成并填入！')
        } else {
          this.$modal.msgError('生成失败，未能提取到有效文本')
        }
      } catch (error) {
        console.error('AI生成失败:', error)
        this.$modal.msgError('生成失败，请检查网络或联系管理员')
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.ai-magic-writer {
  padding: 20px 0;
}

.prompt-area {
  margin-bottom: 20px;
}

.preview-area {
  margin-bottom: 20px;
}
</style>