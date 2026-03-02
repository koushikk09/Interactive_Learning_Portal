import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CoursePackageService } from '../../services/course-package-service';
import { CoursePackage } from '../../models/models/course-package';
import { PackageCategory } from '../../models/models/package-category';

@Component({
  selector: 'app-buy-courses',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './buy-courses.html',
  styleUrls:   ['./buy-courses.css']
})

export class BuyCoursesComponent implements OnInit {

  packages: CoursePackage[] = [];
  selectedTab: PackageCategory = PackageCategory.SUBJECT;

  PackageCategory = PackageCategory; // expose enum to HTML

  constructor(private packageService: CoursePackageService) {}

  ngOnInit(): void {
    this.loadPackages();
  }

  loadPackages() {
    this.packageService.getAllPackages().subscribe((data: CoursePackage[]) => {
      this.packages = data;
    });
  }

  get filteredPackages() {
    return this.packages.filter(p => p.category === this.selectedTab);
  }

  selectTab(tab: PackageCategory) {
    this.selectedTab = tab;
  }

  buyCourse(id: number) {
    alert("Redirecting to payment for package ID: " + id);
  }
}