# Política de Privacidade — LugTone

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**ID do Pacote:** `com.northfield.lugtone`

## 1. Processamento Acústico Local (Zero Armazenamento de Gravação de Áudio)
O LugTone acessa o microfone do seu dispositivo (`android.permission.RECORD_AUDIO`) exclusivamente em tempo real quando você inicia a escuta na bancada radial. As amostras de áudio são processadas estritamente na memória volátil do dispositivo usando nosso motor DSP de FFT com porta transitória e Goertzel para calcular as frequências fundamental `(0,1)` e de borda `(1,1)`. **O LugTone nunca grava, armazena ou envia áudio bruto do microfone.**

## 2. Armazenamento Offline
Todos os perfis de kits de bateria, alvos de Hz de batedeira e ressonante, medições de parafusos e registros de desvio de tensão são armazenados localmente no seu dispositivo usando Android Room e DataStore. Você pode exportar ou excluir seus dados locais a qualquer momento.

## 3. Login Opcional com Google e Sincronização na Nuvem (Pro)
Entrar com o Google via Android Credential Manager e Firebase Authentication (isolado por locatário sob `fleet-04-maani`) é **100% opcional** e nunca necessário para afinar tambores offline. Se você optar por entrar e ativar a sincronização na nuvem (Cloud Kit Vault Sync), seu ID de usuário, metadados de exibição e registros salvos são armazenados no seu caminho privado do Cloud Firestore (`/users/{uid}/...`).

## 4. Assessor Acústico de IA Opcional (Pro)
Quando você invoca o Assessor Acústico IA Pro com uma foto selecionada no Android Photo Picker e o resumo de Hz do seu casco, essa imagem e o resumo de afinação são enviados com segurança via HTTPS para o Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para gerar alvos de afinação e diagnósticos de ruídos. Fotos nunca são acessadas em segundo plano.

## 5. Google Play Billing
As assinaturas no aplicativo e desbloqueios vitalícios (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) são processados exclusivamente pelo Google Play Billing. A Northfield Software LTD não coleta nem armazena detalhes de cartões de pagamento.

## 6. Contato e Solicitações de Exclusão
Para solicitar a exclusão de sua conta na nuvem ou dados sincronizados, envie um e-mail para `maanindersinghsidhu@gmail.com` com o assunto `LugTone Data Deletion`.
