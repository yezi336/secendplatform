<!-- 未选择会话时的占位页 -->
<template>
  <div class="chat-empty">
    <div class="inner">
      <div class="icon">💬</div>
      <h3>选择一个会话</h3>
      <p>在左侧列表中点击已有私信，或从帖子详情里联系发帖人开始聊天。</p>
    </div>
  </div>
</template>

<style scoped lang="scss">
.chat-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 360px;
  background: linear-gradient(180deg, #f8f9fb 0%, #fff 100%);
}
.inner {
  text-align: center;
  max-width: 320px;
  padding: 24px;
  color: #606266;
}
.icon {
  font-size: 48px;
  margin-bottom: 12px;
  opacity: 0.85;
}
h3 {
  margin: 0 0 8px;
  font-size: 18px;
  color: #303133;
}
p {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
}
</style>
