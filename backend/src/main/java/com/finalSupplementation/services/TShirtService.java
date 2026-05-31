package com.finalSupplementation.services;

import com.finalSupplementation.model.TShirt;
import com.finalSupplementation.persistence.TShirtRepository;
import com.finalSupplementation.utils.dto.TShirtTO;
import com.finalSupplementation.utils.mappers.TShirtMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TShirtService implements IService<TShirtTO> {

    private final TShirtMapper tshirtMapper;
    private final TShirtRepository tshirtRepository;

    public TShirtService(TShirtMapper tshirtMapper, TShirtRepository tshirtRepository) {
        this.tshirtMapper = tshirtMapper;
        this.tshirtRepository = tshirtRepository;
    }

    @Override
    public void create(TShirtTO dto) {
        try {
            TShirt entity = tshirtMapper.mapToEntity(dto);
            tshirtRepository.save(entity);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error creating tshirt",
                    ex
            );
        }
    }

    @Override
    public void update(TShirtTO dto) {
        try {
            TShirt entity = tshirtMapper.mapToEntity(dto);
            tshirtRepository.save(entity);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error updating tshirt",
                    ex
            );
        }
    }

    @Override
    public TShirtTO get(UUID id) {
        TShirt entity = tshirtRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "TShirt not found"
                ));

        return tshirtMapper.mapToDTO(entity);
    }

    @Override
    public void deleteById(UUID id) {
        if (!tshirtRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "TShirt not found"
            );
        }
        tshirtRepository.deleteById(id);
    }

    public List<TShirtTO> getAll() {
        List<TShirt> list = tshirtRepository.findAll();
        return tshirtMapper.mapListEntitiesToDTO(list);
    }
}