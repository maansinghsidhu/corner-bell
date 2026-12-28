# Política de Privacidade — CornerBell

**Data de Vigência:** 28 de dezembro de 2026  
**Editor:** Northfield Software LTD (Maani Singh)  
**Contato:** `support@northfieldsoftware.co.uk`  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido

## 1. Arquitetura Offline-First
O CornerBell executa seu cronômetro de rounds, síntese de sino de bronze, atenuação AudioFocus, chamadas de combos de Markov e registro de camp **100% localmente no seu dispositivo**, sem nenhum cadastro de conta obrigatório e sem rastreadores publicitários de terceiros.

## 2. Sincronização em Nuvem e Treinador IA Opcionais
- **Google Sign-In e Cloud Firestore (Opcional):** Se você optar por entrar nas Configurações, suas predefinições de rounds, decks de combos e registros de camp são armazenados sob seu registro de usuário isolado (`/users/{uid}/...`) no Firebase Firestore (`fleet-04-maani`, banco de dados `corner-bell`) exclusivamente para sincronizar seus dados entre seus próprios dispositivos.
- **Firebase AI Logic (Opcional):** Ao tocar em "Gerar Plano do Treinador", seu comando de treino é enviado ao Gemini 2.5 Flash para gerar um plano estruturado de treino. Os comandos não são vendidos nem usados para publicidade.

## 3. Permissões Utilizadas
- `FOREGROUND_SERVICE` e `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Mantêm o sino e as chamadas de voz confiáveis enquanto a tela está desligada.
- `POST_NOTIFICATIONS`: Exibe controles de round na tela de bloqueio (Pausar, Pular, Parar).

## 4. Exclusão de Dados
Você pode excluir qualquer registro de camp local, predefinição ou deck no aplicativo a qualquer momento, ou sair da conta e solicitar a exclusão completa dos dados enviando um e-mail para `support@northfieldsoftware.co.uk`.