export interface CourseStructure {
  hasVideos: boolean;
  hasTests: boolean;
  hasWorksheets: boolean;
  subjects: { id: number; name: string }[];
}
