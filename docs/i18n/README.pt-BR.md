# LugTone — Afinador de Tambores e Equalizador de Harmônicos

**LugTone** (`com.northfield.lugtone`) é uma bancada de trabalho de afinação acústica de peles de precisão construída com Kotlin, Jetpack Compose e Material 3.

## Destaques
- **Bancada radial de mapa de parafusos:** Radar poligonal interativo de 4/6/8/10/12 parafusos plotando Hz em tempo real por haste de tensão, anel alvo e setas de torque em estrela animadas.
- **DSP Bessel com porta transitória:** FFT interpolada por parábola + refinamento Goertzel para separar a fundamental central de membrana circular `(0,1)` do tom de borda `(1,1)` dentro de uma faixa de frequência bloqueada pelo usuário — evitando saltos de frequência perto das hastes.
- **Pulso háptico de precisão e atalhos:** Pulso tátil quando um parafuso trava dentro de `±0.5 Hz` do alvo, além de atalhos de inicialización rápida para Caixa, Tom e Bumbo e um widget de tela inicial Jetpack Glance.
- **Matriz de kits e espaçamento de intervalos:** Proporções de Hz entre batedeira e ressonante, deltas de semitons e espaçamento de intervalos em todo o kit, com exportação para CSV e ficha PDF com marca.
- **Recursos Pro Opcionais:** Play Billing v8 (`$3.99/mês`, `$24.99/ano`, `$49.99` vitalício), Firebase AI Logic (`gemini-2.5-flash`) e sincronização opcional com Cloud Firestore Kit Vault.

## Compilação e Verificação
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Privacidade e Licença
- Zero anúncios, zero login obrigatório, zero armazenamento de áudio de microfone. Consulte [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md).
- Licenciado sob a [Licença Apache 2.0](LICENSE).
