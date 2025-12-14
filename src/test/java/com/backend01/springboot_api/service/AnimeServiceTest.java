package com.backend01.springboot_api.service;

import com.backend01.springboot_api.domain.Anime;
import com.backend01.springboot_api.repository.AnimeRepository;
import com.backend01.springboot_api.util.AnimeCreator;
import com.backend01.springboot_api.util.AnimePostRequestBodyCreator;
import com.backend01.springboot_api.util.AnimePutRequestBodyCreator;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@DisplayName("Tests for anime service")
class AnimeServiceTest {
    @InjectMocks
    private AnimeService animeService;

    @Mock
    private AnimeRepository animeRepositoryMock;

    @BeforeEach
    void setUp(){

        BDDMockito.when(animeRepositoryMock.findAll(ArgumentMatchers.any(PageRequest.class)))
                        .thenReturn(new PageImpl<>(List.of(AnimeCreator.createAnimeValid())));

        BDDMockito.when(animeRepositoryMock.findById(ArgumentMatchers.anyLong()))
                        .thenReturn(Optional.ofNullable(AnimeCreator.createAnimeValid()));

        BDDMockito.when(animeRepositoryMock.findAll())
                        .thenReturn(List.of(AnimeCreator.createAnimeValid()));

        BDDMockito.when(animeRepositoryMock.save(ArgumentMatchers.any(Anime.class)))
                .thenReturn(AnimeCreator.createAnimeValid());

        BDDMockito.when(animeRepositoryMock.findByName(ArgumentMatchers.anyString()))
                .thenReturn(List.of(AnimeCreator.createAnimeValid()));

        BDDMockito.doNothing().when(animeRepositoryMock).delete(ArgumentMatchers.any(Anime.class));


    }


    @Test
    @DisplayName("listAll returns list of anime inside page object when successful")
    void listAll_ReturnsListOfAnimeInsidePageObject_WhenSuccessful(){
        Page<Anime> animePage = animeService.listAll(PageRequest.of(0, 5));

        Assertions.assertThat(animePage).isNotEmpty();

        Assertions.assertThat(animePage.toList())
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(animePage.toList().get(0))
                .isEqualTo(AnimeCreator.createAnimeValid());
    }

    @Test
    @DisplayName("listAll non pageable returns list of anime when successful")
    void listAllNonPageable_ReturnsListOfAnime_WhenSuccessful(){
        List<Anime> animeList = animeService.listAllNonPageable();

        Assertions.assertThat(animeList)
                .isNotEmpty()
                .hasSize(1);

       Assertions.assertThat(animeList.get(0).getId())
                       .isNotNull()
                               .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(animeList.get(0).getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());

    }

    @Test
    @DisplayName("findByIdOrThrowBadRequestException returns anime anime when successful")
    void findByIdOrThrowBadRequestException_ReturnsAnime_WhenSuccessful(){
        Anime anime = animeService.findByIdOrThrowBadRequestException(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(anime).isNotNull();

        Assertions.assertThat(anime.getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(anime.getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());
    }

    @Test
    @DisplayName("findByIdOrThrowBadRequestException throw ConstraintViolationException when anime not found")
    void findByIdOrThrowBadRequestException_ThrowConstraintViolationException_WhenAnimeNotFound(){
        Assertions.assertThatCode(() -> animeService.findByIdOrThrowBadRequestException(AnimeCreator.createAnimeValid().getId()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("save returns anime when successful")
    void save_ReturnsAnime_WhenSuccessful(){
        Anime animeSaved = animeService.save(AnimePostRequestBodyCreator.animePostRequestBody());

        Assertions.assertThat(animeSaved).isNotNull();

        Assertions.assertThat(animeSaved.getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(animeSaved.getName())
                .isEqualTo(AnimeCreator.createAnimeValid().getName());
    }

    @Test
    @DisplayName("replace update anime when successful")
    void replace_UpdateAnime_WhenSuccessful(){
        Assertions.assertThatCode(() -> animeService.replace(AnimePutRequestBodyCreator.animePutRequestBody()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("delete removes anime when successful")
    void delete_RemovesAnime_WhenSuccessful(){
        Assertions.assertThatCode(() -> animeService.delete(AnimeCreator.createAnimeValid().getId()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("findByName returns list of anime when successful")
    void findByName_ReturnsListOfAnime_WhenSuccessful(){
        List<Anime> animes = animeService.findByName(AnimeCreator.createAnimeValid().getName());

        Assertions.assertThat(animes)
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(animes.get(0).getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(animes.get(0).getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());
    }

    @Test
    @DisplayName("findByName returns empty list when anime not found")
    void findByName_ReturnsEmptyList_WhenAnimeNotFound(){
        BDDMockito.when(animeRepositoryMock.findByName(ArgumentMatchers.anyString()))
                        .thenReturn(Collections.emptyList());

        List<Anime> animes = animeService.findByName("");

        Assertions.assertThat(animes).isEmpty();
    }



}