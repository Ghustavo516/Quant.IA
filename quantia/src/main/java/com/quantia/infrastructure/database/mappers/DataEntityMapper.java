package com.quantia.infrastructure.database.mappers;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Component
public class DataEntityMapper {

    public Date toDate(LocalDateTime data) {
        return data == null ? null : Date.from(data.atZone(ZoneId.systemDefault()).toInstant());
    }
}
