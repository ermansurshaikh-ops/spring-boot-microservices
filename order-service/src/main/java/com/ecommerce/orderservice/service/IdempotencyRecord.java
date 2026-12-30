
package com.ecommerce.orderservice.service;

import java.io.Serializable;

public class IdempotencyRecord implements Serializable {

    private String requestFingerprint;
    private String status;
    private Object response;

    public IdempotencyRecord() {
    }

    public IdempotencyRecord(String requestFingerprint, String status, Object response) {
        this.requestFingerprint = requestFingerprint;
        this.status = status;
        this.response = response;
    }

    public String getRequestFingerprint() {
        return requestFingerprint;
    }

    public void setRequestFingerprint(String requestFingerprint) {
        this.requestFingerprint = requestFingerprint;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Object getResponse() {
        return response;
    }

    public void setResponse(Object response) {
        this.response = response;
    }
}
