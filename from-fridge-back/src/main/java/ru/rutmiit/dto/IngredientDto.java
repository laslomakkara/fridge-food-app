package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class IngredientDto implements Serializable {
    private String id;
    private String name;
}