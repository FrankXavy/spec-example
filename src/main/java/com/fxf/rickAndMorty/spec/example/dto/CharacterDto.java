package com.fxf.rickAndMorty.spec.example.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CharacterDto {
    @Positive
    private Integer id;

    @NotNull
    private String name;

    @NotNull
    private String status;

    @NotNull
    private String species;

    @NotNull
    private String type;

    @NotNull
    private String gender;

    @NotNull
    private OriginDto origin;

    @NotNull
    private String image;
}
