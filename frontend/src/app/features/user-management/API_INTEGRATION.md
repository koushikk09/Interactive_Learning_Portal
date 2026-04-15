# User Management API Integration

## Overview
This document describes the API integration for the User Management feature, which was migrated from mock data to real backend API calls.

## API Endpoint
- **Base URL**: `http://localhost:8080/api/admin/users`
- **HTTP Method**: GET
- **Authentication**: Bearer Token (JWT from sessionStorage)

## Changes Made

### 1. UserService (`services/user.service.ts`)
**Before**: Used `UserMock` dependency for static data
**After**: Uses `HttpClient` for real API calls

**Key Changes**:
- Removed `UserMock` dependency
- Added `HttpClient` injection
- Added `HttpParams` for query string construction
- Added loading and error state signals
- Implemented `loadUsers()` method for API calls
- Implemented `calculateMetrics()` to compute metrics from API response
- Implemented `refresh()` method to reload data

**API Call Structure**:
```typescript
loadUsers(role?: UserRole | 'ALL', status?: UserStatus | 'ALL', search?: string) {
  let params = new HttpParams();
  if (role && role !== 'ALL') params = params.set('role', role);
  if (status && status !== 'ALL') params = params.set('status', status);
  if (search) params = params.set('search', search);

  this.http.get<User[]>(this.apiUrl, { params })
}
```

### 2. UserManagementComponent (`pages/user-management/user-management.component.ts`)
**Changes**:
- Removed unused `computed` and `signal` imports
- Added `refresh()` method to trigger data reload
- Added JSDoc comments for all methods

### 3. UserManagementComponent Template (`pages/user-management/user-management.component.html`)
**Changes**:
- Added refresh button in header
- Added error message display with retry button
- Added loading state with spinner
- Wrapped content in `@if (userService.loading())` block to show/hide based on loading state

### 4. Removed Files
- `services/mock/user-mock.ts` - Mock data file (deleted)
- `services/mock/` - Mock directory (deleted)

## Authentication
The application uses an existing HTTP interceptor at `core/interceptors/auth.interceptor.ts` that:
- Extracts JWT token from `sessionStorage.getItem('token')`
- Adds `Authorization: Bearer <token>` header to all HTTP requests
- Redirects to `/login` on 401 errors

## State Management
The service uses Angular Signals for reactive state:

### Signals
- `users: Signal<User[]>` - Stores the loaded users from API
- `loading: Signal<boolean>` - Indicates if API call is in progress
- `error: Signal<string | null>` - Stores error message if API call fails
- `searchTerm: Signal<string>` - Current search term
- `roleFilter: Signal<UserRole | 'ALL'>` - Current role filter
- `statusFilter: Signal<UserStatus | 'ALL'>` - Current status filter
- `metrics: Signal<{total, active, pending}>` - Computed metrics

### Computed Properties
- `filteredUsers: ComputedSignal<User[]>` - Reactively filters users based on current filters and search term

## Error Handling
- API errors are caught using RxJS `catchError` operator
- Error messages are stored in the `error` signal
- Component displays error message with retry button
- On 401 errors, the auth interceptor redirects to login

## Loading States
- Loading spinner is shown while API call is in progress
- Content is hidden during loading using `@if (userService.loading())`
- Metrics cards and table are only shown after data is loaded

## Filtering Strategy
Currently, filtering is done **client-side** after data is loaded:
- Role filter: Applied to loaded users
- Status filter: Applied to loaded users
- Search: Applied to loaded users (name and email)

**Note**: The API supports query parameters for server-side filtering, but current implementation uses client-side filtering for immediate response. To enable server-side filtering, modify the `loadUsers()` method to always pass current filter values as query parameters.

## Usage Example

### Load Users with Filters
```typescript
userService.loadUsers('STUDENT', 'ACTIVE', 'john');
```

### Refresh Data
```typescript
userService.refresh();
```

### Check Loading State
```typescript
if (userService.loading()) {
  // Show loading indicator
}
```

### Check Error State
```typescript
if (userService.error()) {
  console.error('Error:', userService.error());
}
```

## API Response Format
The API should return an array of User objects:

```typescript
interface User {
  id: string;
  name: string;
  email: string;
  role: 'STUDENT' | 'TEACHER' | 'PARENT';
  status: 'ACTIVE' | 'PENDING';
  joinedDate: string;
  coursesCount: number;
  lastActive: string;
  avatarColor: string;
}
```

## Future Enhancements
1. **Server-side filtering**: Pass all filter parameters to API for better performance with large datasets
2. **Pagination**: Implement pagination for large user lists
3. **Sorting**: Add sorting capabilities
4. **Bulk actions**: Add support for bulk operations (activate/deactivate users)
5. **Caching**: Implement caching to reduce API calls
6. **Optimistic updates**: Update UI immediately, then sync with backend

## Testing
To test the integration:
1. Ensure backend API is running on `http://localhost:8080`
2. Ensure valid JWT token is stored in `sessionStorage`
3. Navigate to `/admin/users`
4. Verify users load correctly
5. Test filters and search functionality
6. Test error handling by stopping the backend server
7. Test refresh button functionality
