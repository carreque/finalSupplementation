package com.finalSupplementation.utils.mappers;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Protein;
import com.finalSupplementation.utils.dto.ProteinTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("proteinMapper")
public class ProteinMapper implements IMapper<Protein, ProteinTO>{
    @Override
    public Protein mapToEntity(ProteinTO dto) {
        Protein protein = new Protein();
        protein.setName(dto.name());
        protein.setBrand(dto.brand());
        protein.setDescription(dto.description());
        protein.setPrice(dto.price());
        protein.setIngredients(dto.ingredients());
        protein.setVegan(dto.isVegan());
        protein.setNational(dto.isNational());
        protein.setFlavour(dto.flavour());
        protein.setIsolate(dto.isIsolate());
        protein.setCharacteristics(dto.characteristics());
        return protein;
    }

    @Override
    public List<Protein> mapListDTOToEntityList(List<ProteinTO> dtos) {
        return dtos.stream().map(this::mapToEntity).toList();
    }

    @Override
    public ProteinTO mapToDTO(Protein entity) {
        return new ProteinTO(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getBrand(),
                entity.getPrice(),
                Feedback.averageReview(entity.getFeedback()),
                entity.getIngredients(),
                entity.getFlavour(),
                entity.getVegan(),
                entity.getNational(),
                entity.getIsolate(),
                entity.getCharacteristics()
        );
    }

    @Override
    public List<ProteinTO> mapListEntitiesToDTO(List<Protein> entities) {
        return entities.stream().map(this::mapToDTO).toList();
    }
}
