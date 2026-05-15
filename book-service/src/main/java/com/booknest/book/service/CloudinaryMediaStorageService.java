package com.booknest.book.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryMediaStorageService implements MediaStorageService {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.book-cover-folder:booknest/books}")
    private String bookCoverFolder;

    @Override
    public String uploadBookCover(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select an image file to upload");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image uploads are allowed");
        }

        try {
            // Upload the file to Cloudinary with specified options
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", bookCoverFolder,
                            "resource_type", "image"
                    )
            );
            // Cloudinary returns a map with various details about the uploaded file, including the URL
            Object secureUrl = result.get("secure_url");
            if (secureUrl == null) {
                throw new RuntimeException("Cloudinary did not return an image URL");
            }
            // Return the secure URL of the uploaded image
            return secureUrl.toString();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to upload image to Cloudinary: " + ex.getMessage(), ex);
        }
    }
}