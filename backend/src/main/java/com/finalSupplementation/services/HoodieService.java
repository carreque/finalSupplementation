package com.finalSupplementation.services;

import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.persistence.HoodieRepository;
import com.finalSupplementation.utils.dto.HoodieTO;
import com.finalSupplementation.utils.mappers.HoodieMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class HoodieService implements IService<HoodieTO> {

    private final HoodieMapper hoodieMapper;
    private final HoodieRepository hoodieRepository;

    public HoodieService(HoodieMapper hoodieMapper, HoodieRepository hoodieRepository) {
        this.hoodieMapper = hoodieMapper;
        this.hoodieRepository = hoodieRepository;
    }

    @Override
    public void create(HoodieTO dto) {
        try {
            Hoodie hoodieToCreate = hoodieMapper.mapToEntity(dto);
            hoodieRepository.save(hoodieToCreate);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error creating hoodie",
                    ex
            );
        }
    }

    @Override
    public void update(HoodieTO dto) {
        try {
            Hoodie hoodieToUpdate = hoodieMapper.mapToEntity(dto);
            hoodieRepository.save(hoodieToUpdate);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error updating hoodie",
                    ex
            );
        }
    }

    @Override
    public HoodieTO get(UUID id) {
        Hoodie hoodie = hoodieRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hoodie not found"
                ));

        return hoodieMapper.mapToDTO(hoodie);
    }

    @Override
    public void deleteById(UUID id) {
        if (!hoodieRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Hoodie not found"
            );
        }
        hoodieRepository.deleteById(id);
    }

    public List<HoodieTO> getAll() {
        List<Hoodie> hoodieList = hoodieRepository.findAll();
        return hoodieMapper.mapListEntitiesToDTO(hoodieList);
    }
}