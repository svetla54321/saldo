type Context = Record<string, unknown>

export const log = {
  warn(message: string, context?: Context) {
    console.warn(message, context ?? '')
  },
  error(message: string, error?: unknown, context?: Context) {
    console.error(message, error, context ?? '')
  },
}
