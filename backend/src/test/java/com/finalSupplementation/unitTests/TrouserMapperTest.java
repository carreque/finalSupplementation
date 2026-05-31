package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Trouser;
import com.finalSupplementation.utils.builders.TrouserBuilder;
import com.finalSupplementation.utils.builders.TrouserTOBuilder;
import com.finalSupplementation.utils.dto.TrouserTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;
import com.finalSupplementation.utils.mappers.TrouserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrouserMapperTest {

    private TrouserMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TrouserMapper();
    }

    @Test
    void shouldMapDTOToEntityCorrectly() {
        TrouserTO dto = new TrouserTOBuilder()
                .withName("Trouser1")
                .withDescription("Sport trousers")
                .withBrand(Brand.Brand1)
                .withPrice(45.0)
                .withMaterial(Material.COTTON)
                .withSize(Size.M)
                .withBuggy(true)
                .withShort(false)
                .withCharacteristics(List.of("Stretchy", "Durable"))
                .build();

        Trouser entity = mapper.mapToEntity(dto);

        assertEquals(dto.name(), entity.getName());
        assertEquals(dto.description(), entity.getDescription());
        assertEquals(dto.brand(), entity.getBrand());
        assertEquals(dto.price(), entity.getPrice());
        assertEquals(dto.material(), entity.getMaterial());
        assertEquals(dto.size(), entity.getSize());
        assertEquals(dto.isBuggy(), entity.getBuggy());
        assertEquals(dto.isShort(), entity.getShort());
        assertEquals(dto.characteristics(), entity.getCharacteristics());
    }

    @Test
    void shouldMapEntityToDTOCorrectlyAndComputeAverageReview() {
        Trouser entity = new TrouserBuilder()
                .withName("Trouser2")
                .withDescription("Casual trousers")
                .withBrand(Brand.Brand2)
                .withPrice(55.0)
                .withFeedback(List.of(
                        new Feedback("Ivy Cole", "Good", 3.0, Instant.now()),
                        new Feedback("Jack Long", "Soft", 4.0, Instant.now())
                ))
                .withMaterial(Material.POLYESTER)
                .withSize(Size.L)
                .withBuggy(false)
                .withShort(true)
                .withCharacteristics(List.of("Slim", "Lightweight"))
                .build();

        TrouserTO dto = mapper.mapToDTO(entity);

        assertEquals(entity.getName(), dto.name());
        assertEquals(entity.getDescription(), dto.description());
        assertEquals(entity.getBrand(), dto.brand());
        assertEquals(entity.getPrice(), dto.price());
        assertEquals(3.5, dto.review());
        assertEquals(entity.getMaterial(), dto.material());
        assertEquals(entity.getSize(), dto.size());
        assertEquals(entity.getBuggy(), dto.isBuggy());
        assertEquals(entity.getShort(), dto.isShort());
        assertEquals(entity.getCharacteristics(), dto.characteristics());
    }

    @Test
    void shouldReturnNullReviewWhenFeedbackListIsEmpty() {
        Trouser entity = new TrouserBuilder().withName("NoFeedback").build();

        TrouserTO dto = mapper.mapToDTO(entity);

        assertNull(dto.review());
    }

    @Test
    void shouldMapDTOListToEntityListCorrectly() {
        TrouserTO dto1 = new TrouserTOBuilder()
                .withName("T1")
                .withPrice(20.0)
                .build();

        TrouserTO dto2 = new TrouserTOBuilder()
                .withName("T2")
                .withPrice(30.0)
                .build();

        List<Trouser> result = mapper.mapListDTOToEntityList(List.of(dto1, dto2));

        assertEquals(2, result.size());

        assertEquals(dto1.name(), result.get(0).getName());
        assertEquals(dto1.price(), result.get(0).getPrice());

        assertEquals(dto2.name(), result.get(1).getName());
        assertEquals(dto2.price(), result.get(1).getPrice());
    }

    @Test
    void shouldMapEntityListToDTOListCorrectly() {
        Trouser entity1 = new TrouserBuilder()
                .withName("E1")
                .withPrice(25.0)
                .build();

        Trouser entity2 = new TrouserBuilder()
                .withName("E2")
                .withPrice(35.0)
                .build();

        List<TrouserTO> result = mapper.mapListEntitiesToDTO(List.of(entity1, entity2));

        assertEquals(2, result.size());

        assertEquals(entity1.getName(), result.get(0).name());
        assertEquals(entity1.getPrice(), result.get(0).price());

        assertEquals(entity2.getName(), result.get(1).name());
        assertEquals(entity2.getPrice(), result.get(1).price());
    }
}
