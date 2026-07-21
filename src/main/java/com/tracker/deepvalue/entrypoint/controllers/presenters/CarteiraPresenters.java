package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.CarteiraDtoMappers;

import java.util.List;

public class CarteiraPresenters {

    public static CarteiraDomain toCarteiraDomain(CarteiraRequestDto carteiraRequestDto){
        return CarteiraDtoMappers.INSTANCE.toCarteiraDomain(carteiraRequestDto);
    }

    public static CarteiraResponseDto toCarteiraResponseDto(CarteiraDomain carteiraDomain){
        return CarteiraDtoMappers.INSTANCE.toCarteiraResponseDto(carteiraDomain);
    }

    public static List<CarteiraResponseDto> toCarteiraResponseDtoList(List<CarteiraDomain> carteiraDomainList){
        return CarteiraDtoMappers.INSTANCE.toListCarteiraResponseDto(carteiraDomainList);
    }
}
