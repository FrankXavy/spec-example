package com.fxf.rickAndMorty.spec.example.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.Negative;
import net.jqwik.api.constraints.Positive;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CharacterDtoTest {

    private ObjectMapper objectMapper;
    private Validator validator;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @BeforeProperty
    void setUpProperty() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldDeserializeJsonToCharacterDto() throws Exception {
        // Given
        String json = """
            {
                "id": 1,
                "name": "Rick Sanchez",
                "status": "Alive",
                "species": "Human",
                "type": "",
                "gender": "Male",
                "origin": {
                    "name": "Earth (C-137)",
                    "url": "https://rickandmortyapi.com/api/location/1"
                },
                "image": "https://rickandmortyapi.com/api/character/avatar/1.jpeg"
            }
            """;

        // When
        CharacterDto character = objectMapper.readValue(json, CharacterDto.class);

        // Then
        assertThat(character.getId()).isEqualTo(1);
        assertThat(character.getName()).isEqualTo("Rick Sanchez");
        assertThat(character.getStatus()).isEqualTo("Alive");
        assertThat(character.getSpecies()).isEqualTo("Human");
        assertThat(character.getType()).isEqualTo("");
        assertThat(character.getGender()).isEqualTo("Male");
        assertThat(character.getOrigin()).isNotNull();
        assertThat(character.getOrigin().getName()).isEqualTo("Earth (C-137)");
        assertThat(character.getOrigin().getUrl()).isEqualTo("https://rickandmortyapi.com/api/location/1");
        assertThat(character.getImage()).isEqualTo("https://rickandmortyapi.com/api/character/avatar/1.jpeg");
    }

    @Property
    void shouldValidatePositiveId(@ForAll @Positive int id) {
        // Given
        CharacterDto character = new CharacterDto();
        character.setId(id);
        character.setName("Test");
        character.setStatus("Alive");
        character.setSpecies("Human");
        character.setType("");
        character.setGender("Male");
        character.setOrigin(new OriginDto("Earth", "url"));
        character.setImage("image.jpg");

        // When
        Set<ConstraintViolation<CharacterDto>> violations = validator.validate(character);

        // Then
        assertThat(violations).isEmpty();
    }

    @Property
    void shouldFailValidationForNegativeId(@ForAll @Negative int id) {
        // Given
        CharacterDto character = new CharacterDto();
        character.setId(id);
        character.setName("Test");
        character.setStatus("Alive");
        character.setSpecies("Human");
        character.setType("");
        character.setGender("Male");
        character.setOrigin(new OriginDto("Earth", "url"));
        character.setImage("image.jpg");

        // When
        Set<ConstraintViolation<CharacterDto>> violations = validator.validate(character);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("id"))).isTrue();
    }
}
