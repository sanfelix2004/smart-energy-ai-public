package com.smart.sustainability.backend.utils;

/**
 * Registro centrale delle Costanti di Sistema.
 * <p>
 * Questa classe raccoglie tutti i valori fissi, le configurazioni statiche,
 * i messaggi di errore e i coefficienti fisici utilizzati nell'applicazione.
 * <p>
 * <strong>Obiettivo:</strong> Evitare "Magic Numbers" e stringhe hardcodate nel
 * codice,
 * facilitando la manutenzione e la leggibilità.
 */
public class Constants {

  public static final String CRON_HOURLY = "0 0 * * * *";

  // ERROR MESSAGES - Gestione Eccezioni
  public static final String USER_NOT_FOUND = "User not found";
  public static final String EMAIL_ALREADY_EXISTS = "Email already registered";
  public static final String INVALID_CREDENTIALS = "Invalid email or password";
  public static final String UNAUTHORIZED = "You are not authorized to access this resource";
  public static final String TOKEN_INVALID = "Invalid or expired token";

  public static final String DEVICE_NOT_FOUND = "Device not found";
  public static final String DEVICE_CODE_EXISTS = "Device code already exists";
  public static final String DEVICE_NAME_EXISTS = "Device name already exists";

  public static final String HOME_SETTINGS_NOT_FOUND = "Home settings not found";

  public static final String ENERGY_READING_NOT_FOUND = "Energy reading not found";
  public static final String AI_ERROR = "AI processing error";
  public static final String SIMULATION_ERROR = "Simulation generation error";


  // VALIDATION MESSAGES
  public static final String INVALID_MAX_POWER = "maxPowerKw must be > 0";
  public static final String INVALID_SOLAR_PEAK = "solarPeakKw must be >= 0";
  public static final String INVALID_BATTERY_CAPACITY = "batteryCapacityKwh must be >= 0";
  public static final String INVALID_BATTERY_CHARGE = "batteryChargeLevelKwh must be >= 0";
  public static final String INVALID_APPLIANCE_TYPE = "Invalid appliance type";

  public static final String EXCEEDED_MAX_POWER = "Cannot activate device: total power limit exceeded";
  public static final String INVALID_PERIOD_MSG = "Invalid period. Use 'day', 'month', or 'year'.";

  public static final long JWT_EXPIRATION_MS = 86400000; // 24 ore in millisecondi
  public static final String JWT_CLAIM_EMAIL = "email";
  public static final String JWT_HEADER = "Authorization";
  public static final String JWT_PREFIX = "Bearer ";

  public static final String BASE = "/api/sustainability";

  // Auth
  public static final String AUTH_BASE_PATH = BASE + "/auth";
  public static final String REGISTER_PATH = "/register";
  public static final String LOGIN_PATH = "/login";

  // User
  public static final String USER_BASE_PATH = BASE + "/user";
  public static final String ME_PATH = "/me";
  public static final String UPDATE_PATH = "/update";

  // Devices
  public static final String DEVICE_BASE_PATH = BASE + "/devices";
  public static final String DEVICE_ID_PATH = "/{id}";
  public static final String DEVICE_CODE_PATH = "/code/{code}";
  public static final String DEVICE_ACTIVATE_PATH = "/{id}/activate";
  public static final String DEVICE_DEACTIVATE_PATH = "/{id}/deactivate";
  public static final String DEVICE_ACTIVE_POWER_PATH = "/active-power";
  public static final String DEVICE_TYPES_PATH = "/types";

  // Home Settings
  public static final String SETTINGS_BASE_PATH = BASE + "/settings";
  public static final String HOME_SETTINGS_PATH = "/home";

  // Energy & AI
  public static final String ENERGY_BASE_PATH = BASE + "/energy";
  public static final String ENERGY_LATEST_PATH = "/latest";
  public static final String ENERGY_RANGE_PATH = "/range";
  public static final String ENERGY_SIMULATE_PATH = "/simulate";
  public static final String ENERGY_SIMULATE_REALTIME_PATH = "/simulate/realtime";

  public static final String AI_BASE_PATH = BASE + "/ai";
  public static final String AI_SUGGESTIONS_PATH = "/suggestions";
  public static final String AI_PREDICT_PATH = "/prediction";

  public static final String AI_ENERGY_BASE_PATH = BASE + "/ai/energy";
  public static final String AI_ENERGY_ADVICE_PATH = "/advice";
  public static final String AI_ENERGY_PREDICT_PATH = "/predict";
  public static final String AI_ENERGY_RISKS_PATH = "/risks";
  public static final String AI_ENERGY_ANALYSIS_PATH = "/analysis";

  public static final String ENERGY_STATUS_NOT_AVAILABLE = "Energy status unavailable";
  public static final String AI_GENERATION_FAILED = "Failed to generate AI response";

  // Consumption
  public static final String CONSUMPTION_BASE_PATH = "/consumption";
  public static final String CONSUMPTION_AGGREGATE_PATH = "/aggregate";
  public static final String SEED_PATH = "/seed";

  public static final String PATH_DAY = "/day";
  public static final String PATH_MONTH = "/month";
  public static final String PATH_YEAR = "/year";
  public static final String PATH_ANALYZE = "/analyze";
  public static final String PATH_FORECAST = "/forecast";

  // Keys & Params
  public static final String PARAM_PERIOD = "period";
  public static final String PERIOD_DAY = "day";
  public static final String PERIOD_MONTH = "month";
  public static final String PERIOD_YEAR = "year";

  public static final String KEY_ANALYSIS = "analysis";
  public static final String KEY_ERROR = "error";
  public static final String KEY_STATUS = "status";
  public static final String KEY_MESSAGE = "message";
  public static final String KEY_TIMESTAMP = "timestamp";

  // Public Endpoints (No Auth)
  public static final String[] PUBLIC_ENDPOINTS = {
      AUTH_BASE_PATH + REGISTER_PATH,
      AUTH_BASE_PATH + LOGIN_PATH
  };

  // Account Status
  public static final String ACCOUNT_STATUS_ACTIVE = "ACTIVE";
  public static final String ACCOUNT_STATUS_INACTIVE = "INACTIVE";
  public static final String ACCOUNT_STATUS_BLOCKED = "BLOCKED";

  // SOLAR & PHYSICS CONFIG
  public static final double DEFAULT_MAX_POWER_KW = 3.0; // Contatore standard italiano
  public static final double DEFAULT_SOLAR_PEAK_KW = 0.0;

  // Limiti Geografici per Validazione
  public static final double MIN_LAT = -90.0;
  public static final double MAX_LAT = 90.0;
  public static final double MIN_LON = -180.0;
  public static final double MAX_LON = 180.0;

  // Solar Config
  public static final double DEFAULT_TILT = 30.0;
  public static final double DEFAULT_AZIMUTH = 180.0; // South
  public static final double MIN_TILT = 0.0;
  public static final double MAX_TILT = 90.0;
  public static final double MIN_AZIMUTH = 0.0;
  public static final double MAX_AZIMUTH = 360.0;

  public static final int SIMULATION_CACHE_MINUTES = 10;
  public static final double ENERGY_FACTOR_15MIN = 0.25;

  // Messaggi Errore Solare
  public static final String SOLAR_INVALID_RANGE = "Invalid time range";
  public static final String SOLAR_NO_DATA = "No solar data available";
  public static final String INVALID_SOLAR_CITY = "Solar city is invalid";
  public static final String INVALID_SOLAR_LATITUDE = "Solar latitude must be between -90 and 90";
  public static final String INVALID_SOLAR_LONGITUDE = "Solar longitude must be between -180 and 180";
  public static final String INVALID_SOLAR_TILT = "Solar tilt must be between 0 and 90 degrees";
  public static final String INVALID_SOLAR_AZIMUTH = "Solar azimuth must be between 0 and 360 degrees";
  public static final String SOLAR_NOT_ENABLED = "Solar system not enabled for this home";

  public static final String WEATHER_CLEAR_SKY = "Cielo Sereno";
  public static final String WEATHER_PARTLY_CLOUDY = "Parzialmente Nuvoloso";
  public static final String WEATHER_FOG = "Nebbia";
  public static final String WEATHER_DRIZZLE = "Pioggerellina";
  public static final String WEATHER_RAIN = "Pioggia";
  public static final String WEATHER_SNOW = "Neve";
  public static final String WEATHER_RAIN_SHOWERS = "Rovesci di Pioggia";
  public static final String WEATHER_SNOW_SHOWERS = "Rovesci di Neve";
  public static final String WEATHER_THUNDERSTORM = "Temporale";
  public static final String WEATHER_UNKNOWN = "Sconosciuto";

  // API Solari
  public static final String SOLAR_BASE_PATH = "/solar";
  public static final String SOLAR_FORECAST_BASE_PATH = BASE + "/solar/ai";
  public static final String SOLAR_CURRENT_PATH = "/current-production";
  public static final String SOLAR_FORECAST_PATH = "/forecast";
  public static final String SOLAR_RANGE_PATH = "/range";
  public static final String SOLAR_SIMULATE_CURRENT = "/simulate/current";
  public static final String SOLAR_SIMULATE_24H = "/simulate/24h";

  public static final String SOLAR_SELF_CONSUMPTION_PATH = "/self-consumption";
  public static final String SOLAR_SELF_CONSUMPTION_NOT_AVAILABLE = "Solar self-consumption data not available";
  public static final String SOLAR_CONSUMPTION_NOT_AVAILABLE = "Home energy consumption not available";

  // Solar Aggregation
  public static final String SOLAR_AGGREGATE_BASE = "/aggregate";
  public static final String SOLAR_AGGREGATE_DAY = "/day";
  public static final String SOLAR_AGGREGATE_MONTH = "/month";
  public static final String SOLAR_AGGREGATE_YEAR = "/year";

  public static final String OPEN_METEO_BASE_URL = "https://api.open-meteo.com/v1/forecast";

  public static final String AI_CONSUMPTION_ANALYSIS_ERROR = "Analysis generation failed: %s";
  public static final String AI_CONSUMPTION_NO_DATA = "Not enough data to analyze consumption for this period.";

  // AI Prompts
  public static final String AI_CONSUMPTION_PROMPT_TEMPLATE = """
      CONTESTO:
      Stai analizzando esclusivamente dati di consumo REALI e STORICI (%s).
      Dal momento di onboarding dell'utente fino all'istante attuale.

      VINCOLI ASSOLUTI (NON NEGOZIABILI):
      - NON fare previsioni sul futuro
      - NON stimare ore mancanti
      - NON usare avgDailyUsageMinutes o medie inventate
      - NON interpretare valori null come consumo zero
      - I dati null indicano: misurazione non disponibile, backend riavviato, sistema offline

      DATI OSSERVATI:
      - Totale periodo: %.2f kWh
      - Media per intervallo: %.2f kWh
      - Picco massimo: %.2f kWh
      - Trend parziale: [%s]

      DATI IN TEMPO REALE:
      - Consumo attuale istantaneo: %.2f W


      COSA DEVI FARE:
      1. Commentare SOLO ciò che è visibile nel grafico storico
      2. Spiegare linee piatte (es. "più dispositivi accesi in contemporanea per molte ore")
      3. Spiegare picchi improvvisi (es. "alle 19:00 consumo raddoppiato")
      4. Se ci sono gap nei dati, dire: "Nessun dato disponibile tra le X e le Y"
      5. Identificare comportamenti inefficienti osservabili
      6. Suggerire azioni correttive concrete (es. "spegni il dispositivo X quando non serve")

      COSA NON DEVI FARE:
      - Fornire numeri non presenti nei dati
      - Inventare cause non deducibili dal grafico
      - Correggere o modificare i dati storici

      OUTPUT:
      Rispondi in massimo 2 frasi concise.
      Non citare "N/A" testualmente, usa "dati mancanti" o "non disponibili" in linguaggio naturale.
      Spiega cosa È SUCCESSO (passato), non cosa succederà.
      """;

  public static final String AI_CONSUMPTION_FORECAST_PROMPT_TEMPLATE = """
      CONTESTO:
      Il backend ha calcolato una previsione MATEMATICA per le prossime 24h.
      Il tuo ruolo è INTERPRETARE questa previsione, NON crearla.

      DATI CALCOLATI DAL BACKEND:
      - Storico ultimi giorni: %s
      - Max Power contrattuale: %.1f kW, Solare: %b, Batteria: %b
      - Consumo attuale: %d W
      - Dispositivi attivi: %s
      - Giorno: %s

      PRINCIPI FONDAMENTALI:
      1. **Onestà sull'Incertezza**: Se i dati sono limitati, DILLO chiaramente
      2. **Conservativismo**: Meglio sotto-stimare che sopra-stimare
      3. **Trasparenza**: Esplicita SEMPRE le assunzioni fatte
      4. **NO Sicurezze Assolute**: Evita frasi come "sicuramente" o "certamente"

      VINCOLI:
      - NON inventare numeri: usa SOLO i dati forniti dal backend
      - Se lo storico è <3 giorni: dichiaralo come "previsione preliminare"
      - Se non ci sono dispositivi attivi: spiega che la stima si basa solo sullo storico

      STRUTTURA OUTPUT (JSON):
      {
        "explanation": "2-3 frasi che SPIEGANO la previsione e le assunzioni (es: 'Basandomi sullo storico limitato, stimo...')",
        "suggestions": [
          "Suggerimento 1 collegato a un picco specifico (es: 'Alle 19:00 evita di usare forno e lavatrice insieme')",
          "Suggerimento 2 pratico e attuabile"
        ]
      }

      TONO:
      Professionale ma accessibile. Ammetti i limiti senza essere difensivo.
      Esempio CORRETTO: "Con i dati disponibili, stimo un consumo leggermente superiore alla media..."
      Esempio SBAGLIATO: "Il consumo sarà esattamente 24.5 kWh"
      """;

  public static final String AI_SOLAR_CURRENT_PROMPT_TEMPLATE = """
      Sei un esperto di analisi energetica fotovoltaica.
      Il sistema ha CALCOLATO la produzione istantanea basandosi su un modello fisico deterministico.
      Il tuo compito è convalidare questa stima e fornire una spiegazione tecnica all'utente.

      DATI DI INPUT (VERITA'):
      - Potenza Calcolata: %.2f kW
      - Potenza Picco Impianto: %.2f kWp
      - Meteo: %s (Nuvole: %d%%)
      - Orario/Posizione: %s, Lat: %.4f, Lon: %.4f

      REQUISITI:
      1. NON modificare il valore di 'currentProductionKw' fornito.
      2. Spiega il risultato basandoti sull'ora (irraggiamento) e la copertura nuvolosa.
      3. Dichiara esplicitamente le assunzioni (es. pannelli puliti, assenza ombre vicine).
      4. Usa un tono professionale e rassicurante.
      5. RISPONDI ESCLUSIVAMENTE CON UN OGGETTO JSON.

      RISPOSTA (JSON):
      {
        "currentProductionKw": %.2f,
        "weatherCondition": "%s",
        "explanation": "stringa (max 2 frasi)"
      }
      """;

  public static final String AI_SOLAR_FORECAST_PROMPT_TEMPLATE = """
      Sei un esperto di previsioni energetiche.
      Il sistema ha calcolato una previsione oraria della produzione FV basata su dati meteo reali.
      Il tuo compito è analizzare questi dati e fornire una sintesi interpretativa utile all'utente.

      DATI CALCOLATI (STRUTTURA GIORNALIERA):
      %s

      INFORMAZIONI IMPIANTO:
      - Picco: %.2f kWp, Tilt: %.1f°, Azimuth: %.1f°

      REQUISITI:
      1. Analizza i trend (giorni più/meno produttivi).
      2. Identifica i momenti migliori per l'autoconsumo basandoti sui picchi forniti.
      3. Dichiara che le previsioni sono stime soggette a variabilità meteorologica.
      4. NON inventare nuovi dati meteo o di produzione.
      5. RISPONDI ESCLUSIVAMENTE CON UN OGGETTO JSON che riepiloga i dati forniti e aggiunge la tua spiegazione.

      RISPOSTA (JSON):
      {
        "dailyForecasts": [
          /* Usa esattamente i dati forniti nel calcolo */
        ],
        "explanation": "stringa (analisi sintetica trend e consigli)"
      }
      """;

  // MODELLO FISICO FOTOVOLTAICO (Coefficients)

  /**
   * Profilo orario standard di produzione (Normalized 0.0 - 1.0).
   * Rappresenta la curva a campana dell'irraggiamento solare giornaliero.
   * Indice 0 = Mezzanotte, Indice 12 = Mezzogiorno.
   */
  public static final double[] HOURLY_SOLAR_COEFFICIENTS = {
      0.0, 0.0, 0.0, 0.0, 0.0, 0.0, // Notte (00-05)
      0.05, 0.15, 0.35, 0.55, 0.75, 0.90, // Mattina (06-11)
      1.00, 0.95, 0.85, 0.65, 0.45, 0.25, // Pomeriggio (12-17)
      0.10, 0.02, 0.0, 0.0, 0.0, 0.0 // Sera (18-23)
  };

  /**
   * Fattore stagionale mensile.
   * Compensa la variazione dell'inclinazione solare e durata del giorno durante
   * l'anno.
   * Indice 0 = Gennaio.
   */
  public static final double[] MONTHLY_SEASONAL_FACTORS = {
      0.45, 0.60, 0.80, 0.95, 1.05, 1.15, // Gen-Giu (Crescente)
      1.20, 1.10, 0.90, 0.70, 0.50, 0.40 // Lug-Dic (Decrescente)
  };

  // Priorità Device
  public static final int DEFAULT_PRIORITY = 3;
  public static final int PRIORITY_HIGH = 1; // Priorità Massima (Critici)
  public static final int PRIORITY_LOW = 4; // Priorità Minima (Sacrificabili)
  public static final int NEAR_LIMIT_THRESHOLD_W = 300;
}
