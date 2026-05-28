package ru.rutmiit.services;

import ru.rutmiit.dto.AddRecipeDto;
import ru.rutmiit.dto.ShowDetailedRecipeInfoDto;
import ru.rutmiit.dto.ShowRecipeInfoDto;
import java.util.List;

public interface RecipeService {
    void addRecipe(AddRecipeDto dto);
    List<ShowRecipeInfoDto> getAllRecipes();
    ShowDetailedRecipeInfoDto getRecipeDetails(String title);
    void deleteRecipe(String title);
    List<ShowRecipeInfoDto> searchRecipes(String query, String email);
}