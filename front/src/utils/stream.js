/**
 * SSE 流式请求工具函数
 * 用于调用后端 SSE 接口，逐块接收 AI 生成内容
 *
 * @param {string} url - 请求地址
 * @param {object|null} body - 请求体（POST）或 null（GET）
 * @param {function} onChunk - 每收到一块内容时的回调 (chunk: string) => void
 * @param {function} [onDone] - 流结束时的回调
 * @param {function} [onError] - 出错时的回调 (err) => void
 * @param {object} [extraHeaders] - 额外请求头（如 token）
 * @param {string} [method] - 请求方法，默认 POST
 * @returns {function} 调用返回的函数可中止请求
 */
export function streamFetch(url, body, onChunk, onDone, onError, extraHeaders = {}, method = 'POST') {
  const controller = new AbortController()

  const headers = {
    'Content-Type': 'application/json',
    ...extraHeaders
  }

  const options = {
    method,
    headers,
    signal: controller.signal
  }
  if (method !== 'GET' && body) {
    options.body = JSON.stringify(body)
  }

  fetch(url, options)
    .then((res) => {
      if (!res.ok) throw new Error(`请求失败: ${res.status}`)
      const reader = res.body.getReader()
      const decoder = new TextDecoder('utf-8')
      let buffer = ''

      function read() {
        reader.read().then(({ done, value }) => {
          if (done) {
            // 处理 buffer 中剩余内容
            if (buffer.trim()) {
              parseLine(buffer)
            }
            onDone && onDone()
            return
          }
          buffer += decoder.decode(value, { stream: true })
          // 按换行符切分，保留最后一个可能不完整的行
          const lines = buffer.split('\n')
          buffer = lines.pop() // 最后一行可能不完整，留到下次
          lines.forEach(parseLine)
          read()
        })
      }

      function parseLine(line) {
        line = line.replace(/\r$/, '')
        if (!line.startsWith('data:')) return
        const chunk = line.slice(5).trim()
        if (!chunk || chunk === '[DONE]') return
        let text
        try {
          const parsed = JSON.parse(chunk)
          // 后端直接 send(string)，JSON.parse 结果为字符串
          if (typeof parsed === 'string') {
            text = parsed
          } else {
            text = parsed?.choices?.[0]?.delta?.content
              ?? parsed?.content
              ?? parsed?.text
              ?? chunk
          }
        } catch (_) {
          text = chunk
        }
        // 清理 chunk 内嵌的 \ndata: 标记（后端 chunk 含换行符时产生）
        text = text.replace(/\ndata:/g, '\n')
        onChunk && onChunk(text)
      }

      read()
    })
    .catch((err) => {
      if (err.name !== 'AbortError') {
        onError && onError(err)
      }
    })

  return () => controller.abort()
}
