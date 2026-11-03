package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CarteiraEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarteiraRepository extends JpaRepository<CarteiraEntity, Long> {

    @Query("select case when count(c) > 0 then true else false end from CarteiraEntity c "
            + "where c.id = :idCarteira and c.idUsuario = :idUsuario")
    boolean pertenceAoUsuario(@Param("idCarteira") Long idCarteira,
                              @Param("idUsuario") Long idUsuario);

    @Query("select c from CarteiraEntity c where c.idUsuario = :idUsuario")
    List<CarteiraEntity> buscarPorUsuario(@Param("idUsuario") Long idUsuario);

    @Query("select c from CarteiraEntity c where c.idTelegramUser = :telegramUserId")
    List<CarteiraEntity> buscarPorTelegramUser(@Param("telegramUserId") Long telegramUserId);

    @Query("select c from CarteiraEntity c where c.nome = :nome and c.idUsuario = :userId" )
    List<CarteiraEntity> buscaPorNome(@Param("nome") String nome,
                                      @Param("userId") Long userId);

    @Query("select c from CarteiraEntity c where c.nome = :nome and c.idTelegramUser = :telegramUserId")
    List<CarteiraEntity> buscaPorNomeETelegramUser(
            @Param("nome") String nome,
            @Param("telegramUserId") Long telegramUserId);

}
