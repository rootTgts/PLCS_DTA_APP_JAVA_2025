package com.wissen.dta.dto;

import javax.validation.constraints.NotBlank;

public class PensionerRegister {
	@NotBlank(message = "The requestId is required.")
	private String requestId;
	private String ppoId;
	private String bankNumber;
	@NotBlank(message = "The inputPhoto is required.")
	private String inputPhoto;
	@NotBlank(message = "The aadhaarPhoto is required.")
	private String aadhaarPhoto;
	@NotBlank(message = "The dgMatchStatus is required.")
	private String dgMatchStatus;
	private String mobile;
	private String pensionerName;
	@NotBlank(message = "The ReMarried is required.")
	private String reMarried;
	@NotBlank(message = "The ReEmployed is required.")
	private String reEmployed;
	@NotBlank(message = "The OtherPension is required.")
	private String otherPension;
	@NotBlank(message = "The Consent is required.")
	private String consent;

	public String getPensionerName() {
		return pensionerName;
	}

	public void setPensionerName(String pensionerName) {
		this.pensionerName = pensionerName;
	}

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

	public String getInputPhoto() {
		return inputPhoto;
	}

	public void setInputPhoto(String inputPhoto) {
		this.inputPhoto = inputPhoto;
	}

	public String getAadhaarPhoto() {
		return aadhaarPhoto;
	}

	public void setAadhaarPhoto(String aadhaarPhoto) {
		this.aadhaarPhoto = aadhaarPhoto;
	}

	public String getDgMatchStatus() {
		return dgMatchStatus;
	}

	public void setDgMatchStatus(String dgMatchStatus) {
		this.dgMatchStatus = dgMatchStatus;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getReMarried() {
		return reMarried;
	}

	public void setReMarried(String reMarried) {
		this.reMarried = reMarried;
	}

	public String getReEmployed() {
		return reEmployed;
	}

	public void setReEmployed(String reEmployed) {
		this.reEmployed = reEmployed;
	}

	public String getOtherPension() {
		return otherPension;
	}

	public void setOtherPension(String otherPension) {
		this.otherPension = otherPension;
	}

	public String getConsent() {
		return consent;
	}

	public void setConsent(String consent) {
		this.consent = consent;
	}

	@Override
	public String toString() {
		return "PensionerRegister [requestId=" + requestId + ", ppoId=" + ppoId + ", bankNumber=" + bankNumber
				+ ", inputPhoto=" + inputPhoto + ", aadhaarPhoto=" + aadhaarPhoto + ", dgMatchStatus=" + dgMatchStatus
				+ ", mobile=" + mobile + ", pensionerName=" + pensionerName + ", reMarried=" + reMarried
				+ ", reEmployed=" + reEmployed + ", otherPension=" + otherPension + ", consent=" + consent + "]";
	}

}
