package com.example.test_cloudinary.clients;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Component
public class CloudinaryClient {

    @Autowired
    private Cloudinary cloudinary;


    public Map upload(MultipartFile file) throws IOException {
        return cloudinary.uploader()
                .upload(
                        file.getBytes(),
                        ObjectUtils.emptyMap()
                );

    }

    public Map delete(String publicId) throws IOException {
        return cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }

}
