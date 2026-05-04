/** Bootstrap JS（按需最小声明，避免从源码导入时报 TS7016） */
declare module 'bootstrap' {
  export class Modal {
    static getInstance(element: HTMLElement): Modal | null
    static getOrCreateInstance(element: HTMLElement): Modal
    show(): void
    hide(): void
    dispose(): void
  }

  export class Offcanvas {
    static getInstance(element: HTMLElement): Offcanvas | null
    static getOrCreateInstance(element: HTMLElement): Offcanvas
    show(): void
    hide(): void
    dispose(): void
  }
}
