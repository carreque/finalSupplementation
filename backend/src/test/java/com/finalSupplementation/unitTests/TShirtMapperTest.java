package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.TShirt;
import com.finalSupplementation.utils.builders.TShirtBuilder;
import com.finalSupplementation.utils.builders.TShirtTOBuilder;
import com.finalSupplementation.utils.dto.TShirtTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Collar;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;
import com.finalSupplementation.utils.mappers.TShirtMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TShirtMapperTest {

    private TShirtMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TShirtMapper();
    }

    @Test
    void shouldMapDTOToEntityCorrectly() {
        TShirtTO dto = new TShirtTOBuilder()
                .withName("TShirt1")
                .withDescription("Sport t-shirt")
                .withBrand(Brand.Brand1)
                .withPrice(25.0)
                .withMaterial(Material.COTTON)
                .withSize(Size.M)
                .withCollar(Collar.TURTLENECK)
                .withCharacteristics(List.of("Breathable", "Lightweight"))
                .build();

        TShirt entity = mapper.mapToEntity(dto);

        assertEquals(dto.name(), entity.getName());
        assertEquals(dto.description(), entity.getDescription());
        assertEquals(dto.brand(), entity.getBrand());
        assertEquals(dto.price(), entity.getPrice());
        assertEquals(dto.material(), entity.getMaterial());
        assertEquals(dto.size(), entity.getSize());
        assertEquals(dto.collar(), entity.getCollar());
        assertEquals(dto.characteristics(), entity.getCharacteristics());
    }

    @Test
    void shouldMapEntityToDTOCorrectlyAndComputeAverageReview() {
        TShirt entity = new TShirtBuilder()
                .withName("TShirt2")
                .withDescription("Casual t-shirt")
                .withBrand(Brand.Brand2)
                .withPrice(30.0)
                .withFeedback(List.of(
                        new Feedback("Gina Park", "Good", 4.0, Instant.now()),
                        new Feedback("Hank Wood", "Soft", 4.4, Instant.now())
                ))
                .withMaterial(Material.POLYESTER)
                .withSize(Size.L)
                .withCollar(Collar.TURTLENECK)
                .withCharacteristics(List.of("Slim fit", "Casual"))
                .build();

        TShirtTO dto = mapper.mapToDTO(entity);

        assertEquals(entity.getName(), dto.name());
        assertEquals(entity.getDescription(), dto.description());
        assertEquals(entity.getBrand(), dto.brand());
        assertEquals(entity.getPrice(), dto.price());
        assertEquals(4.2, dto.review());
        assertEquals(entity.getMaterial(), dto.material());
        assertEquals(entity.getSize(), dto.size());
        assertEquals(entity.getCollar(), dto.collar());
        assertEquals(entity.getCharacteristics(), dto.characteristics());
    }

    @Test
    void shouldReturnNullReviewWhenFeedbackListIsEmpty() {
        TShirt entity = new TShirtBuilder().withName("NoFeedback").build();

        TShirtTO dto = mapper.mapToDTO(entity);

        assertNull(dto.review());
    }

    @Test
    void shouldMapDTOListToEntityListCorrectly() {
        TShirtTO dto1 = new TShirtTOBuilder()
                .withName("TS1")
                .withPrice(10.0)
                .build();

        TShirtTO dto2 = new TShirtTOBuilder()
                .withName("TS2")
                .withPrice(20.0)
                .build();

        List<TShirt> result = mapper.mapListDTOToEntityList(List.of(dto1, dto2));

        assertEquals(2, result.size());

        assertEquals(dto1.name(), result.get(0).getName());
        assertEquals(dto1.price(), result.get(0).getPrice());

        assertEquals(dto2.name(), result.get(1).getName());
        assertEquals(dto2.price(), result.get(1).getPrice());
    }

    @Test
    void shouldMapEntityListToDTOListCorrectly() {
        TShirt entity1 = new TShirtBuilder()
                .withName("E1")
                .withPrice(15.0)
                .build();

        TShirt entity2 = new TShirtBuilder()
                .withName("E2")
                .withPrice(25.0)
                .build();

        List<TShirtTO> result = mapper.mapListEntitiesToDTO(List.of(entity1, entity2));

        assertEquals(2, result.size());

        assertEquals(entity1.getName(), result.get(0).name());
        assertEquals(entity1.getPrice(), result.get(0).price());

        assertEquals(entity2.getName(), result.get(1).name());
        assertEquals(entity2.getPrice(), result.get(1).price());
    }
}
