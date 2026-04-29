<!-- 留言树单节点（递归子组件展示回复） -->
<template>
  <div class="thread-node" :class="{ 'is-nested': depth > 0 }">
    <div class="message-row" @click="ctx.openReply(node.id)">
      <el-avatar
        :src="ctx.getAuthor(node.userId).avatarUrl"
        :size="depth === 0 ? 34 : 28"
        class="author-avatar"
        @click.stop="ctx.openAuthor(node.userId)"
      >
        {{ ctx.getAuthor(node.userId).nameFallback }}
      </el-avatar>
      <div class="message-body">
        <div class="author-line">
          <div class="author-left">
            <span class="author-name">{{ ctx.getAuthor(node.userId).username }}</span>
            <span v-if="node.parentMessageId" class="reply-to">回复 {{ ctx.getReplyTargetLabel(node) }}</span>
          </div>
          <div class="author-actions">
            <el-button
              v-if="ctx.myUserId && ctx.myUserId === node.userId"
              link
              type="danger"
              size="small"
              @click.stop="ctx.deleteOwnMessage(node.id)"
            >
              删除
            </el-button>
            <span class="msg-time">{{ ctx.formatTime(node.createTime) }}</span>
          </div>
        </div>
        <div class="msg-content">{{ node.content }}</div>
      </div>
    </div>

    <div v-if="replyingMessageId === node.id" class="reply-editor" @click.stop>
      <el-input
        v-model="replyDraft"
        type="textarea"
        :rows="2"
        placeholder="写下回复内容..."
        maxlength="500"
      />
      <div class="reply-actions">
        <el-button size="small" type="primary" :loading="replySubmitting" @click="ctx.submitReply(node.id)">
          发送回复
        </el-button>
        <el-button size="small" @click="ctx.cancelReply">取消</el-button>
      </div>
    </div>

    <div v-if="node.children?.length" class="child-nodes">
      <MessageThreadNode v-for="ch in node.children" :key="ch.id" :node="ch" :depth="depth + 1" />
    </div>
  </div>
</template>

<script setup>
import { inject } from 'vue'
import MessageThreadNode from './MessageThreadNode.vue'

defineProps({
  node: { type: Object, required: true },
  depth: { type: Number, default: 0 }
})

const ctx = inject('threadCtx')
const { replyDraft, replyingMessageId, replySubmitting } = ctx
</script>

<style scoped lang="scss">
.thread-node.is-nested {
  margin-top: 6px;
}
.child-nodes {
  margin-top: 4px;
  padding-left: 18px;
  border-left: 2px solid #eee;
}
.message-row {
  display: flex;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid #f1f1f1;
  cursor: pointer;
}
.thread-node:last-child > .message-row:last-of-type {
  border-bottom: none;
}
.child-nodes .message-row {
  border-bottom: none;
  padding: 6px 0;
}
.author-avatar {
  flex: 0 0 auto;
}
.message-body {
  flex: 1;
  min-width: 0;
}
.author-line {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: baseline;
}
.author-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}
.author-left {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 4px 8px;
  min-width: 0;
}
.author-name {
  font-weight: 600;
  color: #333;
}
.reply-to {
  color: #b0b0b0;
  font-size: 12px;
  font-weight: normal;
}
.child-nodes .author-name {
  font-size: 13px;
}
.msg-time {
  color: #999;
  font-size: 12px;
  flex-shrink: 0;
}
.msg-content {
  margin-top: 6px;
  color: #333;
  white-space: pre-wrap;
  font-size: 14px;
}
.child-nodes .msg-content {
  font-size: 13px;
  margin-top: 4px;
}
.reply-editor {
  margin: 6px 0 8px;
  padding: 10px;
  background: #fafafa;
  border-radius: 8px;
}
.reply-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}
</style>
