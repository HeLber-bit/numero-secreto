package com.arenasurvival.arena;

public enum ArenaState {
    IDLE,       // Aguardando cooldown
    OPEN,       // Aberta para inscrições (lobby)
    COUNTDOWN,  // Contagem regressiva antes de iniciar
    RUNNING,    // Batalha em andamento
    ENDING      // Encerrando, devolvendo jogadores
}
