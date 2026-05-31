package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Vitamin;
import com.finalSupplementation.utils.builders.VitaminBuilder;
import com.finalSupplementation.utils.builders.VitaminTOBuilder;
import com.finalSupplementation.utils.dto.VitaminTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.mappers.VitaminMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VitaminMapperTest {

    private VitaminMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new VitaminMapper();
    }

    @Test
    void shouldMapDTOToEntityCorrectly() {
        VitaminTO dto = new VitaminTOBuilder()
                .withName("Vitamin1")
                .withDescription("Daily vitamins")
                .withBrand(Brand.Brand2)
                .withPrice(19.99)
                .withIngredients(List.of("A", "B", "C"))
                .withVitamins(List.of("VitA", "VitB"))
                .withVegan(true)
                .withNational(false)
                .withCharacteristics(List.of("Immune boost", "Natural"))
                .build();

        Vitamin entity = mapper.mapToEntity(dto);

        assertEquals(dto.name(), entity.getName());
        assertEquals(dto.description(), entity.getDescription());
        assertEquals(dto.brand(), entity.getBrand());
        assertEquals(dto.price(), entity.getPrice());
        assertEquals(dto.ingredients(), entity.getIngredients());
        assertEquals(dto.vitamins(), entity.getVitamins());
        assertEquals(dto.isVegan(), entity.getVegan());
        assertEquals(dto.isNational(), entity.getNational());
        assertEquals(dto.characteristics(), entity.getCharacteristics());
    }

    @Test
    void shouldMapEntityToDTOCorrectlyAndComputeAverageReview() {
        Vitamin entity = new VitaminBuilder()
                .withName("Vitamin2")
                .withDescription("Immune support")
                .withBrand(Brand.Brand1)
                .withPrice(24.99)
                .withFeedback(List.of(
                        new Feedback("Carla Lee", "Nice", 3.0, Instant.now()),
                        new Feedback("Dan King", "Works", 5.0, Instant.now())
                ))
                .withIngredients(List.of("D", "Zinc"))
                .withVitamins(List.of("VitD"))
                .withVegan(false)
                .withNational(true)
                .withCharacteristics(List.of("D3", "Zinc support"))
                .build();

        VitaminTO dto = mapper.mapToDTO(entity);

        assertEquals(entity.getName(), dto.name());
        assertEquals(entity.getDescription(), dto.description());
        assertEquals(entity.getBrand(), dto.brand());
        assertEquals(entity.getPrice(), dto.price());
        assertEquals(4.0, dto.review());
        assertEquals(entity.getIngredients(), dto.ingredients());
        assertEquals(entity.getVitamins(), dto.vitamins());
        assertEquals(entity.getVegan(), dto.isVegan());
        assertEquals(entity.getNational(), dto.isNational());
        assertEquals(entity.getCharacteristics(), dto.characteristics());
    }

    @Test
    void shouldReturnNullReviewWhenFeedbackListIsEmpty() {
        Vitamin entity = new VitaminBuilder().withName("NoFeedback").build();

        VitaminTO dto = mapper.mapToDTO(entity);

        assertNull(dto.review());
    }

    @Test
    void shouldMapDTOListToEntityListCorrectly() {
        VitaminTO dto1 = new VitaminTOBuilder()
                .withName("V1")
                .withPrice(10.0)
                .build();

        VitaminTO dto2 = new VitaminTOBuilder()
                .withName("V2")
                .withPrice(20.0)
                .build();

        List<Vitamin> result = mapper.mapListDTOToEntityList(List.of(dto1, dto2));

        assertEquals(2, result.size());

        assertEquals(dto1.name(), result.get(0).getName());
        assertEquals(dto1.price(), result.get(0).getPrice());

        assertEquals(dto2.name(), result.get(1).getName());
        assertEquals(dto2.price(), result.get(1).getPrice());
    }

    @Test
    void shouldMapEntityListToDTOListCorrectly() {
        Vitamin entity1 = new VitaminBuilder()
                .withName("E1")
                .withPrice(15.0)
                .build();

        Vitamin entity2 = new VitaminBuilder()
                .withName("E2")
                .withPrice(25.0)
                .build();

        List<VitaminTO> result = mapper.mapListEntitiesToDTO(List.of(entity1, entity2));

        assertEquals(2, result.size());

        assertEquals(entity1.getName(), result.get(0).name());
        assertEquals(entity1.getPrice(), result.get(0).price());

        assertEquals(entity2.getName(), result.get(1).name());
        assertEquals(entity2.getPrice(), result.get(1).price());
    }
}
