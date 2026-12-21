package com.david.techos.repository;

import com.david.techos.model.OrdemServico;
import com.david.techos.model.StatusOrdem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    Page<OrdemServico> findByStatus(StatusOrdem status, Pageable pageable);
}