package ru.rutmiit.web;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rutmiit.dto.AddRecipeDto;
import ru.rutmiit.dto.ShowDetailedRecipeInfoDto;
import ru.rutmiit.dto.ShowRecipeInfoDto;
import ru.rutmiit.services.RecipeService;

import java.security.Principal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public ResponseEntity<List<ShowRecipeInfoDto>> getAll(
            @RequestParam(required = false) String search,
            Principal principal) {
        if (search != null && !search.isBlank()) {
            String email = principal != null ? principal.getName() : null;
            return ResponseEntity.ok(recipeService.searchRecipes(search, email));
        }
        return ResponseEntity.ok(recipeService.getAllRecipes());
    }

    @GetMapping("/{title}")
    public ResponseEntity<ShowDetailedRecipeInfoDto> getDetails(@PathVariable String title) {
        return ResponseEntity.ok(recipeService.getRecipeDetails(title));
    }
}