package com.backend01.springboot_api.util;

import com.backend01.springboot_api.request.AnimePostRequestBody;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AnimePostRequestBodyCreator {
    public static AnimePostRequestBody animePostRequestBody(){
        return AnimePostRequestBody.builder()
                .name(AnimeCreator.createAnimeValid().getName())
                .build();
    }
}
