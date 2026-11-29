package br.edu.pucgoias.mynd.api.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.pucgoias.mynd.api.dto.PsicologaResponse;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;
import br.edu.pucgoias.mynd.api.util.Textos;

/** Lista de psicólogas para o paciente escolher (US06, contrato 3.10). */
@Service
public class PsicologaService {

    private final UsuarioRepository usuarioRepository;

    public PsicologaService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** Filtros opcionais por nome e especialidade, sem diferenciar maiúsculas e acentos. */
    public List<PsicologaResponse> listar(String busca, String especialidade) {
        return usuarioRepository.findByPerfil(Perfil.PSICOLOGA).stream()
                .filter(p -> busca == null || Textos.contem(p.getNome(), busca))
                .filter(p -> especialidade == null || Textos.contem(p.getEspecialidade(), especialidade))
                .sorted(Comparator.comparing(p -> Textos.normalizar(p.getNome())))
                .map(PsicologaResponse::de)
                .toList();
    }
}
