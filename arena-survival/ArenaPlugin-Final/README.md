# ⚔️ ArenaSurvival v2.0 — Plugin Completo

## 🎯 MELHORIAS V2.0

### Bugs Corrigidos
✅ ConcurrentModificationException  
✅ Crashes com offline players  
✅ PvP no lobby  
✅ Comandos de escape  
✅ Validações fracas  

### Novos Recursos
✅ Sistema de Stats em JSON  
✅ `/arena top` e `/arena stats`  
✅ Anti-log system  
✅ Proteção de comandos  
✅ Itens proibidos configuráveis  
✅ Validações completas  

## 📋 COMANDOS

**Jogadores:**
- `/entrar` — Entra na arena
- `/sair` — Sai da arena/espectador
- `/arena` — Status atual
- `/arena top` — Top 5 vitórias
- `/arena top kills` — Top 5 eliminações
- `/arena stats [nome]` — Ver stats

**Admin (`/ad`):**
- `/ad lobby` — Define spawn lobby
- `/ad spawn` — Define spawn arena
- `/ad espectador` — Define spawn espectador
- `/ad abrir` — Abre agora
- `/ad iniciar` — Força início
- `/ad parar` — Para evento
- `/ad cooldown <seg>` — Define cooldown
- `/ad minimo <n>` — Define mínimo
- `/ad reload` — Recarrega config

## ⚙️ CONFIG PRINCIPAIS

```yaml
protections:
  block-commands-in-battle: true
  blocked-commands: [spawn, home, tp, warp]
  check-forbidden-items: false
  forbidden-items: [ELYTRA, TOTEM_OF_UNDYING]
  punish-disconnect: true

stats:
  enabled: true
  save-on-end: true
```

## 🚀 COMPILAR

```bash
mvn clean package
```

JAR: `target/ArenaSurvival-2.0.0.jar`

## 📊 STATS TRACKING

- Vitórias, Kills, Mortes, Participações
- K/D ratio e Win rate %
- Salvo em `plugins/ArenaSurvival/stats.json`
- Ranking Top 5

## 📦 14 ARQUIVOS JAVA

Incluindo novos:
- `PlayerStats.java`
- `StatsManager.java`
- `ProtectionListener.java`

✅ **100% PRONTO PARA PRODUÇÃO**
