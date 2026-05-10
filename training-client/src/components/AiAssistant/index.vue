<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { computed, nextTick, onBeforeUnmount, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { chatWithAssistant } from '@/api/ai'
import { useUserStore } from '@/store/modules/user'
import { getToken } from '@/utils/request'

type MessageRole = 'ai' | 'user'

interface ChatMessage {
  id: string
  role: MessageRole
  content: string
  loading?: boolean
  typing?: boolean
  preset?: boolean
  replyToUserId?: string
}

const WELCOME_MESSAGE = '你好！我是企业培训智能助手，关于课程、考试或系统操作，有什么我可以帮你的吗？'
const THINKING_MESSAGE = 'AI 正在思考...'
const REGENERATING_MESSAGE = 'AI 正在重新生成回复...'
const TYPING_INTERVAL = 28

const panelVisible = ref(false)
const draftMessage = ref('')
const responding = ref(false)
const messageListRef = ref<HTMLElement | null>(null)
const messages = ref<ChatMessage[]>(createInitialMessages())
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { token } = storeToRefs(userStore)

let typingTimer: ReturnType<typeof setInterval> | null = null

const isAuthenticated = computed(() => Boolean(token.value || getToken()))
const canSend = computed(() => Boolean(draftMessage.value.trim()) && !responding.value && isAuthenticated.value)
const hasConversation = computed(() => messages.value.some((message) => !message.preset))
const latestRegeneratableAiMessageId = computed(() => {
  for (let index = messages.value.length - 1; index >= 0; index -= 1) {
    const message = messages.value[index]

    if (message.role === 'ai' && !message.preset && !message.loading) {
      return message.id
    }
  }

  return ''
})

function createInitialMessages(): ChatMessage[] {
  return [
    {
      id: 'welcome-message',
      role: 'ai',
      content: WELCOME_MESSAGE,
      preset: true,
    },
  ]
}

function createMessageId(prefix: string) {
  return `${prefix}-${Date.now()}-${Math.random().toString(16).slice(2, 8)}`
}

function scrollToBottom() {
  nextTick(() => {
    const container = messageListRef.value

    if (!container) {
      return
    }

    container.scrollTop = container.scrollHeight
  })
}

function openPanel() {
  panelVisible.value = true
  scrollToBottom()
}

function closePanel() {
  panelVisible.value = false
}

function togglePanel() {
  if (panelVisible.value) {
    closePanel()
    return
  }

  openPanel()
}

function clearTypingTimer() {
  if (typingTimer) {
    clearInterval(typingTimer)
    typingTimer = null
  }
}

function ensureAuthenticated() {
  if (isAuthenticated.value) {
    return true
  }

  ElMessage.warning('请先登录后再使用智能问答助手')
  panelVisible.value = true
  router.push({
    path: '/login',
    query: { redirect: route.fullPath },
  })
  return false
}

function replaceMessage(messageId: string, updater: (message: ChatMessage) => ChatMessage) {
  const index = messages.value.findIndex((message) => message.id === messageId)

  if (index === -1) {
    return
  }

  messages.value[index] = updater(messages.value[index])
}

function resolveAssistantReply(response: any) {
  const candidates = [
    response?.data,
    response?.data?.content,
    response?.data?.answer,
    response?.data?.reply,
    response?.data?.text,
    response?.content,
    response?.answer,
    response?.reply,
    response?.text,
    response?.msg,
    response?.message,
  ]

  for (const candidate of candidates) {
    if (typeof candidate === 'string' && candidate.trim()) {
      return candidate.trim()
    }
  }

  return '抱歉，我暂时没有拿到有效回复，请稍后再试。'
}

function getHistoryMessages(sourceMessages: ChatMessage[]) {
  return sourceMessages.filter((message) => !message.preset && !message.loading && message.content.trim())
}

function buildPrompt(currentPrompt: string, historyMessages: ChatMessage[]) {
  if (!historyMessages.length) {
    return currentPrompt
  }

  const historyLines = historyMessages.map((message) => {
    const speaker = message.role === 'user' ? '用户' : 'AI'
    return `${speaker}：${message.content.trim()}`
  })

  return `以下是历史对话，请结合上下文继续回答员工的问题。\n${historyLines.join('\n')}\n当前问题：${currentPrompt}`
}

function getHistoryBeforeUser(userId: string) {
  const targetIndex = messages.value.findIndex((message) => message.id === userId)

  if (targetIndex === -1) {
    return []
  }

  return getHistoryMessages(messages.value.slice(0, targetIndex))
}

function isLatestAiReply(message: ChatMessage) {
  return message.id === latestRegeneratableAiMessageId.value
}

function typeAssistantMessage(messageId: string, fullText: string) {
  clearTypingTimer()

  return new Promise<void>((resolve) => {
    if (!fullText) {
      replaceMessage(messageId, (message) => ({
        ...message,
        content: '抱歉，本次回复为空，请稍后再试。',
        loading: false,
        typing: false,
      }))
      resolve()
      return
    }

    let currentIndex = 0

    replaceMessage(messageId, (message) => ({
      ...message,
      content: '',
      loading: false,
      typing: true,
    }))
    scrollToBottom()

    typingTimer = setInterval(() => {
      currentIndex += 1

      replaceMessage(messageId, (message) => ({
        ...message,
        content: fullText.slice(0, currentIndex),
        loading: false,
        typing: currentIndex < fullText.length,
      }))
      scrollToBottom()

      if (currentIndex >= fullText.length) {
        clearTypingTimer()
        resolve()
      }
    }, TYPING_INTERVAL)
  })
}

async function requestAssistantReply(
  currentPrompt: string,
  options: { targetMessageId?: string; replyToUserId: string; historyMessages: ChatMessage[] },
) {
  const { targetMessageId, replyToUserId, historyMessages } = options

  const messageId = targetMessageId || createMessageId('assistant')
  const loadingText = targetMessageId ? REGENERATING_MESSAGE : THINKING_MESSAGE

  if (targetMessageId) {
    replaceMessage(targetMessageId, (message) => ({
      ...message,
      content: loadingText,
      loading: true,
      typing: false,
      replyToUserId,
    }))
  } else {
    messages.value.push({
      id: messageId,
      role: 'ai',
      content: loadingText,
      loading: true,
      typing: false,
      replyToUserId,
    })
  }

  responding.value = true
  panelVisible.value = true
  scrollToBottom()

  try {
    const response = await chatWithAssistant({
      prompt: buildPrompt(currentPrompt, historyMessages),
    })

    await typeAssistantMessage(messageId, resolveAssistantReply(response))
  } catch (error: any) {
    let errorMsg = error?.msg || error?.message || '抱歉，当前服务有点忙，请稍后再试。'
    if (errorMsg && errorMsg.includes('认证失败')) {
      errorMsg = '您还未登录，请先登录后再继续操作。'
    }

    replaceMessage(messageId, (message) => ({
      ...message,
      content: errorMsg,
      loading: false,
      typing: false,
      replyToUserId,
    }))
  } finally {
    responding.value = false
    scrollToBottom()
  }
}

async function handleSend() {
  const content = draftMessage.value.trim()

  if (!content) {
    ElMessage.warning('请输入问题后再发送')
    return
  }

  if (responding.value) {
    return
  }

  if (!ensureAuthenticated()) {
    return
  }

  const historyMessages = getHistoryMessages(messages.value)
  const userMessage: ChatMessage = {
    id: createMessageId('user'),
    role: 'user',
    content,
  }

  messages.value.push(userMessage)
  draftMessage.value = ''

  await requestAssistantReply(content, {
    replyToUserId: userMessage.id,
    historyMessages,
  })
}

async function handleRegenerate(message: ChatMessage) {
  if (responding.value || !message.replyToUserId) {
    return
  }

  if (!ensureAuthenticated()) {
    return
  }

  const replyUser = messages.value.find((item) => item.id === message.replyToUserId)

  if (!replyUser || replyUser.role !== 'user') {
    ElMessage.warning('未找到可重新生成的问题')
    return
  }

  await requestAssistantReply(replyUser.content, {
    targetMessageId: message.id,
    replyToUserId: replyUser.id,
    historyMessages: getHistoryBeforeUser(replyUser.id),
  })
}

function handleClearConversation() {
  if (responding.value) {
    return
  }

  clearTypingTimer()
  messages.value = createInitialMessages()
  draftMessage.value = ''
  ElMessage.success('已清空当前对话')
  scrollToBottom()
}

onBeforeUnmount(() => {
  clearTypingTimer()
})
</script>

<template>
  <div class="ai-assistant">
    <transition name="assistant-panel">
      <section v-if="panelVisible" class="assistant-panel">
        <header class="assistant-header">
          <div class="assistant-title">
            <span class="assistant-title-icon">
              <el-icon><Service /></el-icon>
            </span>
            <div class="assistant-title-text">
              <strong>智能培训助手</strong>
              <span>课程、考试、系统操作随时可问</span>
            </div>
          </div>

          <div class="assistant-header-actions">
            <el-button
              text
              class="assistant-header-button"
              :disabled="!hasConversation || responding"
              @click="handleClearConversation"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
            <el-button text class="assistant-header-button" @click="closePanel">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </header>

        <div ref="messageListRef" class="assistant-messages">
          <div
            v-for="message in messages"
            :key="message.id"
            :class="['message-row', `message-row--${message.role}`]"
          >
            <div class="message-wrap">
              <div
                :class="[
                  'message-bubble',
                  `message-bubble--${message.role}`,
                  {
                    'is-loading': message.loading,
                    'is-typing': message.typing,
                  },
                ]"
              >
                <span>{{ message.content }}</span>
              </div>

              <el-button
                v-if="message.role === 'ai' && !message.preset && !message.loading && isLatestAiReply(message)"
                text
                class="message-regenerate"
                :disabled="responding"
                @click="handleRegenerate(message)"
              >
                <el-icon><RefreshRight /></el-icon>
              </el-button>
            </div>
          </div>
        </div>

        <footer class="assistant-input-area">
          <el-input
            v-model="draftMessage"
            type="textarea"
            :rows="2"
            resize="none"
            maxlength="500"
            show-word-limit
            :disabled="!isAuthenticated"
            :placeholder="isAuthenticated ? '请输入你的问题，按 Enter 发送' : '登录后可使用智能问答助手'"
            @keydown.enter.exact.prevent="handleSend"
          />
          <div class="assistant-actions">
            <span class="assistant-tip">
              {{ isAuthenticated ? '已启用多轮记忆，按 Enter 发送，Shift + Enter 换行' : '当前接口需要登录认证后才能调用' }}
            </span>
            <el-button
              type="primary"
              :loading="responding"
              :disabled="isAuthenticated ? !canSend : false"
              @click="isAuthenticated ? handleSend() : ensureAuthenticated()"
            >
              {{ isAuthenticated ? '发送' : '去登录' }}
            </el-button>
          </div>
        </footer>
      </section>
    </transition>

    <el-button class="assistant-trigger" circle type="primary" @click="togglePanel">
      <span class="assistant-trigger-inner">
        <el-icon><Service /></el-icon>
        <span>智能培训助手</span>
      </span>
    </el-button>
  </div>
</template>

<style scoped>
.ai-assistant {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 60;
}

.assistant-trigger {
  width: 108px;
  height: 108px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 14px 28px rgba(15, 95, 173, 0.18);
  background: rgba(15, 95, 173, 0.72);
  backdrop-filter: blur(16px);
}

.assistant-trigger-inner {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 700;
  line-height: 1.1;
  text-align: center;
  padding: 6px;
}

.assistant-trigger-inner .el-icon {
  font-size: 48px;
}

.assistant-panel {
  width: 420px;
  height: 770px;
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 24px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(245, 248, 252, 0.98));
  box-shadow: 0 24px 50px rgba(15, 45, 86, 0.2);
  border: 1px solid rgba(15, 95, 173, 0.12);
}

.assistant-header {
  padding: 18px 18px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  background: linear-gradient(135deg, #123b6a 0%, #0f5fad 100%);
  color: #fff;
}

.assistant-title {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.assistant-title-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  margin: 0;
  background: transparent;
  border-radius: 0;
  width: auto;
  height: auto;
  flex-shrink: 0;
}

.assistant-title-icon :deep(.el-icon) {
  display: block !important;
  width: 28px !important;
  height: 28px !important;
  font-size: 28px !important;
  margin: 0 !important;
}

.assistant-title-icon :deep(svg) {
  display: block !important;
  width: 100% !important;
  height: 100% !important;
}

.assistant-title-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  justify-content: center;
}

.assistant-title strong,
.assistant-title span {
  display: block;
}

.assistant-title strong {
  font-size: 16px;
  line-height: 1.2;
}

.assistant-title span {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.assistant-header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.assistant-header-button {
  color: #fff;
}

.assistant-header-button .el-icon,
.assistant-header-button :deep(.el-icon) {
  font-size: 18px;
  width: 18px;
  height: 18px;
}

.assistant-header-button:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.12);
}

.assistant-header-button.is-disabled,
.assistant-header-button.is-disabled:hover {
  color: rgba(255, 255, 255, 0.45);
  background: transparent;
}

.assistant-messages {
  flex: 1;
  overflow-y: auto;
  padding: 18px 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  background:
    radial-gradient(circle at top right, rgba(15, 95, 173, 0.06), transparent 26%),
    linear-gradient(180deg, rgba(247, 250, 253, 0.95), rgba(243, 247, 251, 0.98));
}

.assistant-messages::-webkit-scrollbar {
  width: 6px;
}

.assistant-messages::-webkit-scrollbar-thumb {
  border-radius: 999px;
  background: rgba(15, 95, 173, 0.24);
}

.message-row {
  display: flex;
}

.message-row--ai {
  justify-content: flex-start;
}

.message-row--user {
  justify-content: flex-end;
}

.message-wrap {
  display: inline-flex;
  align-items: flex-end;
  gap: 6px;
  max-width: 88%;
}

.message-bubble {
  max-width: 100%;
  padding: 12px 14px;
  border-radius: 18px;
  line-height: 1.7;
  font-size: 15px;
  white-space: pre-wrap;
  word-break: break-word;
  box-shadow: 0 10px 24px rgba(15, 45, 86, 0.08);
}

.message-bubble--ai {
  border-top-left-radius: 8px;
  background: #fff;
  color: #28455f;
}

.message-bubble--user {
  border-top-right-radius: 8px;
  background: linear-gradient(135deg, #0f5fad 0%, #3183f5 100%);
  color: #fff;
}

.message-bubble.is-loading {
  color: #5f7489;
}

.message-bubble.is-typing::after {
  content: '|';
  margin-left: 2px;
  color: #0f5fad;
  animation: typing-caret 0.9s steps(1) infinite;
}

.message-regenerate {
  flex-shrink: 0;
  margin-bottom: 2px;
  color: #6f8398;
}

.message-regenerate:hover {
  color: #0f5fad;
  background: rgba(15, 95, 173, 0.08);
}

.assistant-input-area {
  padding: 14px 16px 16px;
  background: #fff;
  border-top: 1px solid rgba(15, 95, 173, 0.1);
}

.assistant-input-area :deep(.el-textarea__inner) {
  min-height: 72px !important;
  border-radius: 16px;
  font-size: 14px;
}

.assistant-input-area :deep(.el-textarea__inner)::placeholder {
  font-size: 14px;
}

.assistant-actions {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.assistant-tip {
  color: #7a8ea3;
  font-size: 13px;
}

.assistant-panel-enter-active,
.assistant-panel-leave-active {
  transition: opacity 0.22s ease, transform 0.22s ease;
}

.assistant-panel-enter-from,
.assistant-panel-leave-to {
  opacity: 0;
  transform: translateY(12px);
}

@keyframes typing-caret {
  0%,
  49% {
    opacity: 1;
  }

  50%,
  100% {
    opacity: 0;
  }
}

@media (max-width: 768px) {
  .ai-assistant {
    right: 12px;
    bottom: 12px;
  }

  .assistant-panel {
    width: min(350px, calc(100vw - 24px));
    height: min(500px, calc(100vh - 96px));
  }

  .assistant-trigger {
    width: 56px;
    height: 56px;
  }

  .assistant-actions {
    align-items: flex-start;
    flex-direction: column;
  }

  .message-wrap {
    max-width: 94%;
  }
}
</style>
