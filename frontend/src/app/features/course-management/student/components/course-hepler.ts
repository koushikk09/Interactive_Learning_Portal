import { CourseGroup } from '../models/models/course-group';

const LIVE_CLASS_ELIGIBLE_TYPES = [1, 2, 3] as const;

export function isLiveViewEnabled(groups: CourseGroup[]): boolean {
  return groups.some(group => {
    const ownedTypes = new Set(group.courses.map(course => course.courseTypeId));

    return (
      ownedTypes.has(4) ||
      LIVE_CLASS_ELIGIBLE_TYPES.every(courseTypeId => ownedTypes.has(courseTypeId))
    );
  });
}
