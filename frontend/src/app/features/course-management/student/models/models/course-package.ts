export interface CoursePackage {

  id: number;

  name: string;

  description: string;

  price: number;

  examType: string;

  courseType: string;

  subject: string;

  topic: string;

  isCrashCourse?: boolean;

}