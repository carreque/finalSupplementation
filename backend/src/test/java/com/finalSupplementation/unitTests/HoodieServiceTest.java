package com.finalSupplementation.unitTests;

import com.finalSupplementation.services.HoodieService;
import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.persistence.HoodieRepository;
import com.finalSupplementation.utils.builders.HoodieBuilder;
import com.finalSupplementation.utils.builders.HoodieTOBuilder;
import com.finalSupplementation.utils.dto.HoodieTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.mappers.HoodieMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HoodieServiceTest {

    private HoodieRepository repository;
    private HoodieMapper mapper;
    private HoodieService service;

    @BeforeEach
    void setup() {
        repository = mock(HoodieRepository.class);
        mapper = mock(HoodieMapper.class);
        service = new HoodieService(mapper, repository);
    }

    @Test
    void testGetAllReturnsMappedDTOs() {
        Hoodie entity1 = new HoodieBuilder().withName("name1").build();
        Hoodie entity2 = new HoodieBuilder().withName("name2").build();
        List<Hoodie> entities = List.of(entity1, entity2);
        when(repository.findAll()).thenReturn(entities);

        HoodieTO dto1 = new HoodieTOBuilder().withName("name1").build();
        HoodieTO dto2 = new HoodieTOBuilder().withName("name2").build();
        when(mapper.mapListEntitiesToDTO(entities)).thenReturn(List.of(dto1, dto2));

        List<HoodieTO> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void testGetExistingHoodieById() {
        UUID id = UUID.randomUUID();
        Hoodie entity = new HoodieBuilder().withName("name1").withBrand(Brand.Brand1).build();
        HoodieTO dto = new HoodieTOBuilder().withName("name1").withBrand(Brand.Brand1).withReview(5.2).build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.mapToDTO(entity)).thenReturn(dto);

        HoodieTO result = service.get(id);
        assertNotNull(result);
        verify(repository).findById(id);
    }

    @Test
    void testGetNonExistingHoodieByIdThrowsException() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.get(id));
    }

    @Test
    void testCreateHoodieCallsRepositorySave() {
        HoodieTO dto = new HoodieTOBuilder().withName("name1").withReview(4.2).build();
        Hoodie entity = new HoodieBuilder().withName("name1").build();
        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.create(dto);

        verify(repository).save(entity);
    }

    @Test
    void testDeleteByIdExistingHoodie() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(repository).deleteById(id);
    }

    @Test
    void testDeleteByIdNonExistingHoodieThrowsException() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.deleteById(id));
    }
}