export interface Topic {
  name: string;
  displayOrder?: number;
  chapters: Chapter[];
}

export interface Chapter {
  name: string;
  displayOrder?: number;
  videoUrl: string;
  studyMaterialUrl: string;
}

export interface CreateCourseData {
  title: string;
  description: string;
  thumbnailUrl?: string;
  examId: number;
  courseTypeId: number;
  price?: number;
  validityDays?: number;

  subject?: {
    name: string;
    displayOrder?: number;
  };

  topics: Topic[];
  teachers: any[];
}