package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.utils.builders.HoodieBuilder;
import com.finalSupplementation.utils.builders.HoodieTOBuilder;
import com.finalSupplementation.utils.dto.HoodieTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;
import com.finalSupplementation.utils.mappers.HoodieMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HoodieMapperTest {

    private HoodieMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new HoodieMapper();
    }

    @Test
    void shouldMapDTOToEntityCorrectly() {
        HoodieTO dto = new HoodieTOBuilder()
                .withName("Hoodie1")
                .withDescription("Warm hoodie")
                .withBrand(Brand.Brand1)
                .withPrice(59.99)
                .withMaterial(Material.COTTON)
                .withSize(Size.M)
                .withHasHoodie(true)
                .withHasPockets(true)
                .withCharacteristics(List.of("Warm", "Waterproof"))
                .build();

        Hoodie entity = mapper.mapToEntity(dto);

        assertEquals(dto.name(), entity.getName());
        assertEquals(dto.description(), entity.getDescription());
        assertEquals(dto.brand(), entity.getBrand());
        assertEquals(dto.price(), entity.getPrice());
        assertEquals(dto.material(), entity.getMaterial());
        assertEquals(dto.size(), entity.getSize());
        assertEquals(dto.hasHoodie(), entity.getHasHoodie());
        assertEquals(dto.hasPockets(), entity.getHasPockets());
        assertEquals(dto.characteristics(), entity.getCharacteristics());
    }

    @Test
    void shouldMapEntityToDTOCorrectlyAndComputeAverageReview() {
        Hoodie entity = new HoodieBuilder()
                .withName("Hoodie2")
                .withDescription("Cool hoodie")
                .withBrand(Brand.Brand1)
                .withPrice(49.99)
                .withFeedback(List.of(
                        new Feedback("Eve Adams", "Nice", 4.0, Instant.now()),
                        new Feedback("Frank Hill", "Soft", 4.5, Instant.now())
                ))
                .withMaterial(Material.POLYESTER)
                .withSize(Size.L)
                .withHasHoodie(true)
                .withHasPockets(false)
                .withCharacteristics(List.of("Slim fit", "Soft"))
                .build();

        HoodieTO dto = mapper.mapToDTO(entity);

        assertEquals(entity.getName(), dto.name());
        assertEquals(entity.getDescription(), dto.description());
        assertEquals(entity.getBrand(), dto.brand());
        assertEquals(entity.getPrice(), dto.price());
        assertEquals(4.25, dto.review());
        assertEquals(entity.getMaterial(), dto.material());
        assertEquals(entity.getSize(), dto.size());
        assertEquals(entity.getHasHoodie(), dto.hasHoodie());
        assertEquals(entity.getHasPockets(), dto.hasPockets());
        assertEquals(entity.getCharacteristics(), dto.characteristics());
    }

    @Test
    void shouldReturnNullReviewWhenFeedbackListIsEmpty() {
        Hoodie entity = new HoodieBuilder().withName("NoFeedback").build();

        HoodieTO dto = mapper.mapToDTO(entity);

        assertNull(dto.review());
    }

    @Test
    void shouldMapDTOListToEntityListCorrectly() {
        HoodieTO dto1 = new HoodieTOBuilder()
                .withName("H1")
                .withBrand(Brand.Brand1)
                .build();

        HoodieTO dto2 = new HoodieTOBuilder()
                .withName("H2")
                .withBrand(Brand.Brand2)
                .build();

        List<Hoodie> result = mapper.mapListDTOToEntityList(List.of(dto1, dto2));

        assertEquals(2, result.size());

        assertEquals(dto1.name(), result.get(0).getName());
        assertEquals(dto1.brand(), result.get(0).getBrand());

        assertEquals(dto2.name(), result.get(1).getName());
        assertEquals(dto2.brand(), result.get(1).getBrand());
    }

    @Test
    void shouldMapEntityListToDTOListCorrectly() {
        Hoodie entity1 = new HoodieBuilder()
                .withName("E1")
                .withBrand(Brand.Brand1)
                .build();

        Hoodie entity2 = new HoodieBuilder()
                .withName("E2")
                .withBrand(Brand.Brand2)
                .build();

        List<HoodieTO> result = mapper.mapListEntitiesToDTO(List.of(entity1, entity2));

        assertEquals(2, result.size());

        assertEquals(entity1.getName(), result.get(0).name());
        assertEquals(entity1.getBrand(), result.get(0).brand());

        assertEquals(entity2.getName(), result.get(1).name());
        assertEquals(entity2.getBrand(), result.get(1).brand());
    }
}
