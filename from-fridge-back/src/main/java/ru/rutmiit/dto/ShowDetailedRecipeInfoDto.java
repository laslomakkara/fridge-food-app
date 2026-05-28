package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class ShowDetailedRecipeInfoDto implements Serializable {
    private Long id;
    private String title;
    private String category;
    private String country;
    private String instructions;
    private String imageUrl;
    private List<IngredientWithQuantityDto> ingredients;
}