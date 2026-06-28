package com.example.test_cloudinary.service.impl;

import com.example.test_cloudinary.clients.CloudinaryClient;
import com.example.test_cloudinary.dto.request.ImageRequestDto;
import com.example.test_cloudinary.dto.response.ImageResponseDto;
import com.example.test_cloudinary.entity.ImageEntity;
import com.example.test_cloudinary.mapper.ImageMapper;
import com.example.test_cloudinary.repo.ImageRepository;
import com.example.test_cloudinary.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ImageServiceImpl implements ImageService {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private CloudinaryClient cloudinaryClient;

    @Autowired
    private ImageMapper imageMapper;

    @Override
    public List<ImageResponseDto> getAllImages() {
        return imageRepository.findAll()
                .stream()
                .map(imageMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public ImageResponseDto getImageById(Long id) {
        ImageEntity image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + id));
        return imageMapper.toResponseDto(image);
    }

    @Override
    public ImageResponseDto uploadImage(ImageRequestDto requestDto) throws IOException {
        if (requestDto.getFile() == null || requestDto.getFile().isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        Map uploadResult = cloudinaryClient.upload(requestDto.getFile());
        String url = (String) uploadResult.get("url");
        String publicId = (String) uploadResult.get("public_id");

        String name = requestDto.getImageName();
        if (name == null || name.isBlank()) {
            name = requestDto.getFile().getOriginalFilename();
        }

        ImageEntity image = new ImageEntity();
        image.setImageName(name);
        image.setImageUrl(url);
        image.setPublicId(publicId);

        ImageEntity savedImage = imageRepository.save(image);
        return imageMapper.toResponseDto(savedImage);
    }

    @Override
    public ImageResponseDto updateImage(Long id, ImageRequestDto requestDto) throws IOException {
        ImageEntity image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + id));

        if (requestDto.getFile() != null && !requestDto.getFile().isEmpty()) {
            // Upload new image to Cloudinary
            Map uploadResult = cloudinaryClient.upload(requestDto.getFile());
            String newUrl = (String) uploadResult.get("url");
            String newPublicId = (String) uploadResult.get("public_id");

            // Delete old image from Cloudinary
            if (image.getPublicId() != null) {
                cloudinaryClient.delete(image.getPublicId());
            }

            image.setImageUrl(newUrl);
            image.setPublicId(newPublicId);
        }

        if (requestDto.getImageName() != null && !requestDto.getImageName().isBlank()) {
            image.setImageName(requestDto.getImageName());
        } else if (requestDto.getFile() != null && !requestDto.getFile().isEmpty()) {
            image.setImageName(requestDto.getFile().getOriginalFilename());
        }

        ImageEntity updatedImage = imageRepository.save(image);
        return imageMapper.toResponseDto(updatedImage);
    }

    @Override
    public void deleteImage(Long id) throws IOException {
        ImageEntity image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + id));

        if (image.getPublicId() != null) {
            cloudinaryClient.delete(image.getPublicId());
        }

        imageRepository.delete(image);
    }
}
