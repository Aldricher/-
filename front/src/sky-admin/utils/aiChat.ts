const DEFAULT_AI_CHAT_SCRIPT_SRC = 'https://app.qiaoqiaoyun.com/chat/chat.js'
const DEFAULT_AI_CHAT_SCRIPT_ID = 'e7e007dd52f67fe36365eff636bbffbd'
const DEFAULT_AI_CHAT_APP_ID = '2029561519435419650'
const DEFAULT_AI_CHAT_POSITION = 'bottom-right'

const AI_CHAT_SCRIPT_SRC = import.meta.env.VITE_AI_CHAT_SCRIPT || DEFAULT_AI_CHAT_SCRIPT_SRC
const AI_CHAT_SCRIPT_ID = import.meta.env.VITE_AI_CHAT_SCRIPT_ID || DEFAULT_AI_CHAT_SCRIPT_ID
const AI_CHAT_APP_ID = import.meta.env.VITE_AI_CHAT_APP_ID || DEFAULT_AI_CHAT_APP_ID
const AI_CHAT_POSITION =
  import.meta.env.VITE_AI_CHAT_POSITION || DEFAULT_AI_CHAT_POSITION

type AiChatPosition = 'top-left' | 'top-right' | 'bottom-left' | 'bottom-right'

declare global {
  interface Window {
    createAiChat?: (options: {
      appId: string
      iconPosition?: AiChatPosition
    }) => void
    __aiChatLoaded?: boolean
    __aiChatLoadingPromise?: Promise<void>
  }
}

function loadAiChatScript() {
  if (window.__aiChatLoadingPromise) {
    return window.__aiChatLoadingPromise
  }

  window.__aiChatLoadingPromise = new Promise<void>((resolve, reject) => {
    const existingScript = document.getElementById(AI_CHAT_SCRIPT_ID) as HTMLScriptElement | null

    if (existingScript) {
      if (typeof window.createAiChat === 'function') {
        resolve()
        return
      }

      existingScript.addEventListener('load', () => resolve(), { once: true })
      existingScript.addEventListener(
        'error',
        () => reject(new Error('AI chat script load failed')),
        { once: true }
      )
      return
    }

    const script = document.createElement('script')
    script.src = AI_CHAT_SCRIPT_SRC
    script.id = AI_CHAT_SCRIPT_ID
    script.async = true
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('AI chat script load failed'))
    document.body.appendChild(script)
  })

  return window.__aiChatLoadingPromise
}

function getAiChatLauncher() {
  return document.getElementById(AI_CHAT_SCRIPT_ID)
}

export function showAiChat() {
  const launcher = getAiChatLauncher()
  if (launcher) {
    launcher.style.display = ''
  }
}

export function hideAiChat() {
  const launcher = getAiChatLauncher()
  if (launcher) {
    launcher.style.display = 'none'
  }
}

export async function initAiChat() {
  if (typeof window === 'undefined' || !AI_CHAT_APP_ID) {
    return
  }

  await loadAiChatScript()

  if (!window.__aiChatLoaded && typeof window.createAiChat === 'function') {
    window.createAiChat({
      appId: AI_CHAT_APP_ID,
      iconPosition: AI_CHAT_POSITION as AiChatPosition
    })
    window.__aiChatLoaded = true
  }

  showAiChat()
}
