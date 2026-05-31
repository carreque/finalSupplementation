package com.finalSupplementation.services;

import com.finalSupplementation.model.Trouser;
import com.finalSupplementation.persistence.TrouserRepository;
import com.finalSupplementation.utils.dto.TrouserTO;
import com.finalSupplementation.utils.mappers.TrouserMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TrouserService implements IService<TrouserTO> {

    private final TrouserMapper trouserMapper;
    private final TrouserRepository trouserRepository;

    public TrouserService(TrouserMapper trouserMapper, TrouserRepository trouserRepository) {
        this.trouserMapper = trouserMapper;
        this.trouserRepository = trouserRepository;
    }

    @Override
    public void create(TrouserTO dto) {
        try {
            Trouser entity = trouserMapper.mapToEntity(dto);
            trouserRepository.save(entity);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error creating trouser",
                    ex
            );
        }
    }

    @Override
    public void update(TrouserTO dto) {
        try {
            Trouser entity = trouserMapper.mapToEntity(dto);
            trouserRepository.save(entity);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error updating trouser",
                    ex
            );
        }
    }

    @Override
    public TrouserTO get(UUID id) {
        Trouser entity = trouserRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Trouser not found"
                ));

        return trouserMapper.mapToDTO(entity);
    }

    @Override
    public void deleteById(UUID id) {
        if (!trouserRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Trouser not found"
            );
        }
        trouserRepository.deleteById(id);
    }

    public List<TrouserTO> getAll() {
        List<Trouser> list = trouserRepository.findAll();
        return trouserMapper.mapListEntitiesToDTO(list);
    }
}