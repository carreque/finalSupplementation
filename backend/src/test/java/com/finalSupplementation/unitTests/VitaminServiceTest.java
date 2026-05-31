package com.finalSupplementation.unitTests;

import com.finalSupplementation.services.VitaminService;
import com.finalSupplementation.model.Vitamin;
import com.finalSupplementation.persistence.VitaminRepository;
import com.finalSupplementation.utils.builders.VitaminBuilder;
import com.finalSupplementation.utils.builders.VitaminTOBuilder;
import com.finalSupplementation.utils.dto.VitaminTO;
import com.finalSupplementation.utils.mappers.VitaminMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VitaminServiceTest {

    private VitaminRepository repository;
    private VitaminMapper mapper;
    private VitaminService service;

    @BeforeEach
    void setup() {
        repository = mock(VitaminRepository.class);
        mapper = mock(VitaminMapper.class);
        service = new VitaminService(mapper, repository);
    }

    @Test
    void testGetAllReturnsMappedDTOs() {
        Vitamin entity1 = new VitaminBuilder().withVitamins(List.of("A", "C")).build();
        Vitamin entity2 = new VitaminBuilder().withVitamins(List.of("D")).build();
        List<Vitamin> entities = List.of(entity1, entity2);

        when(repository.findAll()).thenReturn(entities);

        VitaminTO dto1 = new VitaminTOBuilder().withVitamins(List.of("A", "C")).build();
        VitaminTO dto2 = new VitaminTOBuilder().withVitamins(List.of("D")).build();

        when(mapper.mapListEntitiesToDTO(entities)).thenReturn(List.of(dto1, dto2));

        List<VitaminTO> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository).findAll();
        verify(mapper).mapListEntitiesToDTO(entities);
    }

    @Test
    void testGetExistingVitaminById() {
        UUID id = UUID.randomUUID();

        Vitamin entity = new VitaminBuilder().withVitamins(List.of("B12")).build();
        VitaminTO dto = new VitaminTOBuilder().withVitamins(List.of("B12")).build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.mapToDTO(entity)).thenReturn(dto);

        VitaminTO result = service.get(id);

        assertNotNull(result);
        verify(repository).findById(id);
        verify(mapper).mapToDTO(entity);
    }

    @Test
    void testGetNonExistingVitaminByIdThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.get(id));
    }

    @Test
    void testCreateVitaminCallsRepositorySave() {
        VitaminTO dto = new VitaminTOBuilder().withVitamins(List.of("C")).build();
        Vitamin entity = new VitaminBuilder().withVitamins(List.of("C")).build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.create(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testUpdateVitaminCallsRepositorySave() {
        VitaminTO dto = new VitaminTOBuilder().withVitamins(List.of("D")).build();
        Vitamin entity = new VitaminBuilder().withVitamins(List.of("D")).build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.update(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testDeleteByIdExistingVitamin() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(repository).deleteById(id);
    }

    @Test
    void testDeleteByIdNonExistingVitaminThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.deleteById(id));
    }

    @Test
    void testCreateVitaminHandlesDataAccessException() {
        VitaminTO dto = new VitaminTOBuilder().build();

        when(mapper.mapToEntity(dto)).thenThrow(new DataAccessException("DB error") {});

        assertThrows(ResponseStatusException.class, () -> service.create(dto));
    }
}