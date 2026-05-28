package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IngredientWithQuantityDto {
    private String name;
    private String quantity;
}