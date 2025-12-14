package com.backend01.springboot_api.service;

import com.backend01.springboot_api.domain.Anime;
import com.backend01.springboot_api.exception.BadRequestException;
import com.backend01.springboot_api.mapper.AnimeMapper;
import com.backend01.springboot_api.repository.AnimeRepository;
import com.backend01.springboot_api.request.AnimePostRequestBody;
import com.backend01.springboot_api.request.AnimePutRequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnimeService {
    private final AnimeRepository animeRepository;

    public Page<Anime> listAll(Pageable pageable){
        return animeRepository.findAll(pageable);
    }

    public List<Anime> listAllNonPageable(){
        return animeRepository.findAll();
    }

    public List<Anime> findByName(String name){
        return animeRepository.findByName(name);
    }

    public Anime findByIdOrThrowBadRequestException(long id){
        return animeRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Anime not found"));
    }

    public Anime save(AnimePostRequestBody animePostRequestBody){
        return animeRepository.save(AnimeMapper.INSTANCE.toAnime(animePostRequestBody));
    }

    public void replace(AnimePutRequestBody animePutRequestBody){
        Anime animeSaved = findByIdOrThrowBadRequestException(animePutRequestBody.getId());
        Anime animeToSave = AnimeMapper.INSTANCE.toAnime(animePutRequestBody);
        animeToSave.setId(animeSaved.getId());
        animeRepository.save(animeToSave);
    }

    public void delete(long id){
        animeRepository.delete(findByIdOrThrowBadRequestException(id));
    }

}
