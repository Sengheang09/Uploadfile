package com.example.test_cloudinary.controller;

import com.example.test_cloudinary.dto.request.ImageRequestDto;
import com.example.test_cloudinary.dto.response.ApiResponseDto;
import com.example.test_cloudinary.dto.response.ImageResponseDto;
import com.example.test_cloudinary.service.ImageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/images")
@CrossOrigin(origins = "*")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDto<ImageResponseDto>> uploadImage(
            @Valid @ModelAttribute ImageRequestDto requestDto,
            HttpServletRequest request
    ) {
        try {
            ImageResponseDto data = toClientResponse(imageService.uploadImage(requestDto), request);
            return ResponseEntity.ok(new ApiResponseDto<>(true, "Image uploaded successfully", data));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(new ApiResponseDto<>(false, "Failed to upload image: " + e.getMessage(), null));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<ImageResponseDto>>> getAllImages(
            HttpServletRequest request
    ) {
        List<ImageResponseDto> data = imageService.getAllImages()
                .stream()
                .map(img -> toClientResponse(img, request))
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponseDto<>(true, "Images fetched successfully", data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<ImageResponseDto>> getImageById(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        try {
            ImageResponseDto data = toClientResponse(imageService.getImageById(id), request);
            return ResponseEntity.ok(new ApiResponseDto<>(true, "Image fetched successfully", data));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ApiResponseDto<>(false, e.getMessage(), null));
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDto<ImageResponseDto>> updateImage(
            @PathVariable Long id,
            @Valid @ModelAttribute ImageRequestDto requestDto,
            HttpServletRequest request
    ) {
        try {
            ImageResponseDto data = toClientResponse(imageService.updateImage(id, requestDto), request);
            return ResponseEntity.ok(new ApiResponseDto<>(true, "Image updated successfully", data));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(new ApiResponseDto<>(false, "Failed to update image: " + e.getMessage(), null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ApiResponseDto<>(false, e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Object>> deleteImage(@PathVariable Long id) {
        try {
            imageService.deleteImage(id);
            return ResponseEntity.ok(new ApiResponseDto<>(true, "Image deleted successfully", null));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(new ApiResponseDto<>(false, "Failed to delete image from Cloudinary: " + e.getMessage(), null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ApiResponseDto<>(false, e.getMessage(), null));
        }
    }

    private ImageResponseDto toClientResponse(
            ImageResponseDto dto,
            HttpServletRequest request
    ) {
        if (dto.getImageUrl() != null
                && !dto.getImageUrl().isBlank()
                && !dto.getImageUrl().startsWith("http")) {

            dto.setImageUrl(
                    ServletUriComponentsBuilder.fromContextPath(request)
                            .path("/")
                            .path(dto.getImageUrl())
                            .toUriString()
            );
        }
        return dto;
    }
}
