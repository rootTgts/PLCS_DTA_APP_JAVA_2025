package com.wissen.dta.dto;

public class DtaResponseJson<S, T> {

	private Boolean status;

	private String message;

	private IfmisResponse data;

	public Boolean getStatus() {
		return status;
	}

	public void setStatus(Boolean status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public IfmisResponse getData() {
		return data;
	}

	public void setData(IfmisResponse data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "DtaResponseJson [status=" + status + ", message=" + message + ", data=" + data + "]";
	}

}
