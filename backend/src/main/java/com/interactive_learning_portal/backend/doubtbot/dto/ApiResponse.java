/**
 * ApiResponse is a generic wrapper class used to standardize all API responses
 * across the application.
 *
 * It ensures a consistent response structure for both success and error cases,
 * making it easier for frontend clients to handle responses uniformly.
 *
 * RESPONSE STRUCTURE:
 *    - success : Indicates whether the API call was successful (true/false).
 *    - message : A descriptive message about the result of the operation.
 *    - data    : The actual response payload (generic type T).
 *
 * CORE FEATURES:
 *
 * 1. GENERIC SUPPORT:
 *    - Supports any type of response data using Java generics.
 *    - Can wrap single objects, lists, or custom DTOs.
 *
 * 2. SUCCESS RESPONSES:
 *    - ok(data): Returns a success response with default message "Success".
 *    - ok(message, data): Returns a success response with a custom message.
 *
 * 3. ERROR RESPONSES:
 *    - error(message): Returns a failure response with a message and no data.
 *
 * USAGE:
 *    - Used in controllers to wrap all API responses before sending to clients.
 *    - Promotes consistency and cleaner API design.
 *
 * DESIGN NOTES:
 *    - Reduces the need for handling multiple response formats.
 *    - Improves frontend-backend integration by maintaining a predictable structure.
 */
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "Success", data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}