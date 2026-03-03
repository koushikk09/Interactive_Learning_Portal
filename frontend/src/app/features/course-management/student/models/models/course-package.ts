export interface CoursePackage {
     id: number;

  title: string;

  examType: string;      // JEE / NEET

  category: string;      // SUBJECT / COMPLETE / PRACTICE

  subject: string;       // Physics / Chemistry / Maths

  price: number;

  originalPrice: number;

  durationMonths: number;

  features: string[];

  mostPopular: boolean;
}
