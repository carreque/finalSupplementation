package com.finalSupplementation.utils.mappers;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.utils.dto.HoodieTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("hoodieMapper")
public class HoodieMapper implements IMapper<Hoodie, HoodieTO>{
    @Override
    public Hoodie mapToEntity(HoodieTO dto) {
        Hoodie hoodie = new Hoodie();
        hoodie.setName(dto.name());
        hoodie.setBrand(dto.brand());
        hoodie.setDescription(dto.description());
        hoodie.setHasHoodie(dto.hasHoodie());
        hoodie.setHasPockets(dto.hasPockets());
        hoodie.setMaterial(dto.material());
        hoodie.setPrice(dto.price());
        hoodie.setSize(dto.size());
        hoodie.setCharacteristics(dto.characteristics());
        return hoodie;
    }

    @Override
    public List<Hoodie> mapListDTOToEntityList(List<HoodieTO> dtos) {
        return dtos.stream().map(this::mapToEntity).toList();
    }

    @Override
    public HoodieTO mapToDTO(Hoodie entity) {
        return new HoodieTO(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getBrand(),
                entity.getPrice(),
                Feedback.averageReview(entity.getFeedback()),
                entity.getMaterial(),
                entity.getSize(),
                entity.getHasHoodie(),
                entity.getHasPockets(),
                entity.getCharacteristics()
        );
    }

    @Override
    public List<HoodieTO> mapListEntitiesToDTO(List<Hoodie> entities) {
        return entities.stream().map(this::mapToDTO).toList();
    }
}
