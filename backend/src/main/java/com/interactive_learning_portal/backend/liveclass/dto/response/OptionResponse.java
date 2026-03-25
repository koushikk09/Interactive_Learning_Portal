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
 * Purpose: Gets option id.
 * Inputs: None
 * Output: Long
 */
    public Long getOptionId() {
        return optionId;
    }

/**
 * Purpose: Sets option id.
 * Inputs: Long optionId
 * Output: void
 */
    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

/**
 * Purpose: Gets option text.
 * Inputs: None
 * Output: String
 */
    public String getOptionText() {
        return optionText;
    }

/**
 * Purpose: Sets option text.
 * Inputs: String optionText
 * Output: void
 */
    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }
}


