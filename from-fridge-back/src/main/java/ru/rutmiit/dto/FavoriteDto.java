package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class FavoriteDto {
    private Long id;
    private Long recipeId;
    private String recipeTitle;
    private LocalDateTime addedAt;
}