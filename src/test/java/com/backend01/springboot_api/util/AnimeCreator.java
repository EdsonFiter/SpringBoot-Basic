package com.backend01.springboot_api.util;

import com.backend01.springboot_api.domain.Anime;

public class AnimeCreator {
    public static Anime createAnimeValid(){
        return Anime.builder()
                .id(1L)
                .name("Jujustu Kaisen 1")
                .build();
    }

    public static Anime createAnimeToBeSave(){
        return  Anime.builder()
                .name("Jujustu Kaisen 1")
                .build();
    }


    public static Anime createAnimeToBeUpdated(){
        return  Anime.builder()
                .id(1L)
                .name("Jujustu Kaisen 2")
                .build();
    }
}
