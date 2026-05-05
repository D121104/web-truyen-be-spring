package com.webtruyen.bespring.service.upload;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.webtruyen.bespring.common.exception.AppException;
import com.webtruyen.bespring.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UploadService {

    private final Cloudinary cloudinary;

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
                throw new AppException(ErrorCode.UPLOAD_FAILED);
            }
        }

        return result;
    }
}
