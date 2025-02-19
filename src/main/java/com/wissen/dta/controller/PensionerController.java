package com.wissen.dta.controller;

import java.util.HashMap;
import java.util.Map;

import javax.validation.Valid;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wissen.dta.dto.ApiResponse;
import com.wissen.dta.dto.PensionerRegister;
import com.wissen.dta.dto.PensionerRequest;
import com.wissen.dta.dto.StatusRequest;
import com.wissen.dta.exception.CustomExceptions;
import com.wissen.dta.service.PensionerService;

@RestController
@RequestMapping("/api/v1/pensioners")
public class PensionerController {
	@Autowired
	PensionerService service;
	private static final Log logger = LogFactory.getLog(PensionerService.class);

	@PostMapping("/getpensioner")
	public ResponseEntity<ApiResponse> getPensioner(@Valid @RequestBody PensionerRequest request)
			throws CustomExceptions {
		logger.info("Received request to fetch pensioner details for Request ID: {} " + request.getRequestId());
		Map<String, String> data;
		try {
			data = service.getPensioners(request);
		} catch (Exception e) {
			logger.error("Error occurred while fetching pensioner details for Request ID: {} " + request.getRequestId(),
					e);
			throw new CustomExceptions("An unexpected error occurred while fetching pensioner details.");
		}
		ApiResponse response;
		if (!data.get("status").equalsIgnoreCase("true")) {
			logger.warn("No pensioner data found for Request ID: {} " + request.getRequestId());
			response = new ApiResponse(request.getRequestId(), "EXPECTATION_FAILED", "Pensioner details failed", data);
		} else {
			logger.info("Pensioner details retrieved successfully for Request ID: {}" + request.getRequestId());
			response = new ApiResponse(request.getRequestId(), "OK", "Pensioner details retrieved successfully", data);
		}
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("/register")
	public ResponseEntity<ApiResponse> registerPensioner(@Valid @RequestBody PensionerRegister request)
			throws CustomExceptions {

		logger.info("Received request to Register pensioner details for Request ID: {} " + request.getRequestId());
		Map<String, String> data = null;
		try {
			data = service.PensionerRegister(request);
		} catch (Exception e) {
			logger.error(
					"Error occurred while Registerring pensioner details for Request ID: {} " + request.getRequestId(),
					e);
			throw new CustomExceptions("An unexpected error occurred while registering pensioner details.");
		}
		ApiResponse response;
		if (!data.get("PhotoMatchStatus").equalsIgnoreCase("Matched")) {
			logger.warn("Photo match status is not 'Matched' for Request ID: {} " + request.getRequestId());
			response = new ApiResponse(request.getRequestId(), "EXPECTATION_FAILED", "UnSuccessful", data);
		} else {
			logger.info("Pensioner registration successful for Request ID: {}" + request.getRequestId());
			response = new ApiResponse(request.getRequestId(), "OK", "Successful", data);
		}

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("/StatusCheck")
	public ResponseEntity<?> CheckPensionerStatus(@RequestBody @Valid StatusRequest request) {
		Map<String, String> resp = service.checkStatus(request);
		ApiResponse apiResponse = new ApiResponse(request.getRequestId(), "OK", "successful", resp);
		return ResponseEntity.status(HttpStatus.OK).body(apiResponse);

	}

	@PostMapping("/GetReceipt")
	public ResponseEntity<Map<String, Object>> getDocument(@RequestBody @Valid Map<String,String> request) {
		// Create the response data
		Map<String, String> data = service.getDocumentDetails(request);

		Map<String, Object> response = new HashMap<>();
		response.put("status", "OK");
		response.put("message", "Successful");
		response.put("data", data);

		// Return the response
		return ResponseEntity.ok(response);
	}

}
