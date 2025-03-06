package com.wissen.dta.utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;

import javax.imageio.ImageIO;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Utils {

	private static final Log logger = LogFactory.getLog(Utils.class);

	@Value("${assets.base.path}")
	private String assetsBasePath;

	public boolean createInputImage(String uuid, String imageData, String fileName) {
		if (StringUtils.isBlank(uuid) || StringUtils.isBlank(imageData) || StringUtils.isBlank(fileName)) {
			logger.error("Invalid input: UUID, imageData, or fileName is null/empty.");
			return false;
		}

		try {
			// Split UUID and construct directory path
			String[] ids = StringUtils.split(uuid, "-");
			String imageUploadDirLocation = assetsBasePath + "/InputImages" + File.separator + "images" + File.separator
					+ StringUtils.join(ids, File.separator);

			// Create directory if not exists
			boolean isDirectoryCreated = createDirectory(imageUploadDirLocation);
			if (!isDirectoryCreated) {
				logger.error("Failed to create directory: " + imageUploadDirLocation);
				return false;
			}

			// Convert Base64 and save image
			File imageFile = new File(imageUploadDirLocation + File.separator + fileName + ".png");
			convertBase64ToImage(imageData, "png", imageFile);
			logger.info("Image created successfully at: " + imageFile.getAbsolutePath());
			return true;
		} catch (Exception e) {
			logger.error("Error creating image for UUID: " + uuid, e);
			return false;
		}
	}

	public boolean createAadhaarImage(String uuid, String imageData, String fileName) {
		if (StringUtils.isBlank(uuid) || StringUtils.isBlank(imageData) || StringUtils.isBlank(fileName)) {
			logger.error("Invalid input: UUID, imageData, or fileName is null/empty.");
			return false;
		}

		try {
			// Split UUID and construct directory path
			String[] ids = StringUtils.split(uuid, "-");
			String imageUploadDirLocation = assetsBasePath + "/AadhaarImage" + File.separator + "images"
					+ File.separator + StringUtils.join(ids, File.separator);

			// Create directory if not exists
			boolean isDirectoryCreated = createDirectory(imageUploadDirLocation);
			if (!isDirectoryCreated) {
				logger.error("Failed to create directory: " + imageUploadDirLocation);
				return false;
			}

			// Convert Base64 and save image
			File imageFile = new File(imageUploadDirLocation + File.separator + fileName + ".png");
			convertBase64ToImage(imageData, "png", imageFile);
			logger.info("Image created successfully at: " + imageFile.getAbsolutePath());
			return true;
		} catch (Exception e) {
			logger.error("Error creating image for UUID: " + uuid, e);
			return false;
		}
	}

	public void convertBase64ToImage(String base64String, String imageType, File imageFile) throws IOException {
		byte[] imgBytes = Base64.getDecoder().decode(base64String);
		BufferedImage img = ImageIO.read(new ByteArrayInputStream(imgBytes));

		if (img == null) {
			throw new IOException("Decoded Base64 data is not a valid image.");
		}

		ImageIO.write(img, imageType, imageFile);
		logger.info("Image written to file: " + imageFile.getAbsolutePath());
	}

	public boolean createDirectory(String directoryName) {
		File file = new File(directoryName);
		if (!file.exists()) {
			return file.mkdirs();
		}
		return true;
	}

	public String getImageByUuid(String uuid, String ppoId) {
		String path = assetsBasePath + "/InputImages/images/" + uuid.replace("-", "/") + "/" + ppoId + ".png";
		logger.info("Attempting to retrieve image from path: " + path); // Log the path being accessed

		File imageFile = new File(path);

		if (!imageFile.exists()) {
			String errorMessage = "Image file not found at path: " + path;
			logger.error(errorMessage);
			return null;
		//	throw new RuntimeException(errorMessage); // You can handle the exception as per your logic
		}

		byte[] imageBytes = null;
		try {
			imageBytes = Files.readAllBytes(imageFile.toPath());
			logger.info("Successfully read the image file from path: " + path);
		} catch (IOException e) {
			String errorMessage = "Error reading image file from path: " + path;
			logger.error(errorMessage, e);
			throw new RuntimeException(errorMessage, e);
		}

		String encodedImage = null;
		try {
			encodedImage = Base64.getEncoder().encodeToString(imageBytes);
			logger.info("Successfully encoded the image for Pensioner ID: " + ppoId);
		} catch (Exception e) {
			String errorMessage = "Error encoding image to Base64 for Pensioner ID: " + ppoId;
			logger.error(errorMessage, e);
			throw new RuntimeException(errorMessage, e);
		}
		return encodedImage;
	}

	public String GenerateDateFormat(String dateTime) {
		if (dateTime == null || dateTime.isEmpty()) {
			throw new IllegalArgumentException("Invalid dateTime: null or empty");
		}

		// Formatter for the desired output
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

		try {
			// Input formatter with full milliseconds
			DateTimeFormatter inputFormatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
			return LocalDateTime.parse(padMilliseconds(dateTime), inputFormatter1).format(outputFormatter);
		} catch (DateTimeParseException e1) {
			try {
				// Input formatter with ISO-8601 format
				DateTimeFormatter inputFormatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");
				return LocalDateTime.parse(padMilliseconds(dateTime), inputFormatter2).format(outputFormatter);
			} catch (DateTimeParseException e2) {
				throw new IllegalArgumentException("Unsupported date format: " + dateTime);
			}
		}
	}

	private String padMilliseconds(String dateTime) {
		if (dateTime.contains(".")) {
			String[] parts = dateTime.split("\\.");
			if (parts[1].length() < 3) {
				return parts[0] + "." + String.format("%-3s", parts[1]).replace(' ', '0'); // Pad with zeros
			}
		}
		return dateTime;
	}
	public String generateDateFormat(Timestamp dateTime) {
		// Convert Timestamp to LocalDateTime
		LocalDateTime localDateTime = dateTime.toLocalDateTime();

		// Formatter for the desired output
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

		// Format and return the date
		return localDateTime.format(outputFormatter);
	}
	  public static String localDateTimeToDateTimeWithSlash(LocalDateTime localDateTime) {
	        return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").format(localDateTime);
	    }
}
