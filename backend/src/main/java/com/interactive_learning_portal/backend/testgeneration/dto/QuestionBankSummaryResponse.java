/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class QuestionBankSummaryResponse {

    private Long totalQuestions;
    private Long questionBanks;
    private Long subjects;
    private List<QuestionBankCardView> banks;

    public Long getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Long getQuestionBanks() {
        return questionBanks;
    }

    public void setQuestionBanks(Long questionBanks) {
        this.questionBanks = questionBanks;
    }

    public Long getSubjects() {
        return subjects;
    }

    public void setSubjects(Long subjects) {
        this.subjects = subjects;
    }

    public List<QuestionBankCardView> getBanks() {
        return banks;
    }

    public void setBanks(List<QuestionBankCardView> banks) {
        this.banks = banks;
    }
}
