package com.finalSupplementation.unitTests;

import com.finalSupplementation.services.TrouserService;
import com.finalSupplementation.model.Trouser;
import com.finalSupplementation.persistence.TrouserRepository;
import com.finalSupplementation.utils.builders.TrouserBuilder;
import com.finalSupplementation.utils.builders.TrouserTOBuilder;
import com.finalSupplementation.utils.dto.TrouserTO;
import com.finalSupplementation.utils.mappers.TrouserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrouserServiceTest {

    private TrouserRepository repository;
    private TrouserMapper mapper;
    private TrouserService service;

    @BeforeEach
    void setup() {
        repository = mock(TrouserRepository.class);
        mapper = mock(TrouserMapper.class);
        service = new TrouserService(mapper, repository);
    }

    @Test
    void testGetAllReturnsMappedDTOs() {
        Trouser entity1 = new TrouserBuilder().withBuggy(true).withShort(false).build();
        Trouser entity2 = new TrouserBuilder().withBuggy(false).withShort(true).build();

        List<Trouser> entities = List.of(entity1, entity2);

        when(repository.findAll()).thenReturn(entities);

        TrouserTO dto1 = new TrouserTOBuilder().withBuggy(true).withShort(false).build();
        TrouserTO dto2 = new TrouserTOBuilder().withBuggy(false).withShort(true).build();

        when(mapper.mapListEntitiesToDTO(entities)).thenReturn(List.of(dto1, dto2));

        List<TrouserTO> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository).findAll();
        verify(mapper).mapListEntitiesToDTO(entities);
    }

    @Test
    void testGetExistingTrouserById() {
        UUID id = UUID.randomUUID();

        Trouser entity = new TrouserBuilder().withBuggy(true).withShort(false).build();
        TrouserTO dto = new TrouserTOBuilder().withBuggy(true).withShort(false).build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.mapToDTO(entity)).thenReturn(dto);

        TrouserTO result = service.get(id);

        assertNotNull(result);
        verify(repository).findById(id);
        verify(mapper).mapToDTO(entity);
    }

    @Test
    void testGetNonExistingTrouserByIdThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.get(id));
    }

    @Test
    void testCreateTrouserCallsRepositorySave() {
        TrouserTO dto = new TrouserTOBuilder().withBuggy(true).build();
        Trouser entity = new TrouserBuilder().withBuggy(true).build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.create(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testUpdateTrouserCallsRepositorySave() {
        TrouserTO dto = new TrouserTOBuilder().withShort(true).build();
        Trouser entity = new TrouserBuilder().withShort(true).build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.update(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testDeleteByIdExistingTrouser() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(repository).deleteById(id);
    }

    @Test
    void testDeleteByIdNonExistingTrouserThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.deleteById(id));
    }

    @Test
    void testCreateTrouserHandlesDataAccessException() {
        TrouserTO dto = new TrouserTOBuilder().build();

        when(mapper.mapToEntity(dto)).thenThrow(new DataAccessException("DB error") {});

        assertThrows(ResponseStatusException.class, () -> service.create(dto));
    }
}