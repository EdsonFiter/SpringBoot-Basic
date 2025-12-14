package com.backend01.springboot_api.integration;

import com.backend01.springboot_api.domain.Anime;
import com.backend01.springboot_api.repository.AnimeRepository;
import com.backend01.springboot_api.request.AnimePostRequestBody;
import com.backend01.springboot_api.request.AnimePutRequestBody;
import com.backend01.springboot_api.util.AnimeCreator;
import com.backend01.springboot_api.util.AnimePostRequestBodyCreator;
import com.backend01.springboot_api.wrapper.PageableResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class AnimeControllerIT {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @LocalServerPort
    private int port;

    @Autowired
    private AnimeRepository animeRepository;

    @Test
    @DisplayName("listAll returns list of anime inside  page object when successful")
    void listAll_ReturnsListOfAnimeInsidePageObject_WhenSuccessful(){
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        PageableResponse<Anime> animePageable = testRestTemplate.exchange(
                "/api/v2/animes",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<PageableResponse<Anime>>() {
                }
        ).getBody();

        Assertions.assertThat(animePageable).isNotEmpty();

        Assertions.assertThat(animePageable.toList())
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(animePageable.toList().get(0))
                .isEqualTo(animeSaved);
    }

    @Test
    @DisplayName("listAll non pageable returns list of anime when successful")
    void listAllNonPageable_ReturnsListOfAnime_WhenSuccessful(){
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        List<Anime> animeList =  testRestTemplate.exchange(
                "/api/v2/animes/list",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Anime>>() {
                }
        ).getBody();

        Assertions.assertThat(animeList)
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(animeList.get(0).getId())
                .isNotNull()
                .isEqualTo(animeSaved.getId());

        Assertions.assertThat(animeList.get(0).getName())
                .isNotEmpty()
                .isEqualTo(animeSaved.getName());

    }

    @Test
    @DisplayName("findByIdOrThrowBadRequestException returns anime when successful")
    void findByIdOrThrowBadRequestException_ReturnsAnime_WhenSuccessful(){
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        Anime anime =  testRestTemplate.exchange(
                "/api/v2/animes/{id}",
                HttpMethod.GET,
                null,
                 Anime.class,
                1).getBody();

        Assertions.assertThat(anime).isNotNull();

        Assertions.assertThat(anime.getId())
                .isNotNull()
                .isEqualTo(animeSaved.getId());

        Assertions.assertThat(anime.getName())
                .isNotEmpty()
                .isEqualTo(animeSaved.getName());
    }

   @Test
    @DisplayName("save returns list of anime when successful")
    void save_ReturnsListOfAnime_WhenSuccessful(){
       AnimePostRequestBody animePostRequestBody = AnimePostRequestBodyCreator.animePostRequestBody();

        ResponseEntity<Anime> responseEntity = testRestTemplate.exchange(
                "/api/v2/animes",
                HttpMethod.POST,
                new HttpEntity<>(animePostRequestBody, httpHeaders()),
                Anime.class
        );

       Assertions.assertThat(responseEntity).isNotNull();

        Assertions.assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        Assertions.assertThat(responseEntity.getBody().getId())
                .isNotNull()
                .isEqualTo(AnimeCreator.createAnimeValid().getId());

        Assertions.assertThat(responseEntity.getBody().getName())
                .isNotEmpty()
                .isEqualTo(AnimeCreator.createAnimeValid().getName());

    }

    @Test
    @DisplayName("replace updates anime when successful")
    void replace_UpdatesAnime_WhenSuccessful(){
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        animeSaved.setName("Naruto");

        ResponseEntity<Void> responseEntity = testRestTemplate.exchange(
                "/api/v2/animes",
                HttpMethod.PUT,
                new HttpEntity<>(animeSaved, httpHeaders()),
                Void.class
        );

        Assertions.assertThat(responseEntity).isNotNull();

        Assertions.assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
    @Test
    @DisplayName("delete removes anime when successful")
    void delete_RemovesAnime_WhenSuccessful(){
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        ResponseEntity<Void> responseEntity = testRestTemplate.exchange(
                "/api/v2/animes/{id}",
                HttpMethod.DELETE,
                new HttpEntity<>(httpHeaders()),
                Void.class,
                animeSaved.getId()
        );

        Assertions.assertThat(responseEntity.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("findByName returns list of anime when successful")
    void findByName_ReturnsListOfAnime_WhenSuccessful(){
        Anime animeSaved = animeRepository.save(AnimeCreator.createAnimeToBeSave());

        String animeName = animeSaved.getName();

        String url = String.format("/api/v2/animes/find?name=%s", animeName);

        List<Anime> animes = testRestTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Anime>>() {
                }
        ).getBody();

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
        String url = String.format("/api/v2/animes/find?name=%s", "Jujustu Kaisen");

        List<Anime> animes = testRestTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Anime>>() {
                }
        ).getBody();

        Assertions.assertThat(animes)
                .isEmpty();
    }

    public static HttpHeaders httpHeaders(){
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return httpHeaders;
    }
}


