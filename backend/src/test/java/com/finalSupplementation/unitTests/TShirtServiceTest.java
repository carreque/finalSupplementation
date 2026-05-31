package com.finalSupplementation.unitTests;

import com.finalSupplementation.services.TShirtService;
import com.finalSupplementation.model.TShirt;
import com.finalSupplementation.persistence.TShirtRepository;
import com.finalSupplementation.utils.builders.TShirtBuilder;
import com.finalSupplementation.utils.builders.TShirtTOBuilder;
import com.finalSupplementation.utils.dto.TShirtTO;
import com.finalSupplementation.utils.enums.Collar;
import com.finalSupplementation.utils.mappers.TShirtMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TShirtServiceTest {

    private TShirtRepository repository;
    private TShirtMapper mapper;
    private TShirtService service;

    @BeforeEach
    void setup() {
        repository = mock(TShirtRepository.class);
        mapper = mock(TShirtMapper.class);
        service = new TShirtService(mapper, repository);
    }

    @Test
    void testGetAllReturnsMappedDTOs() {
        TShirt entity1 = new TShirtBuilder().withCollar(Collar.SHORT).build();
        TShirt entity2 = new TShirtBuilder().withCollar(Collar.TURTLENECK).build();

        List<TShirt> entities = List.of(entity1, entity2);

        when(repository.findAll()).thenReturn(entities);

        TShirtTO dto1 = new TShirtTOBuilder().withCollar(Collar.SHORT).build();
        TShirtTO dto2 = new TShirtTOBuilder().withCollar(Collar.TURTLENECK).build();

        when(mapper.mapListEntitiesToDTO(entities)).thenReturn(List.of(dto1, dto2));

        List<TShirtTO> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository).findAll();
        verify(mapper).mapListEntitiesToDTO(entities);
    }

    @Test
    void testGetExistingTShirtById() {
        UUID id = UUID.randomUUID();

        TShirt entity = new TShirtBuilder().withCollar(Collar.SHORT).build();
        TShirtTO dto = new TShirtTOBuilder().withCollar(Collar.SHORT).build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.mapToDTO(entity)).thenReturn(dto);

        TShirtTO result = service.get(id);

        assertNotNull(result);
        verify(repository).findById(id);
        verify(mapper).mapToDTO(entity);
    }

    @Test
    void testGetNonExistingTShirtByIdThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.get(id));
    }

    @Test
    void testCreateTShirtCallsRepositorySave() {
        TShirtTO dto = new TShirtTOBuilder().withCollar(Collar.TURTLENECK).build();
        TShirt entity = new TShirtBuilder().withCollar(Collar.TURTLENECK).build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.create(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testUpdateTShirtCallsRepositorySave() {
        TShirtTO dto = new TShirtTOBuilder().withCollar(Collar.LONG).build();
        TShirt entity = new TShirtBuilder().withCollar(Collar.LONG).build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.update(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testDeleteByIdExistingTShirt() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(repository).deleteById(id);
    }

    @Test
    void testDeleteByIdNonExistingTShirtThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.deleteById(id));
    }

    @Test
    void testCreateTShirtHandlesDataAccessException() {
        TShirtTO dto = new TShirtTOBuilder().build();

        when(mapper.mapToEntity(dto)).thenThrow(new DataAccessException("DB error") {});

        assertThrows(ResponseStatusException.class, () -> service.create(dto));
    }
}