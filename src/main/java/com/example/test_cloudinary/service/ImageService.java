package com.example.test_cloudinary.service;

import com.example.test_cloudinary.dto.request.ImageRequestDto;
import com.example.test_cloudinary.dto.response.ImageResponseDto;

import java.io.IOException;
import java.util.List;

public interface ImageService {

    List<ImageResponseDto> getAllImages();

    ImageResponseDto getImageById(Long id);

    ImageResponseDto uploadImage(ImageRequestDto requestDto) throws IOException;

    ImageResponseDto updateImage(Long id, ImageRequestDto requestDto) throws IOException;

    void deleteImage(Long id) throws IOException;

}
