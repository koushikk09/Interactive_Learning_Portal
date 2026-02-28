import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent {

  constructor(private router: Router) {}

  activeTestimonial = 0;

  howItWorks = [
    { icon: '🎯', title: 'Choose Your Goal', desc: 'Tell us what you want to learn and we build a personalized path just for you.', color: 'blue' },
    { icon: '🔍', title: 'Find Your Course', desc: 'Browse thousands of expert-led courses across every subject and skill level.', color: 'yellow' },
    { icon: '📋', title: 'Start Learning', desc: 'Learn at your own pace with videos, quizzes, live sessions and assignments.', color: 'purple' },
    { icon: '🏅', title: 'Get Certified', desc: 'Complete courses and earn certificates recognized by top companies worldwide.', color: 'pink' },
  ];

  courses = [
    { category: 'Web Development', title: 'Full Stack Development from Beginner to Pro', duration: '14hr 30min', lessons: '28 Lessons', icon: '💻' },
    { category: 'Data Science', title: 'Data Science & Machine Learning Masterclass', duration: '12hr 08min', lessons: '24 Lessons', icon: '📊' },
    { category: 'UI/UX Design', title: 'UI/UX Design: From Wireframe to Prototype', duration: '08hr 45min', lessons: '18 Lessons', icon: '🎨' },
  ];

  testimonials = [
    { name: 'Rahul Sharma', location: 'Hyderabad, India', text: 'EduPortal completely transformed my learning experience. The courses are structured perfectly and the instructors are world-class. I landed my dream job within 3 months!' },
    { name: 'Priya Verma', location: 'Bangalore, India', text: 'As an instructor, the platform gives me everything I need to create engaging content. My students love the interface and I love how easy it is to manage everything.' },
    { name: 'Aakash Patel', location: 'Mumbai, India', text: 'The live doubt sessions are a game changer. Whenever I was stuck, help was just a click away. Best investment I made for my career growth.' },
    { name: 'Sneha Reddy', location: 'Chennai, India', text: 'I went from zero coding knowledge to building full stack applications in 6 months. The structured curriculum and mentor support made all the difference.' },
  ];

  nextTestimonial() {
    this.activeTestimonial = (this.activeTestimonial + 1) % this.testimonials.length;
  }

  prevTestimonial() {
    this.activeTestimonial = (this.activeTestimonial - 1 + this.testimonials.length) % this.testimonials.length;
  }

  scrollTo(id: string) {
    document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
  }

  goToLogin() { this.router.navigate(['/login']); }
  goToRegister() { this.router.navigate(['/register']); }
}
