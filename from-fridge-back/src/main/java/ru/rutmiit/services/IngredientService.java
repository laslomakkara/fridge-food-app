// IngredientService.java
package ru.rutmiit.services;

import ru.rutmiit.dto.IngredientDto;
import java.util.List;

public interface IngredientService {
    List<IngredientDto> getAllIngredients();
    void addIngredient(String name);
    void deleteIngredient(String name);
}