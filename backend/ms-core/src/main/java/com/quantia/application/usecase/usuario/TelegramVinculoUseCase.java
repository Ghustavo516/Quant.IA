package com.quantia.application.usecase.usuario;

import com.quantia.domain.exception.BadRequestException;
import com.quantia.infrastructure.database.entities.UsuarioTelegramEntity;
import com.quantia.infrastructure.database.repository.UsuarioTelegramRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Service
public class TelegramVinculoUseCase {

    private final UsuarioTelegramRepository repository;
    private final SecureRandom random = new SecureRandom();

    public TelegramVinculoUseCase(UsuarioTelegramRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public String gerarCodigo(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new BadRequestException("Usuário não identificado");
        }
        UsuarioTelegramEntity usuario = repository.buscarParaAlteracao(usuarioId).orElseGet(() -> {
            UsuarioTelegramEntity novo = new UsuarioTelegramEntity();
            novo.setIdUsuario(usuarioId);
            return novo;
        });
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        usuario.setCodigoHash(hash(codigo));
        usuario.setCodigoExpiraEm(Instant.now().plusSeconds(300));
        repository.save(usuario);
        return codigo;
    }

    @Transactional
    public void vincular(String codigo, Long telegramId, Long chatId) {
        if (codigo == null || codigo.isBlank() || codigo.length() > 128 || telegramId == null || telegramId <= 0
                || chatId == null || chatId <= 0) {
            throw new BadRequestException("Código de vínculo inválido");
        }
        UsuarioTelegramEntity usuario = repository.buscarPorCodigoParaAlteracao(hash(codigo.trim()))
                .orElseThrow(() -> new BadRequestException("Código de vínculo inválido ou expirado"));
        if (usuario.getCodigoExpiraEm() == null || !usuario.getCodigoExpiraEm().isAfter(Instant.now())) {
            throw new BadRequestException("Código de vínculo inválido ou expirado");
        }
        if (usuario.getIdTelegramUsuario() != null && !usuario.getIdTelegramUsuario().equals(telegramId)) {
            throw new BadRequestException("A conta já possui outro Telegram vinculado");
        }
        Optional<UsuarioTelegramEntity> existente = repository.findByIdTelegramUsuario(telegramId);
        if (existente.isPresent() && !existente.get().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new BadRequestException("Este Telegram já está vinculado a outra conta");
        }
        usuario.setIdTelegramUsuario(telegramId);
        usuario.setIdConversaTelegram(chatId);
        usuario.setCodigoHash(null);
        usuario.setCodigoExpiraEm(null);
        repository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Optional<Long> buscarUsuario(Long telegramId) {
        if (telegramId == null || telegramId <= 0) {
            return Optional.empty();
        }
        return repository.findByIdTelegramUsuario(telegramId).map(UsuarioTelegramEntity::getIdUsuario);
    }

    @Transactional(readOnly = true)
    public Optional<Long> buscarTelegram(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            return Optional.empty();
        }
        return repository.findById(usuarioId).map(UsuarioTelegramEntity::getIdTelegramUsuario);
    }

    @Transactional
    public void desvincular(Long usuarioId) {
        repository.buscarParaAlteracao(usuarioId).ifPresent(usuario -> {
            usuario.setIdTelegramUsuario(null);
            usuario.setIdConversaTelegram(null);
            usuario.setCodigoHash(null);
            usuario.setCodigoExpiraEm(null);
            repository.save(usuario);
        });
    }

    private String hash(String codigo) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponível", exception);
        }
    }
}
