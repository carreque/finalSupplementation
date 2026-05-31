package com.finalSupplementation.unitTests;

import com.finalSupplementation.services.ProteinService;
import com.finalSupplementation.model.Protein;
import com.finalSupplementation.persistence.ProteinRepository;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.builders.ProteinTOBuilder;
import com.finalSupplementation.utils.dto.ProteinTO;
import com.finalSupplementation.utils.mappers.ProteinMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProteinServiceTest {

    private ProteinRepository repository;
    private ProteinMapper mapper;
    private ProteinService service;

    @BeforeEach
    void setup() {
        repository = mock(ProteinRepository.class);
        mapper = mock(ProteinMapper.class);
        service = new ProteinService(mapper, repository);
    }

    @Test
    void testGetAllReturnsMappedDTOs() {
        Protein entity1 = new ProteinBuilder().withFlavour("chocolate").build();
        Protein entity2 = new ProteinBuilder().withFlavour("vanilla").build();
        List<Protein> entities = List.of(entity1, entity2);

        when(repository.findAll()).thenReturn(entities);

        ProteinTO dto1 = new ProteinTOBuilder().withFlavour("chocolate").build();
        ProteinTO dto2 = new ProteinTOBuilder().withFlavour("vanilla").build();

        when(mapper.mapListEntitiesToDTO(entities)).thenReturn(List.of(dto1, dto2));

        List<ProteinTO> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).mapListEntitiesToDTO(entities);
    }

    @Test
    void testGetExistingProteinById() {
        UUID id = UUID.randomUUID();

        Protein entity = new ProteinBuilder().withFlavour("chocolate").build();
        ProteinTO dto = new ProteinTOBuilder().withFlavour("chocolate").build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.mapToDTO(entity)).thenReturn(dto);

        ProteinTO result = service.get(id);

        assertNotNull(result);
        verify(repository).findById(id);
        verify(mapper).mapToDTO(entity);
    }

    @Test
    void testGetNonExistingProteinByIdThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.get(id));
    }

    @Test
    void testCreateProteinCallsRepositorySave() {
        ProteinTO dto = new ProteinTOBuilder().withFlavour("chocolate").build();
        Protein entity = new ProteinBuilder().withFlavour("chocolate").build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.create(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testUpdateProteinCallsRepositorySave() {
        ProteinTO dto = new ProteinTOBuilder().withFlavour("vanilla").build();
        Protein entity = new ProteinBuilder().withFlavour("vanilla").build();

        when(mapper.mapToEntity(dto)).thenReturn(entity);

        service.update(dto);

        verify(repository).save(entity);
        verify(mapper).mapToEntity(dto);
    }

    @Test
    void testDeleteByIdExistingProtein() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(true);

        service.deleteById(id);

        verify(repository).deleteById(id);
    }

    @Test
    void testDeleteByIdNonExistingProteinThrowsException() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.deleteById(id));
    }
}