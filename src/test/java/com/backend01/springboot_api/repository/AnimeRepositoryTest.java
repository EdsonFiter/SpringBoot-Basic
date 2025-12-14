package com.backend01.springboot_api.repository;

import com.backend01.springboot_api.domain.Anime;
import com.backend01.springboot_api.util.AnimeCreator;
import jakarta.validation.ConstraintViolationException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("Tests for anime repository")
class AnimeRepositoryTest {
    @Autowired
    private AnimeRepository animeRepository;


    @Test
    @DisplayName("save persists anime when successful")
    void save_PersistsAnime_WhenSuccessful(){
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        Assertions.assertThat(animeSaved).isNotNull();

        Assertions.assertThat(animeSaved.getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(animeSaved.getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());
    }

    @Test
    @DisplayName("save update anime when successful")
    void save_UpdateAnime_WhenSuccessful()   {
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        Optional<Anime> animeOptional = animeRepository.findById(animeSaved.getId());

        Assertions.assertThat(animeOptional)
                .isNotEmpty();

        Assertions.assertThat(animeOptional.get().getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(animeOptional.get().getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());

    }

    @Test
    @DisplayName("save throw ConstraintViolationException anime when anime name is empty")
    void save_ThrowConstraintViolationException_WhenAnimeNameIsEmpty(){
        Anime anime = new Anime();

        Assertions.assertThatExceptionOfType(ConstraintViolationException.class)
                .isThrownBy(() -> animeRepository.save(anime))
                .withMessageContaining("Anime name cannot be empty");
    }

    @Test
    @DisplayName("delete removes anime when successful")
    void delete_RemovesAnime_WhenSuccessful(){

        Anime anime = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        animeRepository.delete(anime);

        Optional<Anime> optional = animeRepository.findById(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(optional).isEmpty();
    }

    @Test
    @DisplayName("findByName returns list of anime when successful")
    void findByName_ReturnsListOfAnime_WhenSuccessful(){
        Anime anime = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        List<Anime> animes = animeRepository.findByName(anime.getName());

        Assertions.assertThat(animes)
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(animes.get(0).getId())
                .isNotNull()
                .isEqualTo(anime.getId());

        Assertions.assertThat(animes.get(0).getName())
                .isNotEmpty()
                .isEqualTo(anime.getName());
    }

    @Test
    @DisplayName("findByName returns empty list  when anime not found")
    void findByName_ReturnsEmptyList_WhenAnimeNotFound(){
        List<Anime> animes = animeRepository.findByName("");

        Assertions.assertThat(animes).isEmpty();
    }

}