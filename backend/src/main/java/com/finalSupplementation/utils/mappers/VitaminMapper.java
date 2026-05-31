package com.finalSupplementation.utils.mappers;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Vitamin;
import com.finalSupplementation.utils.dto.VitaminTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("vitaminMapper")
public class VitaminMapper implements IMapper<Vitamin, VitaminTO>{
    @Override
    public Vitamin mapToEntity(VitaminTO dto) {
        Vitamin vitamin = new Vitamin();
        vitamin.setName(dto.name());
        vitamin.setDescription(dto.description());
        vitamin.setBrand(dto.brand());
        vitamin.setPrice(dto.price());
        vitamin.setIngredients(dto.ingredients());
        vitamin.setVegan(dto.isVegan());
        vitamin.setNational(dto.isNational());
        vitamin.setVitamins(dto.vitamins());
        vitamin.setCharacteristics(dto.characteristics());
        return vitamin;
    }

    @Override
    public List<Vitamin> mapListDTOToEntityList(List<VitaminTO> dtos) {
        return dtos.stream().map(this::mapToEntity).toList();
    }

    @Override
    public VitaminTO mapToDTO(Vitamin entity) {
        return new VitaminTO(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getBrand(),
        entity.getPrice(),
        Feedback.averageReview(entity.getFeedback()),
        entity.getIngredients(),
        entity.getVitamins(),
        entity.getVegan(),
        entity.getNational(),
        entity.getCharacteristics()
        );
    }

    @Override
    public List<VitaminTO> mapListEntitiesToDTO(List<Vitamin> entities) {
        return entities.stream().map(this::mapToDTO).toList();
    }
}
