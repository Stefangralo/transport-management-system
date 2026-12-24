package com.transportmanagement.point.application.port.driving;

import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.point.domain.PointType;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;

public interface ManagePointsUseCase {

    PageResult<OperationalPoint> list(String text, PointType type, Boolean active, PageQuery page);

    OperationalPoint get(long id);

    OperationalPoint create(PointCommand command);

    OperationalPoint update(long id, PointCommand command);

    void delete(long id);
}
