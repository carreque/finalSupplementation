package com.finalSupplementation.utils.mappers;

import java.util.List;

public interface IMapper <T,K>{
    T mapToEntity(K dto);

    List<T> mapListDTOToEntityList(List<K> dtos);

    K mapToDTO(T entity);

    List<K> mapListEntitiesToDTO(List<T> entities);
}
