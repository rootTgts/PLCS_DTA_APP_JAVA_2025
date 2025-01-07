package com.wissen.dta.service;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.amazonaws.auth.profile.ProfileCredentialsProvider;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.rekognition.AmazonRekognition;
import com.amazonaws.services.rekognition.AmazonRekognitionClientBuilder;
import com.amazonaws.services.rekognition.model.BoundingBox;
import com.amazonaws.services.rekognition.model.CompareFacesMatch;
import com.amazonaws.services.rekognition.model.CompareFacesRequest;
import com.amazonaws.services.rekognition.model.CompareFacesResult;
import com.amazonaws.services.rekognition.model.ComparedFace;
import com.amazonaws.services.rekognition.model.Image;
import com.amazonaws.util.Base64;
import com.wissen.dta.exception.CustomExceptions;
import com.wissen.dta.service.PhotoMatching;

@Service
public class PhotoMatching {
	private static final Log logger = LogFactory.getLog(PhotoMatching.class.getName());

	@Value("${image.compare.similarity}")
	private float similarity;
	private Float similarityThreshold = similarity;

	Map<String, String> returnValues = new HashMap<>();

	public Map<String, String> compare(String sourceImageData, String targetImageData) throws CustomExceptions {
		AmazonRekognition rekognitionClient = AmazonRekognitionClientBuilder.standard()
				.withCredentials(new ProfileCredentialsProvider()).withRegion(Regions.AP_SOUTH_1).build();

		logger.info("Starting face comparison between source and target images.");

		ByteBuffer sourceImageBytes = null;
		ByteBuffer targetImageBytes = null;

		try {
			sourceImageBytes = ByteBuffer.wrap(Base64.decode(sourceImageData));
			targetImageBytes = ByteBuffer.wrap(Base64.decode(targetImageData));
		} catch (CustomExceptions e) {
			logger.error("Error decoding image data for source or target image.", e);
			 throw new CustomExceptions("Invalid image data: Unable to decode Base64 string.");
		}

		Image source = new Image().withBytes(sourceImageBytes);
		Image target = new Image().withBytes(targetImageBytes);
		CompareFacesRequest request = new CompareFacesRequest().withSourceImage(source).withTargetImage(target)
				.withSimilarityThreshold(similarityThreshold);

		try {
			CompareFacesResult compareFacesResult = rekognitionClient.compareFaces(request);
			List<CompareFacesMatch> faceMatches = compareFacesResult.getFaceMatches();

			if (faceMatches.isEmpty()) {
				logger.warn("No matching faces found between source and target images.");
			} else {
				logger.info("Found " + faceMatches.size() + " matching faces.");
				for (CompareFacesMatch match : faceMatches) {
					ComparedFace face = match.getFace();
					BoundingBox position = face.getBoundingBox();
					Float matchSimilarity = match.getSimilarity();
					String confidence = face.getConfidence().toString();

					logger.info("Face at position (Left: " + position.getLeft() + ", Top: " + position.getTop()
							+ ") matches with " + confidence + "% confidence.");
					logger.info("Similarity score: " + matchSimilarity);

					returnValues.put("confidence", confidence);
					returnValues.put("similarity", String.valueOf(matchSimilarity));
				}
			}

			List<ComparedFace> unmatchedFaces = compareFacesResult.getUnmatchedFaces();
			if (!unmatchedFaces.isEmpty()) {
				logger.warn("Found " + unmatchedFaces.size() + " unmatched faces.");
			}

		} catch (Exception e) {
			logger.error("Error during face comparison using Amazon Rekognition.", e);
			throw new RuntimeException("Error during face comparison", e);
		}

		return returnValues;
	}
}
