import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { CoursePackage } from '../models/models/course-package';
import { PackageCategory } from '../models/models/package-category';

@Injectable({
  providedIn: 'root'
})
export class CoursePackageService {

  private packages: CoursePackage[] = [

    {
      id: 1,
      title: "JEE Physics Complete",
      examType: "JEE",
      category: PackageCategory.SUBJECT,
      subject: "Physics",
      price: 3999,
      originalPrice: 5999,
      durationMonths: 12,
      features: [
        "150+ video lectures",
        "30 chapters covered",
        "Chapter-wise tests",
        "PDF notes & study material",
        "Live doubt sessions",
        "Performance analytics"
      ],
      mostPopular: false
    },

    {
      id: 2,
      title: "JEE Complete Preparation",
      examType: "JEE",
      category: PackageCategory.COMPLETE,
      subject: "All Subjects",
      price: 9999,
      originalPrice: 14999,
      durationMonths: 18,
      features: [
        "All subjects included",
        "300+ video lectures",
        "Full-length mock tests",
        "Doubt clearing sessions",
        "Study material included"
      ],
      mostPopular: true
    },

    {
      id: 3,
      title: "NEET Practice Question Bank",
      examType: "NEET",
      category: PackageCategory.PRACTICE,
      subject: "Biology",
      price: 1999,
      originalPrice: 2999,
      durationMonths: 6,
      features: [
        "5000+ MCQs",
        "Previous year questions",
        "Detailed solutions",
        "Performance tracking"
      ],
      mostPopular: false
    }

  ];

  constructor() {}

  getAllPackages(): Observable<CoursePackage[]> {
    return of(this.packages);
  }

  getPackagesByCategory(category: PackageCategory): Observable<CoursePackage[]> {
    return of(this.packages.filter(p => p.category === category));
  }

}