import { onMounted, onUnmounted, watch } from 'vue'

/**
 * 滚动触底自动加载
 * @param {Ref<HTMLElement|null>} sentinelRef - 哨兵元素 ref
 * @param {Function} onReach - 触底时调用的函数（通常为 loadMore）
 * @param {Ref<boolean>} loading - 是否正在加载
 * @param {Ref<boolean>} hasMore - 是否还有更多
 */
export function useInfiniteScroll(sentinelRef, onReach, loading, hasMore) {
  let observer = null

  const startObserve = () => {
    if (!sentinelRef.value || observer) return
    observer = new IntersectionObserver(
      (entries) => {
        const [entry] = entries
        if (!entry?.isIntersecting) return
        if (loading?.value || !hasMore?.value) return
        onReach()
      },
      { root: null, rootMargin: '100px', threshold: 0.1 }
    )
    observer.observe(sentinelRef.value)
  }

  const stopObserve = () => {
    if (observer && sentinelRef.value) {
      observer.unobserve(sentinelRef.value)
      observer.disconnect()
      observer = null
    }
  }

  onMounted(() => {
    startObserve()
  })

  onUnmounted(stopObserve)

  watch(sentinelRef, (el) => {
    stopObserve()
    if (el) startObserve()
  })

  return { startObserve, stopObserve }
}
