package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class MatchedRecipeDto {
    private Long id;
    private String title;
    private String country;
    private String category;
    private String imageUrl;
    private int matchPercent;
    private List<String> missingIngredients;
}