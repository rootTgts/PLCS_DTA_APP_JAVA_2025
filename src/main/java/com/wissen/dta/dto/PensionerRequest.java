package com.wissen.dta.dto;

import javax.validation.constraints.NotBlank;

public class PensionerRequest {
	@NotBlank(message = "The requestId is required.")
	private String requestId;
	private String ppoId;
	private String bankNumber;

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getPpoId() {
		return ppoId;
	}

	public void setPpoId(String ppoId) {
		this.ppoId = ppoId;
	}

	public String getBankNumber() {
		return bankNumber;
	}

	public void setBankNumber(String bankNumber) {
		this.bankNumber = bankNumber;
	}

	@Override
	public String toString() {
		return "PensionerRequest [requestId=" + requestId + ", ppoId=" + ppoId + ", bankNumber=" + bankNumber + "]";
	}

}
