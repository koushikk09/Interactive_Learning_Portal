/**
 * @author srujana
 * @purpose Signal store for parent analytics state management
 * This file contains the parent-specific signal store managing children list and selected child
 */
import { Injectable, signal, computed, effect, inject } from '@angular/core'
import { Router, ActivatedRoute } from '@angular/router'
import { AnalyticsApiService } from '../services/api/analytics-api.service'
import { ParentChildOverallAnalyticsResponse } from '../models/api/parent-child-overall-analytics.response.model'

export interface Child {
  id: string
  name: string
  studentId: string
}

/**
 *  * @purpose Core management for parent analytics signal store
 *  * @description Provides core functionality for parent analytics signal store, managing associated logic and encapsulated state.
 *  
 */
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

  // API service injection
  private api = inject(AnalyticsApiService)

  /**
   * State for children list
   */
  children = signal<Child[]>([])

  /**
   * State for selected child id
   */
  selectedChildId = signal<string>('')

  /**
   * State for child's overall analytics data
   */
  childOverallAnalytics = signal<ParentChildOverallAnalyticsResponse | null>(null)

  /**
   * State for loading
   */
  loading = signal(false)

  /**
   * State for error
   */
  error = signal<string | null>(null)

  /**
     *    * @purpose State for selected child
     *    * @description Maintains the reactive state or data for selected child.
     *    
     */
    selectedChild = computed(() => {
    const id = this.selectedChildId()
    const list = this.children()
    return list.find(c => c.id === id) || null
  })

  /**
     *    * @purpose State for selected child name
     *    * @description Maintains the reactive state or data for selected child name.
     *    
     */
    selectedChildName = computed(() => {
    const child = this.selectedChild()
    return child ? child.name : '--'
  })

  /**
     *    * @purpose State for has multiple children
     *    * @description Maintains the reactive state or data for has multiple children.
     *    
     */
    hasMultipleChildren = computed(() => this.children().length > 1)

  /**
     *    * @purpose State for is child view ready
     *    * @description Maintains the reactive state or data for is child view ready.
     *    
     */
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

  /**
   * Load overall analytics for the selected child
   * Calls the parent API endpoint to get child's academic performance
   */
  loadChildOverallAnalytics(
    childId: string | number,
    courseId: string | number,
    last: number = 5,
    subjectId?: string | number
  ) {
    this.loading.set(true)
    this.error.set(null)

    this.api.getParentChildOverallAnalytics(childId, courseId, last, subjectId).subscribe({
      next: (data) => {
        this.childOverallAnalytics.set(data)
        this.loading.set(false)
      },
      error: (err) => {
        this.error.set('Failed to load child analytics')
        this.loading.set(false)
        console.error('Child analytics load failed:', err)
      }
    })
  }

}