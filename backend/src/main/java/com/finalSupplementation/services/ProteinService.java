package com.finalSupplementation.services;

import com.finalSupplementation.model.Protein;
import com.finalSupplementation.persistence.ProteinRepository;
import com.finalSupplementation.utils.dto.ProteinTO;
import com.finalSupplementation.utils.mappers.ProteinMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ProteinService implements IService<ProteinTO> {

    private final ProteinMapper proteinMapper;
    private final ProteinRepository proteinRepository;

    public ProteinService(ProteinMapper proteinMapper, ProteinRepository proteinRepository) {
        this.proteinMapper = proteinMapper;
        this.proteinRepository = proteinRepository;
    }

    @Override
    public void create(ProteinTO dto) {
        try {
            Protein proteinToCreate = proteinMapper.mapToEntity(dto);
            proteinRepository.save(proteinToCreate);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error creating protein", ex);
        }
    }

    @Override
    public void update(ProteinTO dto) {
        try {
            Protein proteinToUpdate = proteinMapper.mapToEntity(dto);
            proteinRepository.save(proteinToUpdate);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error updating protein", ex);
        }
    }

    @Override
    public ProteinTO get(UUID id) {
        Protein protein = proteinRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Protein not found"));

        return proteinMapper.mapToDTO(protein);
    }

    @Override
    public void deleteById(UUID id) {
        if (!proteinRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Protein not found");
        }
        proteinRepository.deleteById(id);
    }

    public List<ProteinTO> getAll() {
        List<Protein> proteinList = proteinRepository.findAll();
        return proteinMapper.mapListEntitiesToDTO(proteinList);
    }
}