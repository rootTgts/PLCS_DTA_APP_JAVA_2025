package com.wissen.dta.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Table
@Entity(name = "status_check")
public class StatusCheck {
	@Id
	@Column(name = "requestId")
	private String requestId;

	@Column(name = "PensionerId")
	private String PensionerId;

	@Column(name = "referenceNo")
	private String referenceNo;

	@Column(name = "response")
	private String response;

	@CreationTimestamp
	@Column(name = "created_time", nullable = false, updatable = false)
	private LocalDateTime createdTime;

	@Column(name = "modified_time")
	@UpdateTimestamp
	private LocalDateTime modifiedDate;

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getPensionerId() {
		return PensionerId;
	}

	public void setPensionerId(String pensionerId) {
		PensionerId = pensionerId;
	}

	public String getReferenceNo() {
		return referenceNo;
	}

	public void setReferenceNo(String referenceNo) {
		this.referenceNo = referenceNo;
	}

	public String getResponse() {
		return response;
	}

	public void setResponse(String response) {
		this.response = response;
	}

	public LocalDateTime getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(LocalDateTime createdTime) {
		this.createdTime = createdTime;
	}

	public LocalDateTime getModifiedDate() {
		return modifiedDate;
	}

	public void setModifiedDate(LocalDateTime modifiedDate) {
		this.modifiedDate = modifiedDate;
	}

	@Override
	public String toString() {
		return "StatusCheck [requestId=" + requestId + ", PensionerId=" + PensionerId + ", referenceNo=" + referenceNo
				+ ", response=" + response + ", createdTime=" + createdTime + ", modifiedDate=" + modifiedDate
				+ ", getRequestId()=" + getRequestId() + ", getPensionerId()=" + getPensionerId()
				+ ", getReferenceNo()=" + getReferenceNo() + ", getResponse()=" + getResponse() + ", getCreatedTime()="
				+ getCreatedTime() + ", getModifiedDate()=" + getModifiedDate() + ", getClass()=" + getClass()
				+ ", hashCode()=" + hashCode() + ", toString()=" + super.toString() + "]";
	}

}
