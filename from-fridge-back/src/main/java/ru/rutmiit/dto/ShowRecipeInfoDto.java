package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class ShowRecipeInfoDto implements Serializable {
    private Long id;
    private String title;
    private String category;
    private String country;
    private String imageUrl;
    private LocalDateTime createdAt;
}