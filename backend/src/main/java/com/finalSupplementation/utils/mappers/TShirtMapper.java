package com.finalSupplementation.utils.mappers;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.TShirt;
import com.finalSupplementation.utils.dto.TShirtTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("tshirtMapper")
public class TShirtMapper implements IMapper<TShirt, TShirtTO> {
    @Override
    public TShirt mapToEntity(TShirtTO dto) {
        TShirt tshirt = new TShirt();
        tshirt.setName(dto.name());
        tshirt.setBrand(dto.brand());
        tshirt.setDescription(dto.description());
        tshirt.setCollar(dto.collar());
        tshirt.setMaterial(dto.material());
        tshirt.setPrice(dto.price());
        tshirt.setSize(dto.size());
        tshirt.setCharacteristics(dto.characteristics());
        return tshirt;
    }

    @Override
    public List<TShirt> mapListDTOToEntityList(List<TShirtTO> dtos) {
        return dtos.stream().map(this::mapToEntity).toList();
    }

    @Override
    public TShirtTO mapToDTO(TShirt entity) {
        return new TShirtTO(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getBrand(),
        entity.getPrice(),
        Feedback.averageReview(entity.getFeedback()),
        entity.getMaterial(),
        entity.getSize(),
        entity.getCollar(),
        entity.getCharacteristics()
        );
    }

    @Override
    public List<TShirtTO> mapListEntitiesToDTO(List<TShirt> entities) {
        return entities.stream().map(this::mapToDTO).toList();
    }
}
