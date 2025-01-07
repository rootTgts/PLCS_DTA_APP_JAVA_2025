package com.wissen.dta.dto;

import java.util.Map;

public class ApiResponse {
	 
	private String requestId;
	private String status;
	private String message;
	private Map<String, String> data;
	public String getRequestId() {
		return requestId;
	}
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public Map<String, String> getData() {
		return data;
	}
	public void setData(Map<String, String> data) {
		this.data = data;
	}
	public ApiResponse(String requestId, String status, String message, Map<String, String> data) {
		super();
		this.requestId = requestId;
		this.status = status;
		this.message = message;
		this.data = data;
	}
	@Override
	public String toString() {
		return "ApiResponse [requestId=" + requestId + ", status=" + status + ", message=" + message + ", data=" + data
				+ "]";
	}

}
