package com.transportmanagement.point.application.port.driven;

import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.point.domain.PointType;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PointRepository {

    /** Sorted by code. Null filters match everything. */
    PageResult<OperationalPoint> find(String text, PointType type, Boolean active, PageQuery page);

    Optional<OperationalPoint> findById(long id);

    List<OperationalPoint> findByIds(Collection<Long> ids);

    List<OperationalPoint> findByCodes(Collection<Code> codes);

    Map<Code, Long> idsByCode();

    boolean existsByCode(Code code);

    /** Inserts when the id is null; otherwise updates. */
    OperationalPoint save(OperationalPoint point);

    /** Same as save, for many at once. */
    void saveAll(List<OperationalPoint> points);

    void delete(long id);
}
