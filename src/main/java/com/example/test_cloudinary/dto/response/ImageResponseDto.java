package com.example.test_cloudinary.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageResponseDto {

    private Long id;

    private String imageName;

    private String imageUrl;

    private LocalDateTime uploadAt;

    private LocalDateTime updateAt;

}
