package com.wissen.dta.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import javax.validation.Valid;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import com.wissen.dta.dto.AuthPensionerReq;
import com.wissen.dta.dto.AuthPensionerRes;
import com.wissen.dta.dto.DtaResponseJson;
import com.wissen.dta.dto.IfmisResponse;
import com.wissen.dta.dto.PensionerRegister;
import com.wissen.dta.dto.PensionerRequest;
import com.wissen.dta.dto.StatusRequest;
import com.wissen.dta.dto.StoDetails;
import com.wissen.dta.entity.DtaRegistration;
import com.wissen.dta.entity.StatusCheck;
import com.wissen.dta.exception.CustomExceptions;
import com.wissen.dta.repository.DtaRegistrationRepo;
import com.wissen.dta.repository.StatusEntityRepository;
import com.wissen.dta.repository.TappRepository;
import com.wissen.dta.utils.Utils;

@Service
public class PensionerService {

	private static final Log logger = LogFactory.getLog(PensionerService.class);
	@Autowired
	private PhotoMatching photoMatching;
	@Autowired
	RestTemplate restTemplate;
	@Autowired
	private Utils utils;
	@Autowired
	DtaRegistrationRepo registrationRepo;

	@Autowired
	TappRepository TAppRepository;

	@Value("${ifmis.url}")
	String clientURL;

	@Value("${imageBasePath}")
	String imageBasePath;

	@Value("${token}")
	String token;

	@Autowired
	StatusEntityRepository repo;

	private ResponseEntity<DtaResponseJson> getPensionersData(PensionerRequest request) throws CustomExceptions {
		// Validate input
		if (request == null) {
			logger.error("PensionerRequest is null.");
			throw new IllegalArgumentException("PensionerRequest cannot be null");
		}

		StringBuilder urlBuilder = new StringBuilder(clientURL).append("get_pensioner_details");
		if (!StringUtils.isEmpty(request.getPpoId())) {
			urlBuilder.append("?ppo_id=").append(request.getPpoId());
		} else if (!StringUtils.isEmpty(request.getBankNumber())) {
			urlBuilder.append("?bank_accno=").append(request.getBankNumber());
		} else {
			logger.error("Neither PPO ID nor Bank Number is provided in the request.");
			throw new CustomExceptions("Either PPO ID or Bank Number must be provided.");
		}

		String finalUrl = urlBuilder.toString();
		logger.info("Constructed URL for fetching pensioner details: {} " + finalUrl);

		// Set headers
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.add("JWT-AuthToken", token);

		HttpEntity<String> entity = new HttpEntity<>(headers);

		try {
			// Make the REST call
			logger.info("Calling external service to fetch pensioner details.");
			@SuppressWarnings("rawtypes")
			ResponseEntity<DtaResponseJson> responseEntity = restTemplate.exchange(finalUrl, HttpMethod.GET, entity,
					DtaResponseJson.class);

			if (responseEntity.getBody() != null) {
				logger.info("Successfully fetched pensioner details. Status: {} " + responseEntity.getBody());
			} else {
				logger.warn("Received empty body while fetching pensioner details.");
			}

			return responseEntity;

		} catch (Exception ex) {

			logger.error("Unexpected error occurred while fetching pensioner details.", ex);
			throw new CustomExceptions("An unexpected error occurred. Please contact the administrator.");
		}
	}

	public Map<String, String> getPensioners(PensionerRequest request) {
		logger.info("Processing getPensioners request for Request ID: {} " + request.getRequestId());

		DtaRegistration entity = new DtaRegistration();
		Map<String, String> data = new LinkedHashMap<>();

		List<DtaRegistration> res = registrationRepo.findByPpoId(request.getPpoId());

		if (res.size() >= 1) {
			logger.info("Already Avaiable in Database with this " + request.getPpoId());
			data.put("status", "false");
			data.put("message", "Live Certificate already submitted");
			return data;
		}

		try {
			@SuppressWarnings("rawtypes")
			ResponseEntity<DtaResponseJson> response = getPensionersData(request);

			Boolean status = response.getBody().getStatus();
			if (Boolean.TRUE.equals(status)) {
				IfmisResponse pensionarData = response.getBody().getData();

				if (pensionarData != null) {

					String departmentPhoto = getPensionerImageAsBase64(request.getPpoId());

					BeanUtils.copyProperties(pensionarData, entity);
					if (pensionarData.getAadharNo() == null || StringUtils.isEmpty(pensionarData.getAadharNo())) {
						data.put("message",
								"Your Aadhaar number is not available in your pension records. Please contact your Pension Authority to update your Aadhaar number in the records.");
						data.put("status", false + "");
						logger.info(
								" Aadhaar Number is not available for this Request ID: {} " + request.getRequestId());
					} else {

						if (StringUtils.isEmpty(departmentPhoto)) {
							data.put("photoAvailable", "N");

						} else {
							data.put("photoAvailable", "Y");
							data.put("comparePhoto", departmentPhoto);
						}
						data.put("bankAccountNo", pensionarData.getBankAccno());
						data.put("pensionerName", pensionarData.getPpoName());
						data.put("ppoId", pensionarData.getPpoId());
						data.put("aadhaarNo", pensionarData.getAadharNo());
						data.put("pensionerType", pensionarData.getPensionType());
						data.put("status", response.getBody().getStatus() + "");
						data.put("message", response.getBody().getMessage());
						entity.setMessage(response.getBody().getMessage());
						entity.setBankAccountNo(pensionarData.getBankAccno());
					}
				} else {
					data.put("message", response.getBody().getMessage());
					data.put("status", String.valueOf(response.getBody().getStatus()));
				}

			} else {
				logger.warn(
						"Failed to retrieve pensioner data for Request ID: {}. Message: {} " + request.getRequestId());
				data.put("message", response.getBody().getMessage());
				data.put("status", String.valueOf(response.getBody().getStatus()));
				entity.setMessage(response.getBody().getMessage());
			}
			entity.setPpoId(request.getPpoId());
			entity.setRequestId(request.getRequestId());
			entity.setStage("Stage1");
			registrationRepo.save(entity);
		} catch (Exception e) {
			logger.error("Error occurred while fetching pensioner data for Request ID: {} " + request.getRequestId(),
					e);

			data.put("message", "Unable to process the request. Please try again later.");
			data.put("status", "false");
			// throw new CustomExceptions("Unable to process the request. Please try again
			// later.");

		}
		return data;

	}

	public Map<String, String> PensionerRegister(PensionerRegister request) {
		Map<String, String> responseMatch;
		Map<String, String> resultMap = new LinkedHashMap<>();
		Random random = new Random();
		Optional<DtaRegistration> entity = registrationRepo.findByRequestId(request.getRequestId());
		if (!entity.isPresent()) {
			return resultMap;
		} else {

			logger.info("Starting pensioner registration process for PPO ID: {} " + request.getPpoId());

			// Step 1: Perform Photo Matching
			try {
				responseMatch = photoMatching.compare(request.getInputPhoto(), request.getAadhaarPhoto());
				logger.info("Photo comparison successful for PPO ID: {}. Similarity: {} " + request.getPpoId() + " and "
						+ responseMatch.get("similarity"));
			} catch (CustomExceptions ex) {
				logger.error("Error during photo matching for PPO ID: {}" + request.getPpoId(), ex);
				throw new CustomExceptions("Internal AWS Error. Please contact Administrator or verify image format.");
			}

			// Step 2: Generate UUIDs for input and Aadhaar photos
			String inputPhotoUUID = UUID.randomUUID().toString();
			String aadhaarPhotoUUID = UUID.randomUUID().toString();
			entity.get().setInputPhotoUUID(inputPhotoUUID);
			entity.get().setTargetPhotoUUID(aadhaarPhotoUUID);
			logger.info("Generated UUIDs for photos - Input Photo: {}, Aadhaar Photo: {} " + inputPhotoUUID + " and "
					+ aadhaarPhotoUUID);

			// Step 3: Save images
			utils.createInputImage(inputPhotoUUID, request.getInputPhoto(), request.getPpoId());
			utils.createAadhaarImage(aadhaarPhotoUUID, request.getAadhaarPhoto(), request.getPpoId());
			logger.info("Images saved successfully for PPO ID: {} " + request.getPpoId());

			// Step 4: Determine photo match score
			String similarityPercentage = responseMatch.get("similarity");
			int matchScore = (int) Double.parseDouble(similarityPercentage);

			logger.info("Match score for PPO ID {}: {}" + request.getPpoId() + " and " + matchScore);

			if (matchScore > 80) {
				logger.info("Photo match successful for PPO ID: {}" + request.getPpoId());

				// Populate successful response data
				resultMap.put("overAllStatus", "Successful");
				resultMap.put("PhotoMatchStatus", "Matched");
				resultMap.put("dgMatchStatus", request.getDgMatchStatus());
				resultMap.put("inputPhoto", request.getInputPhoto());
				resultMap.put("departmentPhoto", request.getAadhaarPhoto());
				resultMap.put("status", "Registered");
				resultMap.put("ppoId", request.getPpoId());
				resultMap.put("pensionerName", request.getPensionerName());
				resultMap.put("bankAccountNo", request.getBankNumber());
				entity.get().setPhotoMatchPercentage(matchScore + "");
				entity.get().setDgMatchStatus(request.getDgMatchStatus());
				entity.get().setPhotoMatchStatus("Matched");
				entity.get().setRequestId(request.getRequestId());

				// Add current authentication date
				String authDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
				resultMap.put("currentAuthenticationDate", authDate);

				// Step 5: Generate acknowledgment number
				String applicationNumber = request.getPpoId() + "/" + String.format("%04d", random.nextInt(10000)) + "/"
						+ authDate.substring(authDate.length() - 2);
				entity.get().setApplicationNumber(applicationNumber);
				logger.info("Generated acknowledgment number: {}" + applicationNumber);
				resultMap.put("acknowledgeMentNumber", applicationNumber);

				// Step 6: check App User
				// String appFlag = isAlreadyExistApp(request.getPpoId()) + "";

				String appFlag = "";

				if (request.getReMarried().equalsIgnoreCase("No") && request.getOtherPension().equalsIgnoreCase("No")
						&& request.getReEmployed().equalsIgnoreCase("No")
						&& request.getConsent().equalsIgnoreCase("Y")) {
					appFlag = "true";
				} else {
					appFlag = "false";
				}

				 resultMap.put("isExistUserInApp", appFlag);
				// entity.get().setIsExistUserInApp(appFlag);

				// Step 7: Authenticate Pensioner
				AuthPensionerReq authRequest = new AuthPensionerReq();
				authRequest.setPpo_id(request.getPpoId());
				authRequest.setAcknowledgeNo(applicationNumber);
				authRequest.setAuthorizationDate(authDate);

//				logger.info("Authentication response: {}" + ifmsResponse.getMessage());
//				entity.get().setMessage(ifmsResponse.getMessage());
//				entity.get().setIfmisStatus(ifmsResponse.getStatus());
//				resultMap.put("message", ifmsResponse.getMessage());

				if (appFlag.equalsIgnoreCase("true")) {
					logger.info("Pensioner registration process completed for PPO ID: {} " + request.getPpoId());
					AuthPensionerRes ifmsResponse = authenticatePensioner(authRequest);
					entity.get().setMessage(ifmsResponse.getMessage());
					entity.get().setIfmisStatus(ifmsResponse.getStatus());
					resultMap.put("message", ifmsResponse.getMessage());
					entity.get().setStatus("Completed");
					logger.info("Pensioner registration Completed Because validation correct " + request.getPpoId());
				} else {
					logger.info("Pensioner registration Not Completed Because validation in-correct  {} "
							+ request.getPpoId());
					entity.get().setStatus("Registerd");
				}

			} else {
				logger.warn("Photo match failed for PPO ID: {}. Match score: {}" + request.getPpoId() + " and "
						+ matchScore);

				// Populate failure response data
				resultMap.put("PhotoMatchStatus", "Photo Not Matched");
				resultMap.put("dgMatchStatus", request.getDgMatchStatus());
			}
		}
		entity.get().setStage("Stage2");
		entity.get().setReMarried(request.getReMarried());
		entity.get().setReEmployed(request.getReEmployed());
		entity.get().setOtherPension(request.getOtherPension());
		entity.get().setConsent(request.getConsent());

		logger.info("Pensioner registration process completed for PPO ID: {} " + request.getPpoId());
		registrationRepo.save(entity.get());
		return resultMap;
	}

//	private boolean isAlreadyExistApp(String ppoId) {
//
//		logger.info("Pensioner ID checking in DTA Table if alredy exist User on it " + ppoId);
//		String app_Id = TAppRepository.isAlreadyExistsByPpoId(ppoId);
//		if (app_Id == null && StringUtils.isEmpty(app_Id)) {
//			logger.info("Pensioner Not Exists " + ppoId);
//			return false;
//		}
//		logger.info("Pensioner Exists " + ppoId);
//		return true;
//
//	}

	private AuthPensionerRes authenticatePensioner(AuthPensionerReq authRequest) {
		String finalUrl = clientURL + "authenticate_pensioner_details";
		logger.info("Final URL for authentication: {} " + finalUrl);

		// Set HTTP headers
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.add("JWT-AuthToken", token);

		// Prepare the request
		HttpEntity<AuthPensionerReq> requestEntity = new HttpEntity<>(authRequest, headers);
		logger.info("Request Payload: {} " + authRequest);

		// Initialize response
		AuthPensionerRes jsonResponse;

		try {
			// Send the POST request
			jsonResponse = restTemplate.postForObject(finalUrl, requestEntity, AuthPensionerRes.class);
			logger.info("Authentication response received: {}  " + jsonResponse);

		} catch (Exception e) {
			logger.error("Unexpected error occurred during authentication. Message: {} " + e.getMessage(), e);
			throw new CustomExceptions("Authentication failed: An unexpected error occurred.");
		}

		return jsonResponse;
	}

	public Map<String, String> checkStatus(@Valid StatusRequest request) {
		logger.error("Checking Pensioner Status with the  " + request.getRequestId());
		Map<String, String> data = new HashMap<>();
		StatusCheck entity = new StatusCheck();
		String pensionerStatus = null;

		if (request.getType().equalsIgnoreCase("PPO_ID")) {
			entity.setPensionerId(request.getNumber());
			entity.setRequestId(request.getRequestId());
			if (!StringUtils.isEmpty(request.getNumber()) && !request.getNumber().isEmpty()) {

				List<DtaRegistration> res = registrationRepo.findByPpoId(request.getNumber());

				if (res.isEmpty()) {
					data.put("status", "NA");
					data.put("statusDescription", "No Data Avaiable with this PPO ID");
					data.put("reason", "Empty");
					return data;
				}

				// res.get(0).getReMarried().

				boolean appFlag = false;
				if (res.get(0).getReMarried().equalsIgnoreCase("No")
						&& res.get(0).getOtherPension().equalsIgnoreCase("No")
						&& res.get(0).getReEmployed().equalsIgnoreCase("No")
						&& res.get(0).getConsent().equalsIgnoreCase("Y")) {
					appFlag = true;
				} else {
					appFlag = false;
				}

				// isAlreadyExistApp(request.getNumber());
				DtaRegistration result = null;
				if (res.size() != 0 && appFlag) {

					// result = registrationRepo.findByPpoIdAndIfmisStatus(request.getNumber());
					result = registrationRepo.findByPpoIdAndIfmisStatus(request.getNumber());

//					if (result.getIfmisStatus() == null) {
//						boolean ifmisStatus = this.TAppRepository.isTrueInIfmsStatusDataByPpoId(request.getNumber());
//						logger.error("Available data in IFIMS STATUS DATA Table   " + request.getRequestId());
//						result.setIfmisStatus(ifmisStatus + "");
//					}

					if (result.getIfmisStatus() == null || result.getIfmisStatus().equalsIgnoreCase("false")) {
						entity.setReason("Already Submitted in IFMIS");
						entity.setStatus("Registered");
						entity.setIsOldUser(appFlag + "");
						// data.put("submitDate", "");
						data.put("status", "R");
						data.put("statusDescription", "Registered");
						data.put("reason", "Already Submitted in IFMIS");
						entity.setPensionerId(request.getNumber());
						repo.save(entity);
						return data;
					}

					if (result != null) {
						data.put("submitDate", utils.localDateTimeToDateTimeWithSlash(result.getCreatedTime()));
						data.put("status", "A");
						data.put("statusDescription", "Approved");
						data.put("reason",
								"Photographs and Demographic Data is Approved with information available in the Records");
						// statusEntity.setApprovedTime(approvedTime);
//						statusEntity.setReason(
//								"Photographs and Demographic Data is Approved with information available in the Records");
//						statusEntity.setStatusDescription("Approved");
//						statusEntity.setStatus("A");

						entity.setReason(
								"Photographs and Demographic Data is Approved with information available in the Records");
						entity.setStatus("Approved");
						entity.setIsOldUser(appFlag + "");
						entity.setPensionerId(request.getNumber());
						repo.save(entity);
						return data;
					}

					// pensionerStatus = "Completed";
				} else {

					String stoStatus = TAppRepository.checkStoStatusByPpoId(request.getNumber());
					result = registrationRepo.findByPpoIdAndIfmisStatus(request.getNumber());

//					if (result.getIfmisStatus() == null) {
//						boolean ifmisStatus = this.TAppRepository.isTrueInIfmsStatusDataByPpoId(request.getNumber());
//						logger.error("Available data in IFIMS STATUS DATA Table   " + request.getRequestId());
//						result.setIfmisStatus(ifmisStatus + "");
//					}

					if ("false".equalsIgnoreCase(result.getIfmisStatus())) {
						entity.setReason("Already Submitted in IFMIS");
						entity.setStatus("Registered");
						entity.setIsOldUser(appFlag + "");
						// data.put("submitDate", "");
						data.put("status", "R");
						data.put("statusDescription", "Registered");
						data.put("reason", "Already Submitted in IFMIS");
						entity.setPensionerId(request.getNumber());
						repo.save(entity);
						return data;
					}

					if ("Rejected".equalsIgnoreCase(stoStatus)) {

						entity.setReason("Rejected by Approver");
						entity.setStatus("Rejected");
						entity.setIsOldUser(appFlag + "");
						data.put("status", "R");
						data.put("statusDescription", "Rejected");
						data.put("reason", "Rejected by Approver");
						entity.setPensionerId(request.getNumber());
						repo.save(entity);
						return data;

					} else if ("approved".equalsIgnoreCase(stoStatus)) {
						data.put("submitDate", utils.localDateTimeToDateTimeWithSlash(result.getCreatedTime()));
						data.put("status", "A");
						data.put("statusDescription", "Approved");
						data.put("reason",
								"Photographs and Demographic Data is Approved with information available in the Records");
						// statusEntity.setApprovedTime(approvedTime);
//						statusEntity.setReason(
//								"Photographs and Demographic Data is Approved with information available in the Records");
//						statusEntity.setStatusDescription("Approved");
//						statusEntity.setStatus("A");

						entity.setReason(
								"Photographs and Demographic Data is Approved with information available in the Records");
						entity.setStatus("Approved");
						entity.setIsOldUser(appFlag + "");
						entity.setPensionerId(request.getNumber());
						repo.save(entity);
						return data;

					} else {

						entity.setReason("Pending for Approval at APPO/ATO/STO");
						entity.setStatus("Registered");
						entity.setIsOldUser(appFlag + "");
						data.put("status", "R");
						data.put("statusDescription", "Registered");
						data.put("reason", "Pending for Approval at APPO/ATO/STO");
						entity.setPensionerId(request.getNumber());
						repo.save(entity);
						return data;
					}
				}
			}
		} else {
			data.put("status", "NA");
			data.put("statusDescription", "Try With Pensioner ID");
			data.put("reason", "Try With Pensioner ID");
		}
		return data;
	}

	private String getPensionerImageAsBase64(String pensionerId) {
		String imagePath = imageBasePath + pensionerId + ".jpg"; // Assuming images are .jpg
		logger.info(
				"Attempting to fetch pensioner image for Pensioner ID: " + pensionerId + " from path: " + imagePath);

		File imageFile = new File(imagePath);
		if (!imageFile.exists()) {
			logger.error("Image not found for Pensioner ID: " + pensionerId);
			// throw new IllegalArgumentException("Image not found for pensionerId: " +
			// pensionerId);
			return null;
		}

		try {
			// Read file into byte array
			byte[] imageBytes = Files.readAllBytes(imageFile.toPath());

			// Encode to Base64
			logger.info("Successfully read and encoded the image for Pensioner ID: " + pensionerId);
			return Base64.getEncoder().encodeToString(imageBytes);
		} catch (IOException e) {
			logger.error("Error reading image file for Pensioner ID: " + pensionerId, e);
			// throw new RuntimeException("Error reading image file: " + e.getMessage(), e);
			return null;
		}
	}

	public Map<String, String> getDocumentDetails(@Valid Map<String, String> request) {

		StatusCheck response = repo.findByPensionerId(request.get("ppoId"));
		List<DtaRegistration> res = registrationRepo.findByPpoId(request.get("ppoId"));
		Map<String, String> data = new HashMap<>();
		if (res.get(0) != null) {
			response.setFileDownload("Y");
			data.put("image", utils.getImageByUuid(res.get(0).getInputPhotoUUID(), request.get("ppoId")));
			data.put("pensionerName", res.get(0).getPpoName());
			data.put("ppoId", res.get(0).getPpoId());
			data.put("referenceNo", res.get(0).getApplicationNumber());
			data.put("submitDate", utils.localDateTimeToDateTimeWithSlash(res.get(0).getCreatedTime()));
			data.put("status", "A");
			response.setFileDownload("Y");
			// boolean appFlag = isAlreadyExistApp(request.get("ppoId"));

//			boolean appFlag;
//			if (res.get(0).getReMarried().equalsIgnoreCase("No") && res.get(0).getOtherPension().equalsIgnoreCase("No")
//					&& res.get(0).getReEmployed().equalsIgnoreCase("No")
//					&& res.get(0).getConsent().equalsIgnoreCase("Y")) {
//				appFlag = true;
//			} else {
//				appFlag = false;
//			}

		//	StoDetails stoStatus = TAppRepository.getStoDetailsByPpoId(request.get("ppoId"));

//			if (StringUtils.isEmpty(stoStatus)) {
//				data.put("status", "R");
//			}else 

//			if (appFlag) {
//				data.put("status", "A");
//			}
//			if ("approved".equalsIgnoreCase(stoStatus.getStatus()) || appFlag) {
//				data.put("status", "A");
//				data.put("submitDate", stoStatus.getCreatedDate());
//				response.setFileDownload("Y");
//			}
			// else {
//				data.put("status", "R");
//			}

			repo.save(response);

		}

		return data;
	}

}
