# 🌿 Smart Sustainability - Backend

> **Piattaforma intelligente per il monitoraggio e l'ottimizzazione dell'energia domestica.**


## 🚀 Panoramica
Il progetto **Smart Sustainability** è una Web App completa progettata per aiutare gli utenti a comprendere e ottimizzare i propri consumi energetici. Utilizza un backend **Spring Boot** robusto e modelli di dati realistici per simulare un ambiente domestico con pannelli fotovoltaici, batterie e vari elettrodomestici smart.

Il cuore pulsante del sistema è **"Smart Home AI"**, un assistente virtuale che analizza i pattern di consumo e fornisce consigli personalizzati per risparmiare energia.

## ✨ Funzionalità Chiave

### 🔌 Monitoraggio Dispositivi
- **Stato in Tempo Reale**: Visualizza quali dispositivi sono accesi e quanto consumano.
- **Standby Detection**: Rileva accuratamente i consumi "fantasma" (es. microonde in standby: 3W).
- **Controllo Remoto**: Accendi/spegni dispositivi direttamente dalla dashboard.

### ☀️ Simulazione Fotovoltaica Realistica
- **Curva Solare Intelligente**: Produzione basata sul ciclo diurno reale (07:00 - 17:00).
- **Zero Notturno**: Niente più "sole di notte"! La produzione è strettamente legata agli orari di luce.
- **Variabilità Meteo**: Simulazione di nuvole e giornate variabili.

### 🤖 Smart Home AI
- **Analisi Consumi**: L'IA studia i tuoi grafici per individuare sprechi (es. forno acceso alle 20:00).
- **Consigli Proattivi**: "Sposta la lavatrice alle 12:00 per usare il solare gratuito!"
- **Interfaccia Conversazionale**: Feedback immediato in dashboard.

### 📊 Dashboard Interattiva
- **Grafici Dinamici**: Visualizza consumi e produzione delle ultime 24 ore.
- **Statistiche Aggregate**: Totali giornalieri, settimanali e mensili.
- **Dark Mode**: Design moderno e eye-friendly.

---

## 🛠️ Stack Tecnologico

- **Backend**: Java 21, Spring Boot 3
- **Database**: PostgreSQL (con estensioni per serie temporali)
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (No framework pesanti)
- **Build Tool**: Maven

---

## 🚦 Come Eseguire il Progetto

### Prerequisiti
- Java 21 SDK
- PostgreSQL installato e attivo
- Maven

## 🧪 Dati Mock & Test

Il sistema include script SQL avanzati per generare scenari di test realistici:
- **Consumi Umani**: Picchi a colazione, pranzo e cena; carichi bassi durante la notte.
- **Solar Only-Daylight**: Algoritmo che azzera la produzione FV dopo il tramonto.

---

## 👨‍💻 Autori
Sanfelice di Bagnoli Francesco, Lacerenza Mauro, Loconsole Vito Nicola
