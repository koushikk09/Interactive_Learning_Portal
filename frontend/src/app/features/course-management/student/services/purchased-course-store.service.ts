import { Injectable } from '@angular/core';
import { CoursePackage } from '../models/models/course-package';

@Injectable({
  providedIn: 'root'
})
export class PurchasedCourseStoreService {
  private readonly storageKey = 'student-purchased-course-packages';

  addPurchase(coursePackage: CoursePackage): void {
    const existing = this.getAllPurchases();
    const alreadyExists = existing.some((item) => item.id === coursePackage.id);
    if (alreadyExists) {
      return;
    }

    const updated = [...existing, coursePackage];
    localStorage.setItem(this.storageKey, JSON.stringify(updated));
  }

  getAllPurchases(): CoursePackage[] {
    const raw = localStorage.getItem(this.storageKey);
    if (!raw) {
      return [];
    }

    try {
      const parsed = JSON.parse(raw);
      return Array.isArray(parsed) ? (parsed as CoursePackage[]) : [];
    } catch {
      return [];
    }
  }
}
