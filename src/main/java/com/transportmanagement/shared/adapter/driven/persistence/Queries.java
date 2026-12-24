package com.transportmanagement.shared.adapter.driven.persistence;

import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.function.Function;
import lombok.experimental.UtilityClass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

/** Building blocks for lists. A filter without a value matches everything. */
@UtilityClass
public class Queries {

    public <E> Specification<E> equal(String attribute, Object value) {
        return (root, query, cb) -> value == null
                ? cb.conjunction()
                : cb.equal(path(root, attribute), value);
    }

    public <E> Specification<E> has(String collection, Object element) {
        return (root, query, cb) -> element == null
                ? cb.conjunction()
                : cb.isMember(element, root.<Collection<Object>>get(collection));
    }

    public <E> Specification<E> from(String attribute, Instant start) {
        return (root, query, cb) -> start == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(Queries.<Instant>path(root, attribute), start);
    }

    public <E> Specification<E> before(String attribute, Instant end) {
        return (root, query, cb) -> end == null
                ? cb.conjunction()
                : cb.lessThan(Queries.<Instant>path(root, attribute), end);
    }

    /** Case-insensitive "contains" on any of the attributes. */
    public <E> Specification<E> contains(String text, String... attributes) {
        return (root, query, cb) -> {
            if (text == null || text.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + escape(text.trim().toLowerCase(Locale.ROOT)) + "%";
            return cb.or(Arrays.stream(attributes)
                    .map(attribute -> cb.like(cb.lower(Queries.<String>path(root, attribute)), pattern, '\\'))
                    .toArray(Predicate[]::new));
        };
    }

    public Pageable pageable(PageQuery page, String... sortAttributes) {
        return PageRequest.of(page.page(), page.size(), Sort.by(sortAttributes));
    }

    public <E, T> PageResult<T> result(Page<E> page, Function<E, T> mapper) {
        return new PageResult<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    /** "address.city" is the city inside the address. */
    private <T> Path<T> path(Path<?> root, String attribute) {
        Path<?> path = root;
        for (String name : attribute.split("\\.")) {
            path = path.get(name);
        }
        @SuppressWarnings("unchecked")
        Path<T> typed = (Path<T>) path;
        return typed;
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
