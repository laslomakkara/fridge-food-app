package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Getter
@Setter
public class AddRecipeDto {
    @NotBlank
    private String title;

    private String category;

    private String country;

    @NotBlank
    private String instructions;

    private List<String> ingredientsWithQuantity;
}