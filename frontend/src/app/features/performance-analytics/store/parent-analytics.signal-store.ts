/**
 * @author srujana
 * @purpose Signal store for parent analytics state management
 * This file contains the parent-specific signal store managing children list and selected child
 */
import { Injectable, signal, computed, effect } from '@angular/core'
import { Router, ActivatedRoute } from '@angular/router'

export interface Child {
  id: string
  name: string
  studentId: string
}

@Injectable({
  providedIn: 'root'
})
export class ParentAnalyticsSignalStore {

  constructor(
    private router: Router,
    private route: ActivatedRoute
  ) {
    // Set up effect to sync selectedChildId to URL query params
    effect(() => {
      const childId = this.selectedChildId()
      if (childId) {
        // Sync to URL
        this.router.navigate([], {
          relativeTo: this.route,
          queryParams: { childId },
          queryParamsHandling: 'merge'
        }).catch(() => {
          // Silently handle navigation errors
        })
      }
    })

    this.initStateFromRoute()
  }

  /* MAIN STATE */

  children = signal<Child[]>([])
  selectedChildId = signal<string>('')
  loading = signal(false)
  error = signal<string | null>(null)

  /* COMPUTED */

  selectedChild = computed(() => {
    const id = this.selectedChildId()
    const list = this.children()
    return list.find(c => c.id === id) || null
  })

  selectedChildName = computed(() => {
    const child = this.selectedChild()
    return child ? child.name : '--'
  })

  hasMultipleChildren = computed(() => this.children().length > 1)

  isChildViewReady = computed(() => this.selectedChildId() !== '')

  /* METHODS */

  /**
   * Initialize state from route query params
   * Supports ?childId=<id> URL parameter
   */
  initStateFromRoute() {
    this.route.queryParams.subscribe(params => {
      const childId = params['childId'] || ''

      if (childId && childId !== this.selectedChildId()) {
        // Validate that the childId exists in the children list
        const exists = this.children().some(c => c.id === childId)
        if (exists) {
          this.selectedChildId.set(childId)
        }
      }
    })
  }

  /**
   * Load children for the parent
   * In production, this would call an API endpoint
   */
  loadChildren() {
    this.loading.set(true)
    this.error.set(null)

    // Mock data - replace with actual API call
    // this.api.getParentChildren().subscribe({...})
    const mockChildren: Child[] = [
      { id: 'child-001', name: 'Sarah Kumar', studentId: 'STU001' },
      { id: 'child-002', name: 'Arjun Kumar', studentId: 'STU002' },
    ]

    setTimeout(() => {
      this.children.set(mockChildren)
      this.loading.set(false)

      // Auto-select first child if none selected
      if (mockChildren.length > 0 && !this.selectedChildId()) {
        this.selectChild(mockChildren[0].id)
      }
    }, 300)
  }

  /**
   * Select a specific child by ID
   * Updates selectedChildId immediately (effect syncs to URL)
   */
  selectChild(childId: string) {
    const exists = this.children().some(c => c.id === childId)

    if (!exists && this.children().length > 0) {
      // Fallback to first child if invalid ID
      childId = this.children()[0].id
    }

    // Set immediately - effect will handle URL sync
    this.selectedChildId.set(childId)
  }

  /**
   * Get currently selected child ID or first child ID
   * Useful for determining which child to display
   */
  getActiveChildId(): string {
    const selected = this.selectedChildId()
    if (selected) return selected

    const children = this.children()
    return children.length > 0 ? children[0].id : ''
  }

}