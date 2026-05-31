package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Protein;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.builders.ProteinTOBuilder;
import com.finalSupplementation.utils.dto.ProteinTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.mappers.ProteinMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProteinMapperTest {

    private ProteinMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ProteinMapper();
    }

    @Test
    void shouldMapDTOToEntityCorrectly() {
        ProteinTO dto = new ProteinTOBuilder()
                .withName("Protein1")
                .withDescription("Whey protein")
                .withBrand(Brand.Brand1)
                .withPrice(29.99)
                .withIngredients(List.of("Whey", "Cocoa"))
                .withFlavour("Chocolate")
                .withVegan(false)
                .withNational(true)
                .withIsolate(true)
                .withCharacteristics(List.of("High protein", "Low fat"))
                .build();

        Protein entity = mapper.mapToEntity(dto);

        assertEquals(dto.name(), entity.getName());
        assertEquals(dto.description(), entity.getDescription());
        assertEquals(dto.price(), entity.getPrice());
        assertEquals(dto.ingredients(), entity.getIngredients());
        assertEquals(dto.flavour(), entity.getFlavour());
        assertEquals(dto.isVegan(), entity.getVegan());
        assertEquals(dto.isNational(), entity.getNational());
        assertEquals(dto.isIsolate(), entity.getIsolate());
        assertEquals(dto.characteristics(), entity.getCharacteristics());
    }

    @Test
    void shouldMapEntityToDTOCorrectlyAndComputeAverageReview() {
        Protein entity = new ProteinBuilder()
                .withName("Protein2")
                .withDescription("Isolate protein")
                .withBrand(Brand.Brand2)
                .withPrice(39.99)
                .withFeedback(List.of(
                        new Feedback("Alice Smith", "Good", 4.0, Instant.now()),
                        new Feedback("Bob Jones", "Smooth", 5.0, Instant.now())
                ))
                .withIngredients(List.of("Isolate", "Vanilla"))
                .withFlavour("Vanilla")
                .withVegan(true)
                .withNational(false)
                .withIsolate(true)
                .withCharacteristics(List.of("Isolate", "Fast absorb"))
                .build();

        ProteinTO dto = mapper.mapToDTO(entity);

        assertEquals(entity.getName(), dto.name());
        assertEquals(entity.getDescription(), dto.description());
        assertEquals(entity.getBrand(), dto.brand());
        assertEquals(entity.getPrice(), dto.price());
        assertEquals(4.5, dto.review());
        assertEquals(entity.getIngredients(), dto.ingredients());
        assertEquals(entity.getFlavour(), dto.flavour());
        assertEquals(entity.getVegan(), dto.isVegan());
        assertEquals(entity.getNational(), dto.isNational());
        assertEquals(entity.getIsolate(), dto.isIsolate());
        assertEquals(entity.getCharacteristics(), dto.characteristics());
    }

    @Test
    void shouldReturnNullReviewWhenFeedbackListIsEmpty() {
        Protein entity = new ProteinBuilder().withName("NoFeedback").build();

        ProteinTO dto = mapper.mapToDTO(entity);

        assertNull(dto.review());
    }

    @Test
    void shouldMapDTOListToEntityListCorrectly() {
        ProteinTO dto1 = new ProteinTOBuilder()
                .withName("P1")
                .withPrice(10.0)
                .build();

        ProteinTO dto2 = new ProteinTOBuilder()
                .withName("P2")
                .withPrice(20.0)
                .build();

        List<Protein> result = mapper.mapListDTOToEntityList(List.of(dto1, dto2));

        assertEquals(2, result.size());

        assertEquals(dto1.name(), result.get(0).getName());
        assertEquals(dto1.price(), result.get(0).getPrice());

        assertEquals(dto2.name(), result.get(1).getName());
        assertEquals(dto2.price(), result.get(1).getPrice());
    }

    @Test
    void shouldMapEntityListToDTOListCorrectly() {
        Protein entity1 = new ProteinBuilder()
                .withName("E1")
                .withPrice(15.0)
                .build();

        Protein entity2 = new ProteinBuilder()
                .withName("E2")
                .withPrice(25.0)
                .build();

        List<ProteinTO> result = mapper.mapListEntitiesToDTO(List.of(entity1, entity2));

        assertEquals(2, result.size());

        assertEquals(entity1.getName(), result.get(0).name());
        assertEquals(entity1.getPrice(), result.get(0).price());

        assertEquals(entity2.getName(), result.get(1).name());
        assertEquals(entity2.getPrice(), result.get(1).price());
    }
}
