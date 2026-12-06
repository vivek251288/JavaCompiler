package com.example.demo.dto;


public class CompileResponse {

    private boolean success;
    private String output;
    private long executionTimeMs;

    public CompileResponse() {
    }

    public CompileResponse(boolean success,
                           String output,
                           long executionTimeMs) {
        this.success = success;
        this.output = output;
        this.executionTimeMs = executionTimeMs;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getOutput() {
        return output;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
}
