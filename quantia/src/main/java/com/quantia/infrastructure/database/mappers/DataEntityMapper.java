package com.quantia.infrastructure.database.mappers;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.springframework.stereotype.Component;

@Component
public class DataEntityMapper {

    public Date toDate(LocalDateTime data) {
        return data == null ? null : Date.from(data.atZone(ZoneId.systemDefault()).toInstant());
    }
}
