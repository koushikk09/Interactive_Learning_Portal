/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.response;

// Feature: Liveclass module component
public class OptionResponse {

// Section: Fields and dependencies

    private Long optionId;
    private String optionText;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getOptionId() {
        return optionId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long optionId
 * Output: void
 */
    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getOptionText() {
        return optionText;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String optionText
 * Output: void
 */
    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }
}


