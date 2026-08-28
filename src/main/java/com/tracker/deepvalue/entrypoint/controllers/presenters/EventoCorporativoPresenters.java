package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.EventoCorporativoRequestDto;
import com.tracker.deepValueDomain.gen.model.EventoCorporativoResponseDto;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.EventoCorporativoDtoMappers;

public class EventoCorporativoPresenters {

    public static EventoCorporativoDomain toEventoCorporativoDomain(EventoCorporativoRequestDto eventoCorporativoRequestDto){
        return EventoCorporativoDtoMappers.INSTANCE.toEventoCorporativoDomain(eventoCorporativoRequestDto);
    }

    public static EventoCorporativoResponseDto toEventoCorporativoResponseDto(EventoCorporativoDomain domain){
        return EventoCorporativoDtoMappers.INSTANCE.toEventoCorporativoResponseDto(domain);
    }
}
