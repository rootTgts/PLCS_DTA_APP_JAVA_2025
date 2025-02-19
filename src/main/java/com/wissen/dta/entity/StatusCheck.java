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
	private String pensionerId;

	@Column(name = "referenceNo")
	private String referenceNo;

	@Column(name = "status")
	private String status;

	@Column(name = "statusDesc")
	private String statusDesc;

	@Column(name = "file_download")
	private String fileDownload;

	@Column(name = "isOldUser")
	private String isOldUser;

	@Column(name = "reason")
	private String reason;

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
		return pensionerId;
	}

	public void setPensionerId(String pensionerId) {
		this.pensionerId = pensionerId;
	}

	public String getReferenceNo() {
		return referenceNo;
	}

	public void setReferenceNo(String referenceNo) {
		this.referenceNo = referenceNo;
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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFileDownload() {
		return fileDownload;
	}

	public void setFileDownload(String fileDownload) {
		this.fileDownload = fileDownload;
	}

	public String getIsOldUser() {
		return isOldUser;
	}

	public void setIsOldUser(String isOldUser) {
		this.isOldUser = isOldUser;
	}

	public String getStatusDesc() {
		return statusDesc;
	}

	public void setStatusDesc(String statusDesc) {
		this.statusDesc = statusDesc;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	@Override
	public String toString() {
		return "StatusCheck [requestId=" + requestId + ", PensionerId=" + pensionerId + ", referenceNo=" + referenceNo
				+ ", status=" + status + ", fileDownload=" + fileDownload + ", isOldUser=" + isOldUser
				+ ", createdTime=" + createdTime + ", modifiedDate=" + modifiedDate + "]";
	}

}
