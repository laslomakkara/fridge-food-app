package ru.rutmiit.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rutmiit.dto.FridgeItemDto;
import ru.rutmiit.dto.RecipeMatchDto;
import ru.rutmiit.services.UserFridgeService;

import java.security.Principal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/user/fridge")
public class UserFridgeController {

    private final UserFridgeService fridgeService;

    public UserFridgeController(UserFridgeService fridgeService) {
        this.fridgeService = fridgeService;
    }

    // Посмотреть свой холодильник
    @GetMapping
    public ResponseEntity<List<FridgeItemDto>> getFridge(Principal principal) {
        return ResponseEntity.ok(fridgeService.getFridge(principal.getName()));
    }

    // Добавить продукт в холодильник
    @PostMapping("/{ingredientId}")
    public ResponseEntity<?> addToFridge(@PathVariable Long ingredientId,
                                         Principal principal) {
        fridgeService.addToFridge(principal.getName(), ingredientId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Убрать продукт из холодильника
    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<?> removeFromFridge(@PathVariable Long ingredientId,
                                              Principal principal) {
        fridgeService.removeFromFridge(principal.getName(), ingredientId);
        return ResponseEntity.noContent().build();
    }

    // Подобрать рецепты по холодильнику
    @GetMapping("/match")
    public ResponseEntity<RecipeMatchDto> matchRecipes(Principal principal) {
        return ResponseEntity.ok(fridgeService.matchRecipes(principal.getName()));
    }
}