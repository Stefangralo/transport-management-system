package com.transportmanagement.shared.adapter.driven.persistence;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Saves domain objects over their entities. The ones without id are new.
 *
 * @param <T> domain object
 * @param <E> its entity
 */
@RequiredArgsConstructor
public class EntityStore<T, E extends BaseEntity> {

    private final JpaRepository<E, Long> jpa;
    private final Supplier<E> newEntity;
    private final Function<T, Long> id;
    private final BiConsumer<T, E> copy;
    private final Function<E, T> toDomain;

    public T save(T value) {
        E entity = id.apply(value) == null ? newEntity.get() : jpa.findById(id.apply(value)).orElseThrow();
        copy.accept(value, entity);
        return toDomain.apply(jpa.saveAndFlush(entity));
    }

    public void saveAll(List<T> values) {
        Map<Long, E> stored = jpa.findAllById(values.stream().map(id).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        jpa.saveAllAndFlush(values.stream()
                .map(value -> {
                    E entity = id.apply(value) == null ? newEntity.get() : stored.get(id.apply(value));
                    copy.accept(value, entity);
                    return entity;
                })
                .toList());
    }
}
