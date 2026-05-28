package ru.rutmiit.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rutmiit.dto.AddRecipeDto;
import ru.rutmiit.services.IngredientService;
import ru.rutmiit.services.RecipeService;

import jakarta.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final RecipeService recipeService;
    private final IngredientService ingredientService;

    public AdminController(RecipeService recipeService, IngredientService ingredientService) {
        this.recipeService = recipeService;
        this.ingredientService = ingredientService;
    }

    @PostMapping("/recipes")
    public ResponseEntity<?> addRecipe(@Valid @RequestBody AddRecipeDto dto) {
        recipeService.addRecipe(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/recipes/{title}")
    public ResponseEntity<?> deleteRecipe(@PathVariable String title) {
        recipeService.deleteRecipe(title);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ingredients")
    public ResponseEntity<?> addIngredient(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Название не может быть пустым"));
        }
        ingredientService.addIngredient(name.trim());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/ingredients/{name}")
    public ResponseEntity<?> deleteIngredient(@PathVariable String name) {
        ingredientService.deleteIngredient(name);
        return ResponseEntity.noContent().build();
    }
}