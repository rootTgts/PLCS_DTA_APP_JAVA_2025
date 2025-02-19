package com.wissen.dta.dto;

import javax.validation.constraints.NotBlank;

public class StatusRequest {

	@NotBlank(message = "The requestId is required.")
	private String requestId;

	private String type;
	private String number;

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	@Override
	public String toString() {
		return "StatusRequest [requestId=" + requestId + ", type=" + type + ", number=" + number + "]";
	}

}
