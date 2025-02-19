package com.wissen.dta.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

public class IfmisResponse {

	@JsonProperty("ppo_id")
	private String ppoId;

	@JsonProperty("ppo_no")
	private String ppoNo;

	@JsonProperty("ppo_name")
	private String ppoName;

	@JsonProperty("pension_type")
	private String pensionType;

	@JsonProperty("spouse")
	private String spouse;

	@JsonProperty("add1")
	private String add1;

	@JsonProperty("add2")
	private String add2;

	@JsonProperty("add3")
	private String add3;

	@JsonProperty("phone")
	private String phone;

	@JsonProperty("mail")
	private String mail;

	@JsonProperty("aadharno")
	private String aadharNo;

	@JsonProperty("panno")
	private String panNo;

	@JsonProperty("sp_dob")
	private LocalDate spDob;

	@JsonProperty("sp_dod")
	private LocalDate spDod;

	@JsonProperty("fp_dob")
	private LocalDate fpDob;

	@JsonProperty("bank_accno")
	private String bankAccno;

	@JsonProperty("net_amt")
	private Double netAmt;

	@JsonProperty("district")
	private String district;

	@JsonProperty("sto")
	private String sto;

	@JsonProperty("stocode")
	private String stocode;

	private String photoAvailable;

	public String getStocode() {
		return stocode;
	}

	public void setStocode(String stocode) {
		this.stocode = stocode;
	}

	public String getPhotoAvailable() {
		return photoAvailable;
	}

	public void setPhotoAvailable(String photoAvailable) {
		this.photoAvailable = photoAvailable;
	}

	public String getPpoId() {
		return ppoId;
	}

	public void setPpoId(String ppoId) {
		this.ppoId = ppoId;
	}

	public String getPpoNo() {
		return ppoNo;
	}

	public void setPpoNo(String ppoNo) {
		this.ppoNo = ppoNo;
	}

	public String getPpoName() {
		return ppoName;
	}

	public void setPpoName(String ppoName) {
		this.ppoName = ppoName;
	}

	public String getPensionType() {
		return pensionType;
	}

	public void setPensionType(String pensionType) {
		this.pensionType = pensionType;
	}

	public String getSpouse() {
		return spouse;
	}

	public void setSpouse(String spouse) {
		this.spouse = spouse;
	}

	public String getAdd1() {
		return add1;
	}

	public void setAdd1(String add1) {
		this.add1 = add1;
	}

	public String getAdd2() {
		return add2;
	}

	public void setAdd2(String add2) {
		this.add2 = add2;
	}

	public String getAdd3() {
		return add3;
	}

	public void setAdd3(String add3) {
		this.add3 = add3;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getMail() {
		return mail;
	}

	public void setMail(String mail) {
		this.mail = mail;
	}

	public String getAadharNo() {
		return aadharNo;
	}

	public void setAadharNo(String aadharNo) {
		this.aadharNo = aadharNo;
	}

	public String getPanNo() {
		return panNo;
	}

	public void setPanNo(String panNo) {
		this.panNo = panNo;
	}

	public LocalDate getSpDob() {
		return spDob;
	}

	public void setSpDob(LocalDate spDob) {
		this.spDob = spDob;
	}

	public LocalDate getSpDod() {
		return spDod;
	}

	public void setSpDod(LocalDate spDod) {
		this.spDod = spDod;
	}

	public LocalDate getFpDob() {
		return fpDob;
	}

	public void setFpDob(LocalDate fpDob) {
		this.fpDob = fpDob;
	}

	public String getBankAccno() {
		return bankAccno;
	}

	public void setBankAccno(String bankAccno) {
		this.bankAccno = bankAccno;
	}

	public Double getNetAmt() {
		return netAmt;
	}

	public void setNetAmt(Double netAmt) {
		this.netAmt = netAmt;
	}

	public String getDistrict() {
		return district;
	}

	public void setDistrict(String district) {
		this.district = district;
	}

	public String getSto() {
		return sto;
	}

	public void setSto(String sto) {
		this.sto = sto;
	}

	@Override
	public String toString() {
		return "IfmisResponse [ppoId=" + ppoId + ", ppoNo=" + ppoNo + ", ppoName=" + ppoName + ", pensionType="
				+ pensionType + ", spouse=" + spouse + ", add1=" + add1 + ", add2=" + add2 + ", add3=" + add3
				+ ", phone=" + phone + ", mail=" + mail + ", aadharNo=" + aadharNo + ", panNo=" + panNo + ", spDob="
				+ spDob + ", spDod=" + spDod + ", fpDob=" + fpDob + ", bankAccno=" + bankAccno + ", netAmt=" + netAmt
				+ ", district=" + district + ", sto=" + sto + "]";
	}

}
