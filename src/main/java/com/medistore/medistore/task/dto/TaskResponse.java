package com.medistore.medistore.task.dto;

public class TaskResponse {
    private String code;
    private String label;

    public TaskResponse() {}

    public TaskResponse(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
