/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeQuestionSearchResponse {
    private int page;
    private int size;
    private long total;
    private List<SmeQuestionPreviewView> items;

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public List<SmeQuestionPreviewView> getItems() { return items; }
    public void setItems(List<SmeQuestionPreviewView> items) { this.items = items; }
}
