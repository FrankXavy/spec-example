package com.fxf.rickAndMorty.spec.example.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CharacterResponseTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void shouldSerializeCharacterResponseToJson() throws Exception {
        // Given
        OriginDto origin = new OriginDto("Earth (C-137)", "https://rickandmortyapi.com/api/location/1");
        CharacterDto character = new CharacterDto();
        character.setId(1);
        character.setName("Rick Sanchez");
        character.setStatus("Alive");
        character.setSpecies("Human");
        character.setType("");
        character.setGender("Male");
        character.setOrigin(origin);
        character.setImage("https://rickandmortyapi.com/api/character/avatar/1.jpeg");

        CharacterResponse response = new CharacterResponse();
        response.setCharacter(character);

        // When
        String json = objectMapper.writeValueAsString(response);

        // Then
        assertThat(json).contains("\"id\":1");
        assertThat(json).contains("\"name\":\"Rick Sanchez\"");
        assertThat(json).contains("\"status\":\"Alive\"");
        assertThat(json).contains("\"species\":\"Human\"");
        assertThat(json).contains("\"type\":\"\"");
        assertThat(json).contains("\"gender\":\"Male\"");
        assertThat(json).contains("\"origin\":{\"name\":\"Earth (C-137)\",\"url\":\"https://rickandmortyapi.com/api/location/1\"}");
        assertThat(json).contains("\"image\":\"https://rickandmortyapi.com/api/character/avatar/1.jpeg\"");

        // Verify no extra fields
        assertThat(json).doesNotContain("extraField");
    }
}
