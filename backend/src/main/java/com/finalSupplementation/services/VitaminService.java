package com.finalSupplementation.services;

import com.finalSupplementation.model.Vitamin;
import com.finalSupplementation.persistence.VitaminRepository;
import com.finalSupplementation.utils.dto.VitaminTO;
import com.finalSupplementation.utils.mappers.VitaminMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class VitaminService implements IService<VitaminTO> {

    private final VitaminMapper vitaminMapper;
    private final VitaminRepository vitaminRepository;

    public VitaminService(VitaminMapper vitaminMapper, VitaminRepository vitaminRepository) {
        this.vitaminMapper = vitaminMapper;
        this.vitaminRepository = vitaminRepository;
    }

    @Override
    public void create(VitaminTO dto) {
        try {
            Vitamin entity = vitaminMapper.mapToEntity(dto);
            vitaminRepository.save(entity);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error creating vitamin",
                    ex
            );
        }
    }

    @Override
    public void update(VitaminTO dto) {
        try {
            Vitamin entity = vitaminMapper.mapToEntity(dto);
            vitaminRepository.save(entity);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error updating vitamin",
                    ex
            );
        }
    }

    @Override
    public VitaminTO get(UUID id) {
        Vitamin entity = vitaminRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vitamin not found"
                ));

        return vitaminMapper.mapToDTO(entity);
    }

    @Override
    public void deleteById(UUID id) {
        if (!vitaminRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Vitamin not found"
            );
        }
        vitaminRepository.deleteById(id);
    }

    public List<VitaminTO> getAll() {
        List<Vitamin> list = vitaminRepository.findAll();
        return vitaminMapper.mapListEntitiesToDTO(list);
    }
}