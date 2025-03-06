package com.wissen.dta.dto;

import java.time.LocalDateTime;

public class StoDetails {
	private Long requestId;
	private String status;
	private String reMark;
	private String ppoId;
	private String code;
	private String createdDate;

	public StoDetails() {

	}

	public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getReMark() {
		return reMark;
	}

	public void setReMark(String reMark) {
		this.reMark = reMark;
	}

	public String getPpoId() {
		return ppoId;
	}

	public void setPpoId(String ppoId) {
		this.ppoId = ppoId;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Object data) {
		this.createdDate = (String) data;
	}

	@Override
	public String toString() {
		return "StoDetails [requestId=" + requestId + ", status=" + status + ", reMark=" + reMark + ", ppoId=" + ppoId
				+ ", code=" + code + ", createdDate=" + createdDate + "]";
	}

}
