declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

declare module '*.scss' {
  const content: Record<string, string>
  export default content
}

declare module '@/config.json'

interface ImportMetaEnv {
  readonly VITE_APP_BASE_API?: string
  readonly VITE_APP_NODE_ENV?: string
  readonly VITE_APP_URL?: string
  readonly VITE_APP_SOCKET_URL?: string
  readonly VITE_APP_DELETE_PERMISSIONS?: string
  readonly VITE_AI_CHAT_APP_ID?: string
  readonly VITE_AI_CHAT_SCRIPT?: string
  readonly VITE_AI_CHAT_SCRIPT_ID?: string
  readonly VITE_AI_CHAT_POSITION?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
