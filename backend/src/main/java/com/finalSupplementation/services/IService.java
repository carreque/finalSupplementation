package com.finalSupplementation.services;

import org.springframework.data.crossstore.ChangeSetPersister;

import java.util.UUID;

public interface IService<T>{

    void create(T entity) throws Exception;

    void update(T entity) throws Exception;

    T get(UUID id) throws ChangeSetPersister.NotFoundException;

    void deleteById(UUID id);
}
