package com.finalSupplementation.utils.mappers;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Trouser;
import com.finalSupplementation.utils.dto.TrouserTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("trouserMapper")
public class TrouserMapper implements IMapper<Trouser, TrouserTO> {
    @Override
    public Trouser mapToEntity(TrouserTO dto) {
        Trouser trouser = new Trouser();
        trouser.setName(dto.name());
        trouser.setBrand(dto.brand());
        trouser.setDescription(dto.description());
        trouser.setBuggy(dto.isBuggy());
        trouser.setShort(dto.isShort());
        trouser.setMaterial(dto.material());
        trouser.setPrice(dto.price());
        trouser.setSize(dto.size());
        trouser.setCharacteristics(dto.characteristics());
        return trouser;
    }

    @Override
    public List<Trouser> mapListDTOToEntityList(List<TrouserTO> dtos) {
        return dtos.stream().map(this::mapToEntity).toList();
    }

    @Override
    public TrouserTO mapToDTO(Trouser entity) {
        return new TrouserTO(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getBrand(),
                entity.getPrice(),
                Feedback.averageReview(entity.getFeedback()),
                entity.getMaterial(),
                entity.getSize(),
                entity.getBuggy(),
                entity.getShort(),
                entity.getCharacteristics()
        );
    }

    @Override
    public List<TrouserTO> mapListEntitiesToDTO(List<Trouser> entities) {
        return entities.stream().map(this::mapToDTO).toList();
    }
}
