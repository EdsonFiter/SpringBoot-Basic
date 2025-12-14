package com.backend01.springboot_api.util;

import com.backend01.springboot_api.request.AnimePutRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class AnimePutRequestBodyCreator {
    public static AnimePutRequestBody animePutRequestBody(){
        return AnimePutRequestBody.builder()
                .id(1L)
                .name(AnimeCreator.createAnimeValid().getName())
                .build();
    }
}
