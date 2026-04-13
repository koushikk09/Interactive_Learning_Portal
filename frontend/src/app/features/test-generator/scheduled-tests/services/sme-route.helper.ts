export function scheduledTestsBasePath(): string {
  return (sessionStorage.getItem('role') || '').toUpperCase() === 'TEACHER'
    ? '/instructor/test-generator/scheduled-tests'
    : '/admin/test-generator/scheduled-tests';
}

export function scheduledTestsLink(...segments: Array<string | number>): Array<string | number> {
  return [scheduledTestsBasePath(), ...segments];
}
