import { ref } from 'vue'
import userApi from '@/api/user'

const privateUnread = ref(0)
const productMessageUnread = ref(0)

/**
 * 全局未读角标（私信 + 帖主收到的商品留言）
 */
export function useInboxBadge() {
  async function refresh() {
    const token = localStorage.getItem('token')
    if (!token) {
      privateUnread.value = 0
      productMessageUnread.value = 0
      return
    }
    try {
      const d = await userApi.getInboxBadge()
      privateUnread.value = Number(d?.privateUnread ?? 0)
      productMessageUnread.value = Number(d?.productMessageUnread ?? 0)
    } catch (_) {
      privateUnread.value = 0
      productMessageUnread.value = 0
    }
  }

  return {
    privateUnread,
    productMessageUnread,
    refresh
  }
}
