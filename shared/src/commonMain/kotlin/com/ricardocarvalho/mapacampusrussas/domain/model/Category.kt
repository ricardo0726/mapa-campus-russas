package com.ricardocarvalho.mapacampusrussas.domain.model

/**
 * Categorias de POI do campus. O valor de `name` (enum constant) é o que
 * fica persistido no Room e deve corresponder ao texto salvo na coluna
 * `category` do Supabase.
 */
enum class Category(val displayName: String) {
    SALA_AULA("Sala de aula"),
    SALA_PROFESSORES("Sala de professores"),
    LABORATORIO("Laboratório"),
    BIBLIOTECA("Biblioteca"),
    RESTAURANTE_UNIVERSITARIO("Restaurante universitário"),
    COORDENACAO("Coordenação de curso"),
    AUDITORIO("Auditório"),
    ADMINISTRACAO("Administração"),
    CANTINA("Cantina"),
    BANHEIRO("Banheiro"),
    BANHEIRO_PCD("Banheiro PCD"),
    BEBEDOURO("Bebedouro"),
    ESCADA("Escada"),
    ELEVADOR("Elevador"),
    ESTACIONAMENTO_CARROS("Estacionamento de carros"),
    ESTACIONAMENTO_MOTOS("Estacionamento de motos"),
    BICICLETARIO("Bicicletário"),
    PORTARIA("Portaria"),
    MEMORIAL("Memorial"),
    AREA_CONVIVENCIA("Área de convivência"),
    SECRETARIA("Secretaria acadêmica"),
    SERVICO("Serviço"),
    ESPORTE("Área esportiva"),
    OUTRO("Outro")
}
