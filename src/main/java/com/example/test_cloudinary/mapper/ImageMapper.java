package com.example.test_cloudinary.mapper;

import com.example.test_cloudinary.dto.response.ImageResponseDto;
import com.example.test_cloudinary.entity.ImageEntity;
import org.springframework.stereotype.Component;

@Component
public class ImageMapper {

    public ImageResponseDto toResponseDto(ImageEntity entity){

        if (entity == null) {
            return null;
        }

        ImageResponseDto dto = new ImageResponseDto();

        dto.setId(entity.getId());

        dto.setImageName(entity.getImageName());

        dto.setImageUrl(entity.getImageUrl());

        dto.setUploadAt(entity.getUploadAt());

        dto.setUpdateAt(entity.getUpdateAt());

        return dto;
    }

}
