package com.webtruyen.bespring.service.upload;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class UploadService {

    private final Cloudinary cloudinary;

    public UploadService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public List<String> uploadImages(MultipartFile[] files) {
        List<String> result = new ArrayList<>();

        if (files == null || files.length == 0) {
            return result;
        }

        for (MultipartFile file : files) {
            try {
                Map<?, ?> response = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "web_truyen")
                );
                Object secureUrl = response.get("secure_url");
                if (secureUrl != null) {
                    result.add(secureUrl.toString());
                }
            } catch (Exception e) {
                throw new RuntimeException("Upload failed: " + e.getMessage(), e);
            }
        }

        return result;
    }
}
