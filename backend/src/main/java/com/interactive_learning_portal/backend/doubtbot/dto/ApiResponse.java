/** Author name: Emireddy Roshini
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