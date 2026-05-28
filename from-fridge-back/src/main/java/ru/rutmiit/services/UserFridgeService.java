package ru.rutmiit.services;

import ru.rutmiit.dto.FridgeItemDto;
import ru.rutmiit.dto.RecipeMatchDto;

import java.util.List;

public interface UserFridgeService {
    List<FridgeItemDto> getFridge(String email);
    void addToFridge(String email, Long ingredientId);
    void removeFromFridge(String email, Long ingredientId);
    RecipeMatchDto matchRecipes(String email);
}