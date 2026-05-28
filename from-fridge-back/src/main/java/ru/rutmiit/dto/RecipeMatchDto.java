package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class RecipeMatchDto {
    private List<MatchedRecipeDto> canCookNow;
    private List<MatchedRecipeDto> needToBuy;
}