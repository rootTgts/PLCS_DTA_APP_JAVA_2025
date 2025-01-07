package com.wissen.dta.utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;

import javax.imageio.ImageIO;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.commons.lang3.StringUtils;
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
            String imageUploadDirLocation = assetsBasePath +"/InputImages"+ File.separator + "images" + File.separator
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
            String imageUploadDirLocation = assetsBasePath+"/AadhaarImage" + File.separator + "images" + File.separator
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
}
