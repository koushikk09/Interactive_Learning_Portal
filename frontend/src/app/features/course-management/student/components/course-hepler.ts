export interface CourseLite {
  id: number;
  title: string;
  subjectId: number;
  courseTypeId: number | null;
}

/**
 * Group courses by subject
 */
export function groupBySubject(courses: CourseLite[]) {
  const map = new Map<number, CourseLite[]>();

  courses.forEach(course => {
    const subjectId = course.subjectId;

    if (!map.has(subjectId)) {
      map.set(subjectId, []);
    }

    map.get(subjectId)!.push(course);
  });

  return map;
}

/**
 * Enable combo if subject has 2+ course types
 */
export function isComboEnabled(courses: CourseLite[]): boolean {
  const types = new Set(courses.map(c => c.courseTypeId));
  return types.size >= 2;
}

/**
 * Feature flags for combo page
 */
export function getComboFeatures(courses: CourseLite[]) {
  const types = new Set(courses.map(c => c.courseTypeId));

  return {
    hasVideos: types.has(1),
    hasTests: types.has(3),
    hasWorksheets: types.has(5)
  };
}