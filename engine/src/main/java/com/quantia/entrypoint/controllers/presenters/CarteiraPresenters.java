package com.quantia.entrypoint.controllers.presenters;


import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.entrypoint.controllers.mappers.CarteiraDtoMappers;

public class CarteiraPresenters {

    public static CarteiraDomain toCarteiraDomain(CarteiraRequestDto carteiraRequestDto){
        return CarteiraDtoMappers.INSTANCE.toCarteiraDomain(carteiraRequestDto);
    }

    public static CarteiraResponseDto toCarteiraResponseDto(CarteiraDomain carteiraDomain){
        return CarteiraDtoMappers.INSTANCE.toCarteiraResponseDto(carteiraDomain);
    }
}
