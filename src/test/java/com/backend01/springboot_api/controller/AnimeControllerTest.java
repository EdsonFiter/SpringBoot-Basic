package com.backend01.springboot_api.controller;

import com.backend01.springboot_api.domain.Anime;
import com.backend01.springboot_api.request.AnimePostRequestBody;
import com.backend01.springboot_api.request.AnimePutRequestBody;
import com.backend01.springboot_api.service.AnimeService;
import com.backend01.springboot_api.util.AnimeCreator;
import com.backend01.springboot_api.util.AnimePostRequestBodyCreator;
import com.backend01.springboot_api.util.AnimePutRequestBodyCreator;
import com.backend01.springboot_api.util.DateUtil;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@ExtendWith(SpringExtension.class)
@DisplayName("Test for anime controller")
class AnimeControllerTest {

    @InjectMocks
    private AnimeController animeController;

    @Mock
    private AnimeService animeServiceMock;
    @Mock
    private DateUtil dateUtilMock;

    @BeforeEach
    void setUp(){

        BDDMockito.when(dateUtilMock.LocalDateTimeToDataBaseStyle(ArgumentMatchers.any()))
                .thenReturn(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now()));


        BDDMockito.when(animeServiceMock.listAll(ArgumentMatchers.any()))
                .thenReturn(new PageImpl<>(List.of(AnimeCreator.createAnimeValid())));

        BDDMockito.when(animeServiceMock.listAllNonPageable())
                .thenReturn(List.of(AnimeCreator.createAnimeValid()));

        BDDMockito.when(animeServiceMock.findByIdOrThrowBadRequestException(ArgumentMatchers.anyLong()))
                        .thenReturn(AnimeCreator.createAnimeValid());

        BDDMockito.when(animeServiceMock.save(ArgumentMatchers.any(AnimePostRequestBody.class)))
                .thenReturn(AnimeCreator.createAnimeValid());

        BDDMockito.when(animeServiceMock.findByName(ArgumentMatchers.anyString()))
                        .thenReturn(List.of(AnimeCreator.createAnimeValid()));

        BDDMockito.doNothing().when(animeServiceMock).replace(ArgumentMatchers.any(AnimePutRequestBody.class));

        BDDMockito.doNothing().when(animeServiceMock).delete(ArgumentMatchers.anyLong());
    }


    @Test
    @DisplayName("listAll returns list of anime inside  page object when successful")
    void listAll_ReturnsListOfAnimeInsidePageObject_WhenSuccessful(){
        Page<Anime> animePage = animeController.listAll(PageRequest.of(0, 5)).getBody();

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
        List<Anime> animeList = animeController.listAllNonPageable().getBody();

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
    @DisplayName("findByIdOrThrowBadRequestException returns anime when successful")
    void findByIdOrThrowBadRequestException_ReturnsAnime_WhenSuccessful(){
        Anime anime = animeController.findByIdOrThrowBadRequestException(AnimeCreator.createAnimeValid().getId()).getBody();

        Assertions.assertThat(anime).isNotNull();

        Assertions.assertThat(anime.getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(anime.getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());
    }

    @Test
    @DisplayName("save returns list of anime when successful")
    void save_ReturnsListOfAnime_WhenSuccessful(){
        Anime anime = animeController.save(AnimePostRequestBodyCreator.animePostRequestBody()).getBody();

        Assertions.assertThat(anime.getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(anime.getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());

    }

    @Test
    @DisplayName("replace updates anime when successful")
    void replace_UpdatesAnime_WhenSuccessful(){
        Assertions.assertThatCode(() -> animeController.replace(AnimePutRequestBodyCreator.animePutRequestBody()))
                .doesNotThrowAnyException();

        ResponseEntity<Void> responseEntity = animeController.replace(AnimePutRequestBodyCreator.animePutRequestBody());

        Assertions.assertThat(responseEntity.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

    }

    @Test
    @DisplayName("delete removes anime when successful")
    void delete_RemovesAnime_WhenSuccessful(){
        Assertions.assertThatCode(() -> animeController.delete(AnimeCreator.createAnimeValid().getId()))
                .doesNotThrowAnyException();

        ResponseEntity<Void> responseEntity = animeController.delete(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(responseEntity.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("findByName returns list of anime when successful")
    void findByName_ReturnsListOfAnime_WhenSuccessful(){
        List<Anime> animes = animeController.findByName(AnimeCreator.createAnimeValid().getName()).getBody();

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
        BDDMockito.when(animeServiceMock.findByName(ArgumentMatchers.anyString()))
                .thenReturn(Collections.emptyList());

        List<Anime> animes = animeController.findByName("").getBody();

        Assertions.assertThat(animes).isEmpty();
    }


}